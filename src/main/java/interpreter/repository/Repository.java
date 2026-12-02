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

    private List<PrgState> programs = new ArrayList<>();

    private final String logFilePath;

    // Constructor with a custom log file
    public Repository(PrgState state, String logFilePath) {
        programs.add(state);
        this.logFilePath = logFilePath;
    }

    // Old constructor for A2
    public Repository(PrgState state) {
        this(state, "log.txt");
    }

    // Returns a copy of the program states list
    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(programs);
    }

    // Replaces the list of program states
    @Override
    public void setPrgList(List<PrgState> prgList) {
        programs = new ArrayList<>(prgList);
    }

    // Logs a specific program state
    @Override
    public void logPrgStateExec(PrgState state) throws MyException {

        try (var logFile = new PrintWriter(
                new BufferedWriter(
                        new FileWriter(logFilePath, true)
                )
        )) {

            logFile.println(state.toLogString());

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