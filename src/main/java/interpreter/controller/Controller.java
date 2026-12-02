package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    // Executes the entire program
    public void allStep() throws MyException {

        PrgState prg = repo.getCrtPrg();

        repo.logPrgStateExec();

        if (displayFlag) {
            System.out.println(prg);
        }

        while (prg.isNotCompleted()) {

            prg.oneStep();

            // Log the state before garbage collection
            repo.logPrgStateExec();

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
            repo.logPrgStateExec();

            if (displayFlag) {
                System.out.println(prg);
            }
        }
    }
}