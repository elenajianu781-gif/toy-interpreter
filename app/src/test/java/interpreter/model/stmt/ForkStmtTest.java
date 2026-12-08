package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    // Fork must return a newly created program state
    @Test
    void forkReturnsNewProgramState() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        ForkStmt fork = new ForkStmt(new NopStmt());

        var result = fork.execute(parent);

        assertTrue(result.isPresent());
        assertNotSame(parent, result.orElseThrow());
    }

    // Parent and child must have different IDs
    @Test
    void forkCreatesChildWithDifferentId() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
    }

    // Each thread must have its own execution stack
    @Test
    void forkCreatesIndependentExeStack() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        assertNotSame(parent.getExeStack(), child.getExeStack());
        assertTrue(child.isNotCompleted());
    }

    // Parent and child share the same resources
    @Test
    void forkSharesHeapFileTableAndOut() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());
    }

    // The child receives a copy of the parent's symbol table
    @Test
    void forkCopiesSymbolTable() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent);
        new AssignStmt("v", new ValueExp(new IntValue(10)))
                .execute(parent);

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        assertNotSame(parent.getSymTable(), child.getSymTable());

        assertEquals(
                new IntValue(10),
                child.getSymTable().lookup("v")
        );
    }

    // Changing a child's variable must not affect the parent
    @Test
    void childAssignmentDoesNotAffectParent() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent);

        new AssignStmt("v", new ValueExp(new IntValue(10)))
                .execute(parent);

        IStmt body = new AssignStmt(
                "v",
                new ValueExp(new IntValue(32))
        );

        PrgState child = new ForkStmt(body)
                .execute(parent).orElseThrow();

        child.oneStep();

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v")
        );

        assertEquals(
                new IntValue(10),
                parent.getSymTable().lookup("v")
        );
    }
}