package dk.ahle.thomas.mcts2048.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import dk.ahle.thomas.mcts2048.Board;
import dk.ahle.thomas.mcts2048.strategy.SmoothStrategy;

/**
 * 稳定复现：当前实现中 SmoothStrategy 的 "pow" kernel 在计算 smoothness 时
 * 使用的是格子索引 (position) 而非格子上的 tile 值。这意味着在一个空棋盘
 * (所有内格为 0) 时，理论上基于 tile 值的 smoothness 应该为 0，但当前实现会
 * 返回非零值。这个测试断言 smoothness 应为 0，从而稳定复现该缺陷。
 */
public class SmoothStrategyBugTest {

    @Test
    public void testPowKernelOnEmptyBoardIsZero() throws Exception {
        Board board = new Board();
        // 确保所有可用格子都是 0（Board 默认如此，但这里显式设置以防变更）
        for (int p : Board.all) {
            board.grid()[p] = 0;
        }

        SmoothStrategy strat = new SmoothStrategy("pow");

        // smoothness 方法是包可见（default），测试不在同一包内，使用反射调用
        Method smoothness = SmoothStrategy.class.getDeclaredMethod("smoothness", Board.class);
        smoothness.setAccessible(true);

        int s = (Integer) smoothness.invoke(strat, board);

        // 期望：基于 tile 值的 pow kernel，在所有 tile 为 0 时，平滑度为 0
        assertEquals(0, s, "Smoothness with pow kernel on empty board should be 0 (based on tile values)");
    }
}
