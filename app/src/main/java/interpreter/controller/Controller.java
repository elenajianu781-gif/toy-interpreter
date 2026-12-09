
package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Controller {

    private final IRepository repo;
    private boolean displayFlag;
    private ExecutorService executor;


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

    public void allStep() throws MyException,InterruptedException {
        // Create a pool of two worker threads
        executor = Executors.newFixedThreadPool(2);

        try {
            // Get all active program states
            List<PrgState> prgList =
                    removeCompletedPrg(repo.getPrgList());

            while (!prgList.isEmpty()) {

                // Run garbage collection between execution rounds
                collectGarbage(prgList);

                // Execute one step of every active thread
                oneStepForAllPrg(prgList);

                // Remove completed program states
                prgList = removeCompletedPrg(repo.getPrgList());
            }

        } finally {

            // Always shut down the executor
            executor.shutdownNow();
        }
    }

    private void display(PrgState prg) {
        if (displayFlag) {
            System.out.println(prg);
        }
    }


    private void collectGarbage(List<PrgState> prgList) {

        // Collect references from all active symbol tables
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(
                prgList.stream()
                        .flatMap(p -> p.getSymTable()
                                .toMap()
                                .values()
                                .stream())
                        .toList()
        );

        // Get the shared heap
        IHeap heap = prgList.getFirst().getHeap();

        // Remove unreachable heap locations
        heap.setContent(
                GarbageCollector.safeGarbageCollector(
                        roots, heap.getContent()
                )
        );
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        // Keep only the program states that still have statements to execute
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    void oneStepForAllPrg(List<PrgState> prgList)
            throws MyException, InterruptedException {

        // Log all program states before execution
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
        }

        // Create one task for each active program state
        List<Callable<Optional<PrgState>>> callList =
                prgList.stream()
                        .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                        .toList();

        // Store newly created program states
        List<PrgState> newPrgList = new ArrayList<>();

        // Execute all tasks and collect their results
        for (Future<Optional<PrgState>> future :
                executor.invokeAll(callList)) {

            try {
                future.get().ifPresent(newPrgList::add);

            } catch (ExecutionException e) {

                // Recover the original interpreter exception
                if (e.getCause() instanceof MyException me) {
                    throw me;
                }

                throw new MyException(
                        "unexpected error: " + e.getCause()
                );
            }
        }

        // Add the newly created threads
        prgList.addAll(newPrgList);

        // Log all program states after execution
        // Log and display all program states after execution
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            display(prg);
        }

        // Update the repository
        repo.setPrgList(prgList);
    }
}
