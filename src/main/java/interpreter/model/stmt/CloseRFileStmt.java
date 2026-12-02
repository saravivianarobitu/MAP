package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record CloseRFileStmt(IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();
        var fileTable = state.getFileTable();

        // Check if the expression is StringValue
        if (!(exp.eval(symTable, state.getHeap()) instanceof StringValue fileName)) {
            throw new StatementException(
                    "closeRFile: " + exp + " is not a string"
            );
        }

        // Check if the file is opened
        if (!fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "closeRFile: file " + fileName + " is not open"
            );
        }

        try {
            BufferedReader reader = fileTable.lookup(fileName);

            reader.close();

            fileTable.remove(fileName);

        } catch (IOException e) {
            throw new StatementException(
                    "closeRFile: cannot close file " + fileName +
                            ": " + e.getMessage()
            );
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }
}