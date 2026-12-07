package interpreter.model.exp;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

public record ReadHeapExp(IExp exp) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap)
            throws MyException {

        // Evaluate the expression
        IValue value = exp.eval(symTable, heap);

        // Check if the value is a reference
        if (!(value instanceof RefValue ref)) {
            throw new ExpressionException("rH: expression is not a reference");
        }

        // Read the value from the heap
        try {
            return heap.get(ref.address());
        } catch (ADTException e) {
            throw new ExpressionException(
                    "rH: address " + ref.address() + " is not in the heap"
            );
        }
    }

    // A6
    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        if (exp.typecheck(typeEnv) instanceof RefType(IType inner)) {
            return inner;
        }

        throw new TypeCheckException("rH: expression is not a reference");
    }

    @Override
    public String toString() {
        return "rH(" + exp + ")";
    }
}