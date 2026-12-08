
package interpreter.repository;

import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void testGetCurrentProgram() {

        PrgState state = PrgState.of(new NopStmt());

        Repository repository = new Repository(state,"log-test.txt");

        assertSame(state, repository.getPrgList().getFirst());
    }

    @Test
    void testRepositoryContainsMainProgram() {
        PrgState state = PrgState.of(new NopStmt());

        IRepository repo = new Repository(state, "testLog.txt");

        assertEquals(1, repo.getPrgList().size());
        assertSame(state, repo.getPrgList().getFirst());
    }

    // The repository can store multiple program states
    @Test
    void testSetPrgList() {
        PrgState state1 = PrgState.of(new NopStmt());
        PrgState state2 = PrgState.of(new NopStmt());

        IRepository repo = new Repository(state1, "testLog.txt");

        repo.setPrgList(List.of(state1, state2));

        assertEquals(2, repo.getPrgList().size());
        assertSame(state1, repo.getPrgList().get(0));
        assertSame(state2, repo.getPrgList().get(1));
    }

    // The returned list is a copy of the internal list
    @Test
    void testGetPrgListReturnsCopy() {
        PrgState state = PrgState.of(new NopStmt());

        IRepository repo = new Repository(state, "testLog.txt");

        List<PrgState> copy = repo.getPrgList();

        copy.clear();

        assertEquals(1, repo.getPrgList().size());
    }

    // The repository stores a copy of the received list
    @Test
    void testSetPrgListStoresCopy() {
        PrgState state = PrgState.of(new NopStmt());

        IRepository repo = new Repository(state, "testLog.txt");

        List<PrgState> list = new ArrayList<>();
        list.add(state);

        repo.setPrgList(list);

        list.clear();

        assertEquals(1, repo.getPrgList().size());
    }
}
