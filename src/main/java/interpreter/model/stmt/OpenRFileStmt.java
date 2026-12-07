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
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;

public record OpenRFileStmt(IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        // Evaluate the file name using the heap
        if (!(exp.eval(state.getSymTable(), state.getHeap()) instanceof StringValue fileName)) {
            throw new StatementException(
                    "openRFile: " + exp + " is not a string"
            );
        }

        var fileTable = state.getFileTable();

        if (fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "openRFile: " + fileName + " is already open"
            );
        }

        try {
            var reader = new BufferedReader(
                    new FileReader(fileName.val())
            );

            fileTable.put(fileName, reader);

        } catch (IOException e) {
            throw new StatementException(
                    "openRFile: cannot open " + fileName +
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
            throw new TypeCheckException("openRFile: expression is not a string");
        }

        // Return the unchanged environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "openRFile(" + exp + ")";
    }
}