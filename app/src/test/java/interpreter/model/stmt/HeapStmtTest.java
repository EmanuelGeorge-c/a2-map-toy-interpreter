package interpreter.model.stmt;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeapStmtTest {
    private PrgState state;

    @BeforeEach
    void setup() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state); // Ref int v
    }

    // --- new tests ---
    @Test
    void newAllocatesAtAddressOneAndUpdatesTheVariable() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newWhenVariableNotDeclaredThrows() {
        assertThrows(StatementException.class,
                () -> new NewStmt("undeclared", new ValueExp(new IntValue(20))).execute(state));
    }

    @Test
    void newWhenVariableNotReferenceThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        assertThrows(StatementException.class,
                () -> new NewStmt("x", new ValueExp(new IntValue(20))).execute(state));
    }

    @Test
    void newWithValueOfWrongTypeThrows() {
        var exp = new ValueExp(new BoolValue(true));
        assertThrows(StatementException.class, () -> new NewStmt("v", exp).execute(state));
    }

    // --- rH tests ---
    @Test
    void readHeapReturnsStoredValue() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(42))).execute(state);
        var val = new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap());
        assertEquals(new IntValue(42), val);
    }

    @Test
    void readHeapNonReferenceExpressionThrows() {
        assertThrows(ExpressionException.class,
                () -> new ReadHeapExp(new ValueExp(new IntValue(10))).eval(state.getSymTable(), state.getHeap()));
    }

    @Test
    void readHeapAddressNotInHeapThrows() {
        // v is (0, int), address 0 is not in heap
        assertThrows(ExpressionException.class,
                () -> new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap()));
    }

    // --- wH tests ---
    @Test
    void writeHeapUpdatesLocationValue() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void writeHeapWhenVariableNotDeclaredThrows() {
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("unknown", new ValueExp(new IntValue(30))).execute(state));
    }

    @Test
    void writeHeapWhenVariableNotReferenceThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("x", new ValueExp(new IntValue(30))).execute(state));
    }

    @Test
    void writeHeapWhenAddressNotInHeapThrows() {
        // v is still (0, int)
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state));
    }

    @Test
    void writeHeapWithValueOfWrongTypeThrows() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new BoolValue(false))).execute(state));
    }
}