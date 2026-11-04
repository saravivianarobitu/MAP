package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RelationalExpTest {
    private boolean eval(RelOp op, int left, int right) throws Exception {
        var expression = new RelationalExp(
                op,
                new ValueExp(new IntValue(left)),
                new ValueExp(new IntValue(right))
        );

        return ((BoolValue) expression.eval(new MyDictionary<>())).val();
    }

    @Test
    void eachOperatorProducesTrueAndFalse() throws Exception {
        assertTrue(eval(RelOp.LT, 1, 2));
        assertFalse(eval(RelOp.LT, 2, 1));

        assertTrue(eval(RelOp.LE, 2, 2));
        assertFalse(eval(RelOp.LE, 3, 2));

        assertTrue(eval(RelOp.EQ, 2, 2));
        assertFalse(eval(RelOp.EQ, 2, 3));

        assertTrue(eval(RelOp.NE, 2, 3));
        assertFalse(eval(RelOp.NE, 2, 2));

        assertTrue(eval(RelOp.GT, 3, 2));
        assertFalse(eval(RelOp.GT, 2, 3));

        assertTrue(eval(RelOp.GE, 2, 2));
        assertFalse(eval(RelOp.GE, 2, 3));
    }

    @Test
    void nonIntegerOperandThrows() {
        var expression = new RelationalExp(
                RelOp.LT,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(1))
        );

        assertThrows(
                ExpressionException.class,
                () -> expression.eval(new MyDictionary<>())
        );
    }
}