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

    // A3
    private final String logFilePath;

    // new constructor
    public Repository(PrgState state, String logFilePath) {
        programs.add(state);
        this.logFilePath = logFilePath;
    }

    // old constructor for a2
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

            logFile.println(getCrtPrg().toLogString());             //get the current state of the program and save it in the log file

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