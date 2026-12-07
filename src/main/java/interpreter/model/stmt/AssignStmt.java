package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;
import interpreter.model.exp.IExp;

import java.util.Optional;

public record AssignStmt(String id, IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();

        if (!symTable.isDefined(id)) {
            throw new StatementException("variable " + id + " was not declared");
        }

        // Evaluate the expression using the heap
        IValue val = exp.eval(symTable, state.getHeap());

        if (!val.getType().equals(symTable.lookup(id).getType())) {
            throw new StatementException(
                    "declared type of variable " + id +
                            " and type of the assigned expression do not match"
            );
        }

        symTable.update(id, val);

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the variable exists
        if (!typeEnv.isDefined(id)) {
            throw new TypeCheckException(
                    "variable " + id + " is not declared"
            );
        }

        // Get the types of the variable and expression
        IType typeVar = typeEnv.lookup(id);
        IType typeExp = exp.typecheck(typeEnv);

        // Check if the types match
        if (!typeVar.equals(typeExp)) {
            throw new TypeCheckException(
                    "assignment " + this + ": the variable has type "
                            + typeVar + ", the expression has type " + typeExp
            );
        }

        return typeEnv;
    }

    @Override
    public String toString() {
        return id + " = " + exp;
    }
}