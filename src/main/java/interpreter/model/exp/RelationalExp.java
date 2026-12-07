package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record RelationalExp(RelOp op, IExp left, IExp right) implements IExp {

    // Compares two integer expressions
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap)
            throws MyException {

        IValue leftValue = left.eval(symTable, heap);

        if (!(leftValue instanceof IntValue n1)) {
            throw new ExpressionException("first operand is not an integer");
        }

        IValue rightValue = right.eval(symTable, heap);

        if (!(rightValue instanceof IntValue n2)) {
            throw new ExpressionException("second operand is not an integer");
        }

        boolean result = switch (op) {
            case LT -> n1.val() < n2.val();
            case LE -> n1.val() <= n2.val();
            case EQ -> n1.val() == n2.val();
            case NE -> n1.val() != n2.val();
            case GT -> n1.val() > n2.val();
            case GE -> n1.val() >= n2.val();
        };

        return new BoolValue(result);
    }

    // A6
    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        IType t1 = left.typecheck(typeEnv);
        IType t2 = right.typecheck(typeEnv);

        if (!t1.equals(new IntType())) {
            throw new TypeCheckException("first operand is not an integer");
        }

        if (!t2.equals(new IntType())) {
            throw new TypeCheckException("second operand is not an integer");
        }

        return new BoolType();
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}