package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void programStatesGetDistinctSequentialIds() {
        PrgState p1 = PrgState.of(new NopStmt());
        PrgState p2 = PrgState.of(new NopStmt());

        assertNotEquals(p1.getId(), p2.getId());
        assertEquals(p1.getId() + 1, p2.getId());
    }

    @Test
    void isNotCompletedReflectsWhetherExeStackIsEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());

        assertEquals(Optional.empty(), state.oneStep());
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepOnEmptyStackThrowsStatementException() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep(); // execută NopStmt -> stiva devine goală

        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }

    @Test
    void toLogStringStartsWithProgramId() {
        PrgState state = PrgState.of(new NopStmt());
        String log = state.toLogString();

        assertTrue(log.startsWith("Id: " + state.getId() + "\n"));
    }
}