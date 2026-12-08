
package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
class NopStmtTest {

    @Test
    void testExecute() {
        PrgState state = PrgState.of(new NopStmt());

        NopStmt stmt = new NopStmt();

        Optional<PrgState> result = stmt.execute(state);

        assertTrue(result.isEmpty());
        assertFalse(state.getSymTable().isDefined("x"));
        assertTrue(state.getOut().isEmpty());
    }
}
