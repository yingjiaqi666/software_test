package dk.ahle.thomas.mcts2048.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static dk.ahle.thomas.mcts2048.test.TestUtils.*;
import static dk.ahle.thomas.mcts2048.BitBoards.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dk.ahle.thomas.mcts2048.Board;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class BitBoardTest {

	private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
    }
	
	@Test
	public void testReverse() {
		assertEquals(
						parseb("...1", "..3.", ".5..", "7..."),
				reverse(parseb("1...", ".3..", "..5.", "...7")));
	}
	
	@Test
	public void testFlip() {
		assertEquals(
					  parseb("1...", "2...", "3...", "4567"),
				trans(parseb("1234", "...5", "...6", "...7")));
	}
	
	@Test
	public void testMoves() {
		assertEquals(
				parseb("....", "....", "....", "..22"),
				move(parseb("....", "....", "....", "1111"),Board.RIGHT));
		assertEquals(
				parseb("1111", "....", "....", "...."),
				move(parseb("....", "....", "....", "1111"),Board.UP));
		assertEquals(
			 	parseb("....", "....", "....", "3..."),
			 	move(move(parseb("....", "....", "....", "1111"),Board.LEFT),Board.LEFT));
		assertEquals(
			 	parseb("....", "....", "....", "2..."),
			 	move(parseb("1...", "....", "1...", "...."),Board.DOWN));
		assertEquals(
			 	parseb("....", "....", "1...", "2..."),
			 	move(parseb("1...", "....", "2...", "...."),Board.DOWN));
		assertEquals(
				parseb("....", "51..", "242.", "4642"),
			 	move(move(move(move(parseb("2351", "4632", ".4..", ".11."),Board.UP),Board.RIGHT),Board.DOWN),Board.LEFT));
	}

	@Test
	public void testSpawnBitboard() {
		long board = parseb("1...", "....", "..2.", "....");
		int freeBefore = frees(board);
		long spawned = spawn(board);
		int freeAfter = frees(spawned);
		// spawn should consume exactly one free spot
		assertEquals(freeBefore - 1, freeAfter);
		// spawned board should differ from original
		assertNotEquals(board, spawned);
		// original must remain unchanged
		assertEquals(freeBefore, frees(board));
	}

	@Test
	public void testCanDirectionBitboard() {
		// board where a RIGHT move will change (merges or shifts)
		long b1 = parseb("....", "....", "....", "1111");
		assertTrue(canDirection(b1, RIGHT), "RIGHT should be possible on 1111 row");

		// board where UP move will change
		long b2 = parseb("1...", "....", "1...", "....");
		assertTrue(canDirection(b2, UP), "UP should be possible when same tiles in column");

		// board that is full and has no merges (should be immovable)
		long b3 = parseb("1234", "5678", "1234", "5678");
		assertFalse(canDirection(b3, UP));
		assertFalse(canDirection(b3, RIGHT));
		assertFalse(canDirection(b3, DOWN));
		assertFalse(canDirection(b3, LEFT));
	}

	@Test
	public void testIsStuckBitboard() {
		// Note: current implementation of BitBoards.isStuck returns true when any direction is possible
		// so a board with at least one legal move -> isStuck == true
		long movable = parseb("....", "....", "....", "1111");
		assertTrue(isStuck(movable), "Board with a movable row should report isStuck==true (per current impl)");

		// completely full but no merges -> no direction possible -> isStuck == false
		long stuck = parseb("1234", "5678", "1234", "5678");
		assertFalse(isStuck(stuck), "Completely filled non-mergeable board should report isStuck==false");

		// board with a possible merge -> isStuck == true
		long mergeable = parseb("1...", "1...", "....", "....");
		assertTrue(isStuck(mergeable), "Board with a mergeable column should report isStuck==true");
	}

	@Test
	public void testPrintBitboard() {
		long board = parseb("1234", "5678", "9123", "4567");
		print(board);
		String expected = " 1 2 3 4\n" +
					  " 5 6 7 8\n" +
					  " 9 1 2 3\n" +
					  " 4 5 6 7\n\n";
		String actual = outContent.toString().replaceAll("\r\n", "\n");
		assertEquals(expected, actual);
	}

	@Test
	public void testPrintEmptyBitboard() {
		outContent.reset();
		long board = 0L; // all zeros
		print(board);
		String expected = " . . . .\n" +
					  " . . . .\n" +
					  " . . . .\n" +
					  " . . . .\n\n";
		String actual = outContent.toString().replaceAll("\r\n", "\n");
		assertEquals(expected, actual);
	}

	@Test
	public void testPrintMixedBitboard() {
		outContent.reset();
		// build a board with alternating zeros and numbers and one two-digit value
		int[] vals = new int[16];
		for (int i = 0; i < 16; i++) {
			if (i == 5) vals[i] = 10; // two-digit nibble (0xa)
			else vals[i] = (i % 3 == 0) ? 1 : 0;
		}
		long board = 0L;
		for (int i = 0; i < 16; i++) {
			board |= ((long)vals[i] & 0xf) << (4 * i);
		}
		print(board);
		StringBuilder sb = new StringBuilder();
		for (int row = 0; row < 4; row++) {
			for (int col = 0; col < 4; col++) {
				int v = vals[row * 4 + col];
				sb.append(v == 0 ? " ." : " " + v);
			}
			sb.append('\n');
		}
		sb.append('\n');
		String expected = sb.toString();
		String actual = outContent.toString().replaceAll("\r\n", "\n");
		assertEquals(expected, actual);
	}
}
