package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record NewStmt(String varName, IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();

        // Check if the variable exists
        if (!symTable.isDefined(varName)) {
            throw new StatementException("new: " + varName + " is not declared");
        }

        // Check if the variable is a reference
        if (!(symTable.lookup(varName) instanceof RefValue ref)) {
            throw new StatementException("new: " + varName + " is not a reference");
        }

        IValue value = exp.eval(symTable, state.getHeap());

        // Check if the types match
        if (!value.getType().equals(ref.locationType())) {
            throw new StatementException(
                    "new: " + exp + " has type " + value.getType()
                            + ", expected " + ref.locationType()
            );
        }

        // Allocate memory and update the reference
        int address = state.getHeap().allocate(value);

        symTable.update(varName, new RefValue(address, ref.locationType()));

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the variable exists
        if (!typeEnv.isDefined(varName)) {
            throw new TypeCheckException("new: " + varName + " is not declared");
        }

        // Get the variable and expression types
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);

        // Check if the reference type matches
        if (!typeVar.equals(new RefType(typeExp))) {
            throw new TypeCheckException(
                    "new: the variable has type " + typeVar
                            + ", the expression has type " + typeExp
            );
        }

        // Return the unchanged environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp + ")";
    }
}