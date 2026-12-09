package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import interpreter.model.stmt.IStmt;
import interpreter.view.Examples;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import interpreter.model.exp.ReadHeapExp;
class ControllerTest {


    private PrgState runProgram(IStmt program) throws MyException,InterruptedException {

        PrgState state = PrgState.of(program);

        Repository repository = new Repository(state,"log-test.txt");
        Controller controller = new Controller(repository);

        controller.setDisplayFlag(false);
        controller.allStep();

        return state;
    }


    @Test
    void testOneStep() throws MyException {

        PrgState state = PrgState.of(
                new PrintStmt(new ValueExp(new IntValue(10)))
        );

        Repository repository = new Repository(state,"log-test.txt");
        Controller controller = new Controller(repository);

        controller.oneStep(state);

        assertEquals(1, state.getOut().size());
        assertEquals(
                new IntValue(10),
                state.getOut().get(0)
        );

        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void testEmptyStack() throws MyException {

        PrgState state = PrgState.of(new NopStmt());

        Repository repository = new Repository(state,"log-test.txt");
        Controller controller = new Controller(repository);

        controller.oneStep(state);

        assertThrows(
                MyException.class,
                () -> controller.oneStep(state)
        );
    }


    @Test
    void testAllStep() throws MyException,InterruptedException {

        IStmt program = new CompStmt(
                new VarDeclStmt("x", new IntType()),
                new CompStmt(
                        new AssignStmt(
                                "x",
                                new ValueExp(new IntValue(10))
                        ),
                        new PrintStmt(new VarExp("x"))
                )
        );

        PrgState state = PrgState.of(program);

        Repository repository = new Repository(state,"log-test.txt");
        Controller controller = new Controller(repository);

        controller.allStep();

        PrgState result = repository.getPrgList().getFirst();

        assertTrue(result.getExeStack().isEmpty());

        assertEquals(
                new IntValue(10),
                result.getSymTable().lookup("x")
        );

        assertEquals(1, result.getOut().size());

        assertEquals(
                new IntValue(10),
                result.getOut().get(0)
        );
    }


    @Test
    void testEmptyStackThrowsStatementException() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        Controller controller = new Controller(new Repository(state,"log-test.txt"));

        controller.oneStep(state);

        assertThrows(
                StatementException.class,
                () -> controller.oneStep(state)
        );
    }

