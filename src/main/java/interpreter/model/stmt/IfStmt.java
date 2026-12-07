package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.BoolType;
import interpreter.model.value.IValue;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        // Evaluate the condition using the heap
        IValue value = cond.eval(state.getSymTable(), state.getHeap());

        if (!(value instanceof BoolValue)) {
            throw new StatementException("condition is not a boolean");
        }

        BoolValue boolValue = (BoolValue) value;

        if (boolValue.val()) {
            state.getExeStack().push(thenS);
        } else {
            state.getExeStack().push(elseS);
        }

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the condition is a boolean
        if (!cond.typecheck(typeEnv).equals(new BoolType())) {
            throw new TypeCheckException("if: condition is not a boolean");
        }

        // Check both branches using separate copies
        thenS.typecheck(typeEnv.copy());
        elseS.typecheck(typeEnv.copy());

        // Return the original environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "(if " + cond + " then " + thenS + " else " + elseS + ")";
    }
}