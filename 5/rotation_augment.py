import os
import cv2
import random
import argparse
import shutil


def rotate_image(image, angle):
    height, width = image.shape[:2]
    center = (width // 2, height // 2)
    rotation_matrix = cv2.getRotationMatrix2D(center, angle, 1.0)
    rotated_img = cv2.warpAffine(
        image,
        rotation_matrix,
        (width, height),
        flags=cv2.INTER_LINEAR,
        borderMode=cv2.BORDER_CONSTANT,
        borderValue=(114, 114, 114),
    )
    return rotated_img


def scale_image(image, scale):
    """Scale (zoom) the image by `scale` factor and then center-crop or pad to original size.

    If scale >= 1.0, the image is enlarged and center-cropped to the original size (zoom-in).
    If scale < 1.0, the image is shrunk and then centered on a background filled with 114.
    """
    h, w = image.shape[:2]
    new_w = max(1, int(round(w * scale)))
    new_h = max(1, int(round(h * scale)))
    resized = cv2.resize(image, (new_w, new_h), interpolation=cv2.INTER_LINEAR)

    if new_w == w and new_h == h:
        return resized

    # If enlarged, center-crop
    if new_w >= w and new_h >= h:
        x1 = (new_w - w) // 2
        y1 = (new_h - h) // 2
        cropped = resized[y1:y1 + h, x1:x1 + w]
        return cropped

    # If smaller, pad to original size with 114
    pad_w = w - new_w
    pad_h = h - new_h
    pad_left = pad_w // 2
    pad_right = pad_w - pad_left
    pad_top = pad_h // 2
    pad_bottom = pad_h - pad_top
    padded = cv2.copyMakeBorder(resized, pad_top, pad_bottom, pad_left, pad_right,
                                borderType=cv2.BORDER_CONSTANT, value=(114, 114, 114))
    return padded


def adjust_brightness(image, factor):
    """Adjust brightness by multiplying pixel values by factor (0-1+)."""
    # Convert to float, multiply, clip, convert back
    img = image.astype('float32') * factor
    img = img.clip(0, 255).astype('uint8')
    return img


def generate_rotation_augmentation(input_dir, output_dir, num_rotations=10, max_angle=150, *,
                                   mode='brightness', min_scale=1.0, max_scale=1.2,
                                   min_brightness=0.3, max_brightness=0.7):
    os.makedirs(output_dir, exist_ok=True)

    # 支持的图片后缀
    exts = ('.jpg', '.jpeg', '.png', '.bmp')
    files = [f for f in os.listdir(input_dir) if f.lower().endswith(exts)]

    if not files:
        print(f"没有在 '{input_dir}' 中找到图片文件。请放入 JPG/PNG 图像后重试。")
        return 0

    total_generated = 0
    for image_file in files:
        image_path = os.path.join(input_dir, image_file)
        image = cv2.imread(image_path)
        if image is None:
            print(f"无法读取图像: {image_path}, 跳过")
            continue

        base_name, ext = os.path.splitext(image_file)

        # 如果有同名的 label 文件（.txt），读取它并在生成图像时复制（等价变换假设）
        label_path = os.path.join(input_dir, base_name + '.txt')
        label_content = None
        if os.path.exists(label_path):
            try:
                with open(label_path, 'r', encoding='utf-8') as f:
                    label_content = f.read()
            except Exception:
                label_content = None

        print(f"\n处理: {image_file}")
        for i in range(num_rotations):
            if mode == 'rotate':
                angle = random.uniform(0, max_angle)
                out_img = rotate_image(image, angle)
                new_name = f"{base_name}_rot_{i+1:02d}_angle_{angle:.1f}{ext}"
            elif mode == 'scale':
                scale = random.uniform(min_scale, max_scale)
                out_img = scale_image(image, scale)
                new_name = f"{base_name}_scale_{i+1:02d}_s_{scale:.3f}{ext}"
            else:
                # brightness mode
                b = random.uniform(min_brightness, max_brightness)
                out_img = adjust_brightness(image, b)
                new_name = f"{base_name}_bright_{i+1:02d}_b_{b:.3f}{ext}"

            new_path = os.path.join(output_dir, new_name)
            ok = cv2.imwrite(new_path, out_img)
            if not ok:
                print(f"  无法保存: {new_path}")
                continue

            # 复制/写入 label（如果有）到新的文件名（保持内容不变）
            if label_content is not None:
                new_label_name = os.path.splitext(new_name)[0] + '.txt'
                new_label_path = os.path.join(output_dir, new_label_name)
                try:
                    with open(new_label_path, 'w', encoding='utf-8') as f:
                        f.write(label_content)
                except Exception as e:
                    print(f"  无法写入 label: {new_label_path} -> {e}")

            total_generated += 1
            if mode == 'rotate':
                print(f"  生成: {new_name} (角度: {angle:.1f}°)")
            elif mode == 'scale':
                print(f"  生成: {new_name} (scale: {scale:.3f}x)")
            else:
                print(f"  生成: {new_name} (brightness: {b:.3f}x)")

    print(f"\n完成: 共生成 {total_generated} 张旋转图像，输出目录: {output_dir}")
    return total_generated


def parse_args():
    p = argparse.ArgumentParser(description='生成旋转增强图像 (随机角度 0-max_angle)')
    p.add_argument('--input_dir', '-i', default='.', help='输入图片目录')
    p.add_argument('--output_dir', '-o', default='./rotation_augmentation', help='输出目录')
    p.add_argument('--num_rotations', '-n', type=int, default=10, help='每张图片生成的旋转数量 (>=1)')
    p.add_argument('--max_angle', '-a', type=float, default=150.0, help='最大旋转角度 (度)')
    p.add_argument('--mode', '-m', choices=['rotate', 'scale', 'brightness'], default='brightness', help='增强模式: rotate / scale / brightness (默认 brightness)')
    p.add_argument('--min_scale', type=float, default=1.0, help='缩放最小倍数 (scale 模式)')
    p.add_argument('--max_scale', type=float, default=1.2, help='缩放最大倍数 (scale 模式)')
    p.add_argument('--min_brightness', type=float, default=0.3, help='亮度最小系数 (brightness 模式)')
    p.add_argument('--max_brightness', type=float, default=0.7, help='亮度最大系数 (brightness 模式)')
    return p.parse_args()


if __name__ == '__main__':
    args = parse_args()
    if args.num_rotations < 1:
        print('num_rotations 必须 >= 1')
        exit(1)

    print(f"输入目录: {args.input_dir}\n输出目录: {args.output_dir}\n每张图片生成: {args.num_rotations} 张\n最大角度: {args.max_angle}°")
    generate_rotation_augmentation(args.input_dir, args.output_dir, args.num_rotations, args.max_angle)
