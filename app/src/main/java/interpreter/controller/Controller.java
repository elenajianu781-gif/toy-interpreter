
package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

public class Controller {

    private final IRepository repo;
    private boolean displayFlag;


    public Controller(IRepository repo) {
        this(repo, false);
    }

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }


    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state)
            throws MyException {

        state.oneStep();

        return state;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();

        repo.logPrgStateExec(prg);
        display(prg);

        while (!prg.getExeStack().isEmpty()) {
            oneStep(prg);

            // Log the state before garbage collection
            repo.logPrgStateExec(prg);

            // Remove unreachable heap locations
            prg.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(
                                    prg.getSymTable().toMap().values()
                            ),
                            prg.getHeap().getContent()
                    )
            );

            // Log the state after garbage collection
            repo.logPrgStateExec(prg);

            display(prg);
        }
    }

    private void display(PrgState prg) {
        if (displayFlag) {
            System.out.println(prg);
        }
    }
}
