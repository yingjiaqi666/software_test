package dk.ahle.thomas.mcts2048.test;

import static dk.ahle.thomas.mcts2048.test.TestUtils.parse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dk.ahle.thomas.mcts2048.Board;


public class BoardTest {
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
    public void testEquals() {
        Board board1 = parse("1...", "....", "....", "....");
        Board board2 = parse("1...", "....", "....", "....");
        Board board3 = parse("2...", "....", "....", "....");

        // Test for equality
        assertEquals(board1, board2);
        // Test for inequality
        assertNotEquals(board1, board3);
        // Test with null
        assertNotEquals(board1, null);
        // Test with different type
        assertNotEquals(board1, new Object());
        // Test for identity
        assertEquals(board1, board1);
    }
	
	@Test
	public void testMoves() {
		assertEquals(
				parse("1111", "....", "....", "...."),
				parse("....", "....", "....", "1111").move(Board.UP));
		assertEquals(
				parse("....", "....", "....", "..22"),
				parse("....", "....", "....", "1111").move(Board.RIGHT));
		assertEquals(
			 	parse("....", "....", "....", "3..."),
			 	parse("....", "....", "....", "1111").move(Board.LEFT).move(Board.LEFT));
		assertEquals(
			 	parse("....", "....", "....", "2..."),
			 	parse("1...", "....", "1...", "....").move(Board.DOWN));
		assertEquals(
			 	parse("....", "....", "1...", "2..."),
			 	parse("1...", "....", "2...", "....").move(Board.DOWN));
	}

	@Test
    public void testIsStuck() {
        // Not stuck because it's not full
        assertFalse(parse("1234", "5678", "1234", "567.").isStuck());

        // Not stuck because it's full but can merge
        assertFalse(parse("1234", "5678", "1234", "5677").isStuck());
        
        // Truly stuck board
        assertTrue(parse("1234", "5678", "1234", "5612").isStuck());
    }

    @Test
    public void testPrint() {
        Board board = parse("1...", "....", "....", "....");
        board.print();
        // Corrected expected output based on the actual print() method logic
        String expectedOutput = " 1 . . ." + System.lineSeparator() +
                                " . . . ." + System.lineSeparator() +
                                " . . . ." + System.lineSeparator() +
                                " . . . ." + System.lineSeparator() +
                                System.lineSeparator();
        // Normalize line endings for cross-platform compatibility
        String actualOutput = outContent.toString().replaceAll("\\r\\n|\\n", System.lineSeparator());
        assertEquals(expectedOutput, actualOutput);
    }

	@Test
    public void testToString() {
        Board board = parse("12.3", "4.56", "78.9", ".AB.");
        String expected = "Board [grid=12.3 4.56 78.9 .AB. ]";
        assertEquals(expected, board.toString());
    }

    @Test
    public void testIsFull() {
        // Not full
        assertFalse(parse("1234", "5678", "1234", "567.").isFull());
        // Full
        assertTrue(parse("1234", "5678", "1234", "5678").isFull());
    }

    @Test
    public void testCanDirection() {
        assertTrue(parse("....", "1...", "....", "....").canDirection(Board.UP));
        assertTrue(parse("1...", "1...", "....", "....").canDirection(Board.UP));
        assertFalse(parse("1234", "5678", "1234", "5678").canDirection(Board.UP));

        assertTrue(parse("..1.", "....", "....", "....").canDirection(Board.RIGHT));
        assertTrue(parse("11..", "....", "....", "....").canDirection(Board.RIGHT));
        assertFalse(parse("1212", "3434", "5656", "7878").canDirection(Board.RIGHT));

        assertTrue(parse("1...", "....", "....", "....").canDirection(Board.DOWN));
        assertTrue(parse("....", "....", "1...", "1...").canDirection(Board.DOWN));
        assertFalse(parse("1234", "5678", "1234", "5678").canDirection(Board.DOWN));

        assertTrue(parse(".1..", "....", "....", "....").canDirection(Board.LEFT));
        assertTrue(parse("11..", "....", "....", "....").canDirection(Board.LEFT));
        assertFalse(parse("1212", "3434", "5656", "7878").canDirection(Board.LEFT));
    }

    @Test
    public void testSpawn() {
        Board board = new Board();
        Board originalBoard = board.copy();
        Board spawnedBoard = board.spawn();

        assertNotEquals(board, spawnedBoard, "Spawned board should be different from the original");

        long emptyCellsBefore = Arrays.stream(board.grid()).filter(c -> c == 0).count();
        long emptyCellsAfter = Arrays.stream(spawnedBoard.grid()).filter(c -> c == 0).count();

        assertEquals(emptyCellsBefore - 1, emptyCellsAfter, "Spawn should reduce the number of empty cells by one");
        assertEquals(originalBoard, board, "Original board should not be modified by spawn()");
    }

    @Test
    public void testHashCode() {
        Board board1 = parse("1...", "....", "....", "....");
        Board board2 = parse("1...", "....", "....", "....");
        Board board3 = parse("2...", "....", "....", "....");

        assertEquals(board1.hashCode(), board2.hashCode(), "Equal boards should have equal hash codes");
        assertNotEquals(board1.hashCode(), board3.hashCode(), "Unequal boards should have unequal hash codes");
    }
}
