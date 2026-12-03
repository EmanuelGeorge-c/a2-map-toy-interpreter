package interpreter.model.stmt;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WhileStmtTest {

    @TempDir
    Path tempDir;

    private List<interpreter.model.value.IValue> runProgram(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        String logPath = tempDir.resolve("test.log").toString();
        Controller controller = new Controller(new Repository(state, logPath), false);
        controller.allStep();
        return state.getOut().toList();
    }

    @Test
    void whileRunsZeroTimesWhenConditionIsInitiallyFalse() throws MyException {
        // int v; v = 0; while (v > 0) { print(v); v = v - 1; } print(99)
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(0))),
                        new CompStmt(
                                new WhileStmt(
                                        new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("v")),
                                                new AssignStmt("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))
                                        )
                                ),
                                new PrintStmt(new ValueExp(new IntValue(99)))
                        )
                )
        );

        assertEquals(List.of(new IntValue(99)), runProgram(program));
    }

    @Test
    void whileRunsOnce() throws MyException {
        // int v; v = 1; while (v > 0) { print(v); v = v - 1; }
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(1))),
                        new WhileStmt(
                                new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(
                                        new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))
                                )
                        )
                )
        );

        assertEquals(List.of(new IntValue(1)), runProgram(program));
    }

    @Test
    void whileRunsMultipleTimes() throws MyException {
        // Ex10: int v; v = 4; (while (v > 0) (print(v); v = v - 1)); print(v)
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(4))),
                        new CompStmt(
                                new WhileStmt(
                                        new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("v")),
                                                new AssignStmt("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))
                                        )
                                ),
                                new PrintStmt(new VarExp("v"))
                        )
                )
        );

        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                runProgram(program)
        );
    }

    @Test
    void whileWithNonBooleanConditionThrows() {
        PrgState state = PrgState.of(new NopStmt());
        var loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> loop.execute(state));
    }
}