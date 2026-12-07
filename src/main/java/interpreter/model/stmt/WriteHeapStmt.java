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

public record WriteHeapStmt(String varName, IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "wH: " + varName + " is not declared"
            );
        }

        if (!(symTable.lookup(varName) instanceof RefValue ref)) {
            throw new StatementException(
                    "wH: " + varName + " is not a reference"
            );
        }

        if (!heap.isDefined(ref.address())) {
            throw new StatementException(
                    "wH: address " + ref.address() + " is not in the heap"
            );
        }

        IValue value = exp.eval(symTable, heap);

        if (!value.getType().equals(ref.locationType())) {
            throw new StatementException(
                    "wH: " + exp + " has type " + value.getType()
                            + ", expected " + ref.locationType()
            );
        }

        heap.update(ref.address(), value);

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the variable exists
        if (!typeEnv.isDefined(varName)) {
            throw new TypeCheckException("wH: " + varName + " is not declared");
        }

        // Get the variable and expression types
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);

        // Check if the reference type matches
        if (!typeVar.equals(new RefType(typeExp))) {
            throw new TypeCheckException(
                    "wH: the variable has type " + typeVar
                            + ", the expression has type " + typeExp
            );
        }

        // Return the unchanged environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }
}