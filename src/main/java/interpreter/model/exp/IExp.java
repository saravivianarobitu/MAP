package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.IValue;
import interpreter.model.type.IType;

public interface IExp {

    // Evaluates an expression using the symbol table and heap
    IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException;


    default IValue eval(IDictionary<String, IValue> symTable) throws MyException {
        return eval(symTable, new MyHeap());
    }

    IType typecheck(IDictionary<String, IType> typeEnv) throws MyException;
}