package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record CompStmt(IStmt first, IStmt second) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) {

        state.getExeStack().push(second);
        state.getExeStack().push(first);

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check the first statement
        var newTypeEnv = first.typecheck(typeEnv);

        // Check the second statement using the updated environment
        return second.typecheck(newTypeEnv);
    }

    @Override
    public String toString() {
        return "(" + first + "; " + second + ")";
    }
}