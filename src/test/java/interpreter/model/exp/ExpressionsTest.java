package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ExpressionsTest {

    private final IDictionary<String, IValue> symTable = new MyDictionary<>();

    private IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    private IExp bool(boolean b) {
        return new ValueExp(new BoolValue(b));
    }

    @Test
    void testValueExp() throws MyException {
        assertEquals(new IntValue(10), num(10).eval(symTable));
        assertEquals(new BoolValue(true), bool(true).eval(symTable));
    }

    @Test
    void testVarExp() throws MyException {
        symTable.put("a", new IntValue(10));

        assertEquals(new IntValue(10),
                new VarExp("a").eval(symTable));
    }

    @Test
    void testUndefinedVariable() {
        assertThrows(ExpressionException.class,
                () -> new VarExp("a").eval(symTable));
    }

    @Test
    void testArithmeticOperators() throws MyException {
        assertEquals(new IntValue(8),
                new ArithExp(ArithOp.ADD, num(5), num(3)).eval(symTable));

        assertEquals(new IntValue(2),
                new ArithExp(ArithOp.SUB, num(5), num(3)).eval(symTable));

        assertEquals(new IntValue(15),
                new ArithExp(ArithOp.MUL, num(5), num(3)).eval(symTable));

        assertEquals(new IntValue(2),
                new ArithExp(ArithOp.DIV, num(6), num(3)).eval(symTable));
    }

    @Test
    void testOperatorPrecedence() throws MyException {
        IExp exp = new ArithExp(ArithOp.ADD, num(2),
                new ArithExp(ArithOp.MUL, num(3), num(5)));

        assertEquals(new IntValue(17), exp.eval(symTable));
    }

    @Test
    void testDivisionByZero() {
        IExp exp = new ArithExp(ArithOp.DIV, num(5), num(0));

        assertThrows(ExpressionException.class,
                () -> exp.eval(symTable));
    }

    @Test
    void testWrongArithmeticType() {
        IExp exp = new ArithExp(ArithOp.ADD, bool(true), num(5));

        assertThrows(ExpressionException.class,
                () -> exp.eval(symTable));
    }

    @Test
    void testLogicalOperators() throws MyException {
        assertEquals(new BoolValue(false),
                new LogicExp(LogicOp.AND, bool(true), bool(false)).eval(symTable));

        assertEquals(new BoolValue(true),
                new LogicExp(LogicOp.OR, bool(true), bool(false)).eval(symTable));
    }

    @Test
    void testWrongLogicalType() {
        IExp exp = new LogicExp(LogicOp.AND, num(5), bool(true));

        assertThrows(ExpressionException.class,
                () -> exp.eval(symTable));
    }
}