    @Test
    void testExample1() throws MyException,InterruptedException {

        PrgState state = runProgram(Examples.EX1);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(2),
                state.getOut().get(0)
        );
    }

    @Test
    void testExample2() throws MyException,InterruptedException {

        PrgState state = runProgram(Examples.EX2);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(18),
                state.getOut().get(0)
        );
    }

    @Test
    void testExample3() throws MyException,InterruptedException {

        PrgState state = runProgram(Examples.EX3);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(2),
                state.getOut().get(0)
        );
    }


    @TempDir
    Path dir;

    @Test
    void logFileContainsFiveSectionsInOrder() throws Exception {
        PrgState state = PrgState.of(
                new PrintStmt(new ValueExp(new IntValue(10)))
        );

        Path logPath = dir.resolve("log.txt");

        Repository repo = new Repository(
                state,
                logPath.toString()
        );

        Controller controller = new Controller(repo);
        controller.setDisplayFlag(false);
        controller.allStep();

        String log = Files.readString(logPath);

        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        int e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }


    @Test
    void fileExampleReadsBothNumbersAndClosesFile()
            throws Exception {

        Path input = dir.resolve("test.in");
        Files.writeString(input, "15\n50\n");

        PrgState state = PrgState.of(
                Examples.fileExample(input.toString())
        );

        Repository repo = new Repository(
                state,
                dir.resolve("log4.txt").toString()
        );

        new Controller(repo, false).allStep();

        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void relationalExamplePrintsFive() throws Exception {
        PrgState state = PrgState.of(Examples.EX5);

        Repository repo = new Repository(
                state,
                dir.resolve("log5.txt").toString()
        );

        new Controller(repo, false).allStep();

        assertEquals(new IntValue(5), state.getOut().get(0));
    }


    @Test
    void fileExampleWithEmptyFilePrintsZeros() throws Exception {
        Path input = dir.resolve("empty.in");
        Files.writeString(input, "");

        PrgState state = PrgState.of(
                Examples.fileExample(input.toString())
        );

        Repository repo = new Repository(
                state,
                dir.resolve("empty-log.txt").toString()
        );

        new Controller(repo, false).allStep();

        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void testExample6() throws MyException,InterruptedException {
        PrgState state = runProgram(Examples.Ex6);

        assertEquals(new RefValue(1, new IntType()),
                state.getOut().get(0));
        assertEquals(new RefValue(2, new RefType(new IntType())),
                state.getOut().get(1));
    }

    @Test
    void testExample7() throws MyException,InterruptedException {
        PrgState state = runProgram(Examples.EX7);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(25), state.getOut().get(1));
    }

    @Test
    void testExample8() throws MyException ,InterruptedException{
        PrgState state = runProgram(Examples.EX8);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(35), state.getOut().get(1));
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void testExample9() throws MyException,InterruptedException {
        PrgState state = runProgram(Examples.EX9);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void testExample10() throws MyException,InterruptedException {
        PrgState state = runProgram(Examples.EX10);

        assertEquals(5, state.getOut().size());

        for (int i = 0; i < 5; i++) {
            assertEquals(new IntValue(4 - i),
                    state.getOut().get(i));
        }
    }

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates()
            throws MyException {

        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());

        // Complete the second program state
        completed.oneStep();

        Repository repo = new Repository(
                running,
                dir.resolve("scheduler-log.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        // Filter the program states
        List<PrgState> result = controller.removeCompletedPrg(
                List.of(running, completed)
        );

        assertEquals(1, result.size());
        assertSame(running, result.getFirst());
    }

    @Test
    void schedulerExecutesChildThread()
            throws MyException, InterruptedException {

        IStmt program = new ForkStmt(
                new PrintStmt(
                        new ValueExp(new IntValue(42))
                )
        );

        PrgState state = runProgram(program);

        // The child must execute even if the parent has completed
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(42),
                state.getOut().get(0)
        );

        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void schedulerExecutesMultipleChildThreads()
            throws MyException, InterruptedException {

        IStmt program = new CompStmt(
                new ForkStmt(
                        new PrintStmt(
                                new ValueExp(new IntValue(10))
                        )
                ),
                new ForkStmt(
                        new PrintStmt(
                                new ValueExp(new IntValue(20))
                        )
                )
        );

        PrgState state = runProgram(program);

        assertEquals(2, state.getOut().size());

        // Both values must be present
        var output = List.of(
                state.getOut().get(0),
                state.getOut().get(1)
        );

        assertTrue(output.contains(new IntValue(10)));
        assertTrue(output.contains(new IntValue(20)));
    }

    @Test
    void garbageCollectorKeepsAddressReferencedOnlyByChild()
            throws MyException, InterruptedException {

        IStmt program = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),

                new CompStmt(
                        new NewStmt(
                                "a",
                                new ValueExp(new IntValue(42))
                        ),

                        new CompStmt(
                                new ForkStmt(
                                        new CompStmt(
                                                new NopStmt(),
                                                new PrintStmt(
                                                        new ReadHeapExp(
                                                                new VarExp("a")
                                                        )
                                                )
                                        )
                                ),

                                new NewStmt(
                                        "a",
                                        new ValueExp(new IntValue(99))
                                )
                        )
                )
        );

        PrgState state = runProgram(program);

        // The child must still be able to read the old address
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(42),
                state.getOut().get(0)
        );
    }

    @Test
    void testExample11()
            throws MyException, InterruptedException {

        PrgState state = runProgram(Examples.EX11);

        // Check the number of printed values
        assertEquals(4, state.getOut().size());

        // Check the execution output
        assertEquals(new IntValue(10), state.getOut().get(0));
        assertEquals(new IntValue(30), state.getOut().get(1));
        assertEquals(new IntValue(32), state.getOut().get(2));
        assertEquals(new IntValue(30), state.getOut().get(3));

        // Check the shared heap
        assertEquals(new IntValue(30), state.getHeap().get(1));

        // The parent's variable must remain unchanged
        assertEquals(
                new IntValue(10),
                state.getSymTable().lookup("v")
        );

        assertTrue(state.getExeStack().isEmpty());
    }


}
