package dk.ahle.thomas.mcts2048.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import dk.ahle.thomas.mcts2048.Board;
import dk.ahle.thomas.mcts2048.strategy.SmoothStrategy;

/**
 * BUG report test: 复现并说明 SmoothStrategy 中的 "pow" kernel 问题。
 *
 * 问题描述：原实现的 smoothness 方法将位置索引 (p) 传入 kernel，
 * 而 kernel 期望接收的是格子上的 tile 值。这会导致在空棋盘
 * （所有格子为 0）时返回非零平滑度，从而行为不正确。
 *
 * 该测试在空棋盘上调用 SmoothStrategy("pow") 的 smoothness 方法并断言
 * 返回值应为 0，从而稳定复现问题（在修复后断言应通过）。
 */
public class BUGReportTest {

    @Test
    public void bugReport_powKernelUsesPositionsNotValues() throws Exception {
        Board board = new Board();
        for (int p : Board.all) {
            board.grid()[p] = 0;
        }

        SmoothStrategy strat = new SmoothStrategy("pow");

        Method smoothness = SmoothStrategy.class.getDeclaredMethod("smoothness", Board.class);
        smoothness.setAccessible(true);

        int s = (Integer) smoothness.invoke(strat, board);

        // 如果实现正确（比较 tile 值而非索引），在空棋盘上平滑度应为 0
        assertEquals(0, s, "pow kernel should operate on tile values; empty board smoothness should be 0");
    }
}
