package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import interpreter.model.type.RefType;
import interpreter.model.value.RefValue;
import java.util.List;
import java.util.Map;

class ControllerTest {

    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();                   // display off
        return state;
    }

//    private static PrgState run(IStmt program) throws Exception {
//        PrgState state = PrgState.of(program);
//        Controller controller = new Controller(new Repository(state,"test.log"), false);
//        controller.allStep();
//        return state;
//    }

    @Test
    void oneStepOnEmptyStackThrowsException() throws Exception {
        PrgState emptyState = PrgState.of(new NopStmt());
        emptyState.oneStep();

        var ex = assertThrows(StatementException.class, emptyState::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();

        Controller controller = new Controller(
                new Repository(running, dir.resolve("rem.txt").toString()), false);
        List<PrgState> remaining = controller.removeCompletedPrg(List.of(running, completed));

        assertEquals(1, remaining.size());
        assertSame(running, remaining.getFirst());
    }

    @Test
    void example11ExecutesConcurrentlyAndProducesExpectedState() throws Exception {
        PrgState mainState = PrgState.of(Examples.EX14);
        var repo = new Repository(mainState, dir.resolve("log11.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(new IntValue(10), mainState.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), mainState.getSymTable().lookup("a"));
        assertEquals(new IntValue(30), mainState.getHeap().get(1));
        assertEquals(1, mainState.getHeap().getContent().size());

        var out = mainState.getOut().toList();
        assertEquals(4, out.size());
        assertTrue(out.contains(new IntValue(10)));
        assertTrue(out.contains(new IntValue(32)));
        assertEquals(2, out.stream().filter(v -> v.equals(new IntValue(30))).count());

        String log = Files.readString(dir.resolve("log11.txt"));
        assertTrue(log.contains("Id: " + mainState.getId()));
        assertTrue(log.contains("v --> 32"));
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildThread() throws Exception {
        // Ref int a; new(a, 50); fork(print(rH(a))); a = (null/nouă referință)
        IStmt program = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("a", new ValueExp(new IntValue(50))),
                        new CompStmt(
                                new ForkStmt(new PrintStmt(new ReadHeapExp(new VarExp("a")))),
                                new NewStmt("a", new ValueExp(new IntValue(99)))
                        )
                )
        );

        PrgState state = run(program);
        assertEquals(List.of(new IntValue(50)), state.getOut().toList());
        assertEquals(new IntValue(99), state.getHeap().get(2));
    }

    private IStmt buildFileProgram(Path inputFile) {
        return new CompStmt(
                new VarDeclStmt("varf", new StringType()),
                new CompStmt(
                        new AssignStmt("varf", new ValueExp(new StringValue(inputFile.toString()))),
                        new CompStmt(
                                new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(
                                        new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(
                                                new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(
                                                        new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(
                                                                new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(
                                                                        new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        IStmt program = buildFileProgram(in);
        PrgState s = run(program);
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"),      d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void example1ExecutesCorrectly() throws Exception {
        // int v; v=2; print(v)
        IStmt ex1 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))
                )
        );

        PrgState state = run(ex1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2ExecutesCorrectly() throws Exception {
        // int a; int b; a=2+3*5; b=a+1; print(b)
        IStmt ex2 = new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new CompStmt(
                        new VarDeclStmt("b", new IntType()),
                        new CompStmt(
                                new AssignStmt("a", new ArithExp(
                                        ArithOp.ADD,
                                        new ValueExp(new IntValue(2)),
                                        new ArithExp(ArithOp.MUL, new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5)))
                                )),
                                new CompStmt(
                                        new AssignStmt("b", new ArithExp(
                                                ArithOp.ADD,
                                                new VarExp("a"),
                                                new ValueExp(new IntValue(1))
                                        )),
                                        new PrintStmt(new VarExp("b"))
                                )
                        )
                )
        );

        PrgState state = run(ex2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }



    @Test
    void logFileContainsTheFiveSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"),      d = log.indexOf("FileTable:"),
                e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }

    @Test
    void ex6_heapAllocationAndReferences() throws Exception {
        PrgState state = run(Examples.EX8);

        assertEquals(
                Map.of(1, new IntValue(20), 2, new RefValue(1, new IntType())),
                state.getHeap().getContent()
        );
        assertEquals(
                Map.of(
                        "v", new RefValue(1, new IntType()),
                        "a", new RefValue(2, new RefType(new IntType()))
                ),
                state.getSymTable().toMap()
        );
        assertEquals(
                List.of(
                        new RefValue(1, new IntType()),
                        new RefValue(2, new RefType(new IntType()))
                ),
                state.getOut().toList()
        );
    }

    @Test
    void ex7_readHeapSingleAndNested() throws Exception {
        PrgState state = run(Examples.EX9);

        assertEquals(List.of(new IntValue(20), new IntValue(25)), state.getOut().toList());
    }

    @Test
    void ex8_writeHeapUpdatesStoredValue() throws Exception {
        PrgState state = run(Examples.EX10);

        assertEquals(Map.of(1, new IntValue(30)), state.getHeap().getContent());
        assertEquals(Map.of("v", new RefValue(1, new IntType())), state.getSymTable().toMap());
        assertEquals(List.of(new IntValue(20), new IntValue(35)), state.getOut().toList());
    }

    @Test
    void ex9_safeGarbageCollectorKeepsTransitivelyReachableAddress() throws Exception {
        PrgState state = run(Examples.EX11);

        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
        assertEquals(
                Map.of(
                        1, new IntValue(20),
                        2, new RefValue(1, new IntType()),
                        3, new IntValue(30)
                ),
                state.getHeap().getContent()
        );
    }

    @Test
    void ex10_whileLoopCountdown() throws Exception {
        PrgState state = run(Examples.EX12);

        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().toList()
        );
    }
}

