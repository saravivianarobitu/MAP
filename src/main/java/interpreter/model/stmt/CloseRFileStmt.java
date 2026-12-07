package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;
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

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Get the expression type
        IType typeExp = exp.typecheck(typeEnv);

        // Check if the file name is a string
        if (!typeExp.equals(new StringType())) {
            throw new TypeCheckException("closeRFile: expression is not a string");
        }

        // Return the unchanged environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }
}