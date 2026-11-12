package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {

    private final List<PrgState> programs = new ArrayList<>();

    // NOU PENTRU A3
    private final String logFilePath;

    // CONSTRUCTOR NOU
    public Repository(PrgState state, String logFilePath) {
        programs.add(state);
        this.logFilePath = logFilePath;
    }

    // PASTRAM CONSTRUCTORUL VECHI PENTRU A2
    public Repository(PrgState state) {
        this(state, "log.txt");
    }

    @Override
    public PrgState getCrtPrg() {
        return programs.get(0);
    }

    // A3
    @Override
    public void logPrgStateExec() throws MyException {

        try (var logFile = new PrintWriter(
                new BufferedWriter(
                        new FileWriter(logFilePath, true)
                )
        )) {

            logFile.println(getCrtPrg().toLogString());

            if (logFile.checkError()) {
                throw new RepositoryException(
                        "cannot write the log file " + logFilePath
                );
            }

        } catch (IOException e) {

            throw new RepositoryException(
                    "cannot write the log file " +
                            logFilePath + ": " + e.getMessage()
            );
        }
    }
}