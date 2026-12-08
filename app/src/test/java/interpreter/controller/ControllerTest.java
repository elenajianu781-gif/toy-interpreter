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

class ControllerTest {


    private PrgState runProgram(IStmt program) throws MyException {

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
    void testAllStep() throws MyException {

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
    void testExample1() throws MyException {

        PrgState state = runProgram(Examples.EX1);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(2),
                state.getOut().get(0)
        );
    }

    @Test
    void testExample2() throws MyException {

        PrgState state = runProgram(Examples.EX2);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(18),
                state.getOut().get(0)
        );
    }

    @Test
    void testExample3() throws MyException {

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
    void testExample6() throws MyException {
        PrgState state = runProgram(Examples.Ex6);

        assertEquals(new RefValue(1, new IntType()),
                state.getOut().get(0));
        assertEquals(new RefValue(2, new RefType(new IntType())),
                state.getOut().get(1));
    }

    @Test
    void testExample7() throws MyException {
        PrgState state = runProgram(Examples.EX7);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(25), state.getOut().get(1));
    }

    @Test
    void testExample8() throws MyException {
        PrgState state = runProgram(Examples.EX8);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(35), state.getOut().get(1));
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void testExample9() throws MyException {
        PrgState state = runProgram(Examples.EX9);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void testExample10() throws MyException {
        PrgState state = runProgram(Examples.EX10);

        assertEquals(5, state.getOut().size());

        for (int i = 0; i < 5; i++) {
            assertEquals(new IntValue(4 - i),
                    state.getOut().get(i));
        }
    }




}
