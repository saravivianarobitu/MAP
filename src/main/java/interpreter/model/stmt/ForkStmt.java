package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record ForkStmt(IStmt stmt) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        // Create a new program state for the child thread
        PrgState child = new PrgState(
                new MyStack<>(),
                state.getSymTable().copy(),
                state.getOut(),
                state.getFileTable(),
                state.getHeap(),
                stmt
        );

        return Optional.of(child);
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check the child statement using a copy
        stmt.typecheck(typeEnv.copy());

        // Return the original environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "fork(" + stmt + ")";
    }
}