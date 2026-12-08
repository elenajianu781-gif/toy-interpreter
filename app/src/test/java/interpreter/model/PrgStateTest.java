package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    // Each program state must have a unique ID
    @Test
    void testUniqueIds() {
        PrgState state1 = PrgState.of(new NopStmt());
        PrgState state2 = PrgState.of(new NopStmt());

        assertNotEquals(state1.getId(), state2.getId());
    }

    // A program with statements left is not completed
    @Test
    void testIsNotCompleted() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());
    }

    // A program with an empty execution stack is completed
    @Test
    void testCompletedProgram() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        state.oneStep();

        assertFalse(state.isNotCompleted());
    }

    // Executing a step on an empty stack throws an exception
    @Test
    void testOneStepOnEmptyStack() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        state.oneStep();

        assertThrows(StatementException.class,
                () -> state.oneStep());
    }

    // A normal statement does not create a new thread
    @Test
    void testOneStepReturnsEmptyOptional() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.oneStep().isEmpty());
    }

    // The program state ID must appear first in the log
    @Test
    void testIdInLog() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.toLogString()
                .startsWith("Id: " + state.getId()));
    }

    // The program state ID must appear first on screen
    @Test
    void testIdInToString() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.toString()
                .startsWith("Id: " + state.getId()));
    }
}