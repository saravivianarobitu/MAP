package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import java.util.stream.Collectors;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    // A5 - executor used to run program states in parallel
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    // Removes program states that have finished execution
    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {

        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    // Executes one step for every active program state
    void oneStepForAllPrg(List<PrgState> prgList)
            throws MyException, InterruptedException {

        // Log all program states before execution
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
        }

        // Create one task for each program state
        List<Callable<Optional<PrgState>>> callList =
                prgList.stream()
                        .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                        .toList();

        // Stores the new program states created by fork
        List<PrgState> newPrgList = new ArrayList<>();

        // Execute all tasks in parallel
        for (Future<Optional<PrgState>> future :
                executor.invokeAll(callList)) {

            try {

                future.get().ifPresent(newPrgList::add);

            } catch (ExecutionException e) {

                if (e.getCause() instanceof MyException me) {
                    throw me;
                }

                throw new MyException(
                        "unexpected error: " + e.getCause()
                );
            }
        }

        // Add newly created threads
        prgList.addAll(newPrgList);

        // Log and display all program states after execution
        for (PrgState prg : prgList) {

            repo.logPrgStateExec(prg);

            if (displayFlag) {
                System.out.println(prg);
            }
        }

        // Update the repository
        repo.setPrgList(prgList);
    }

    // Garbage collection using the SymTables of all active threads
    void collectGarbage(List<PrgState> prgList) {

        if (prgList.isEmpty()) {
            return;
        }

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(
                        prgList.stream()
                                .flatMap(p -> p.getSymTable()
                                        .toMap().values().stream())
                                .toList()
                );

        IHeap heap = prgList.get(0).getHeap();

        heap.setContent(
                GarbageCollector.safeGarbageCollector(
                        roots,
                        heap.getContent()
                )
        );
    }

    // Executes the entire program
    public void allStep()
            throws MyException, InterruptedException {

        executor = Executors.newFixedThreadPool(2);

        try {

            List<PrgState> prgList =
                    removeCompletedPrg(repo.getPrgList());

            while (!prgList.isEmpty()) {

                // Remove unreachable heap locations
                collectGarbage(prgList);

                // Execute one step for every active thread
                oneStepForAllPrg(prgList);

                // Remove completed threads
                prgList = removeCompletedPrg(repo.getPrgList());
            }

        } finally {

            // Always shut down the executor
            executor.shutdownNow();
        }
    }

    // A7 - Execute one round of all active program states
    public boolean runOneRound() throws MyException, InterruptedException {

        if (executor == null) {
            executor = Executors.newFixedThreadPool(2);
        }

        List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());

        if (prgList.isEmpty()) {
            shutdown();
            return false;
        }

        try {
            collectGarbage(prgList);
            oneStepForAllPrg(prgList);

            return true;

        } catch (MyException | InterruptedException e) {
            shutdown();
            throw e;
        }
    }

    // A7 - Check if all program states have finished
    public boolean isFinished() {
        return removeCompletedPrg(repo.getPrgList()).isEmpty();
    }


    // A7 - Provide program states to the GUI
    public List<PrgState> getPrgList() {
        return repo.getPrgList();
    }

    // A7 - Shut down the executor
    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}