package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        IValue value = cond.eval(state.getSymTable(), state.getHeap());

        if (!(value instanceof BoolValue boolValue)) {
            throw new StatementException("while: condition is not a boolean");
        }

        if (boolValue.val()) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the condition is a boolean
        if (!cond.typecheck(typeEnv).equals(new BoolType())) {
            throw new TypeCheckException("while: condition is not a boolean");
        }

        // Check the loop body using a copy
        body.typecheck(typeEnv.copy());

        // Return the original environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "(while (" + cond + ") " + body + ")";
    }
}