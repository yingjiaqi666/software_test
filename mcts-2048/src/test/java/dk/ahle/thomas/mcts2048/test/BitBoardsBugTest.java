package dk.ahle.thomas.mcts2048.test;

import dk.ahle.thomas.mcts2048.BitBoards;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BitBoards 中已知缺陷复现测试")
public class BitBoardsBugTest {

    @Test
    @DisplayName("frees 在空棋盘上应返回 16 个空位")
    public void testFreesOnEmptyBoard() {
        // 空棋盘（所有 16 个格子都为空）
        long empty = 0L;
        // 期望 16 个空格
        assertEquals(16, BitBoards.frees(empty), "空棋盘应有 16 个空位");
    }

    @Test
    @DisplayName("isStuck 在存在可行移动时应返回 false")
    public void testIsStuckDetectsMovable() {
        // 构造一个在第一行有两个相邻相同的方块（例如：1 和 1），因此并非 stuck
        long board = 1L | (1L << 4);
        // 当存在可合并或可移动方向时，isStuck 应返回 false
        assertFalse(BitBoards.isStuck(board), "存在可移动方向时 isStuck 应返回 false");
    }
}
