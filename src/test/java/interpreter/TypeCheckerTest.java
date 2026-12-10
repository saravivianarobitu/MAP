package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {

    // A6 - Create an empty type environment
    private IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    // ==================== EXPRESSIONS ====================

    // Check the types of constant values
    @Test
    void valueTypecheck() throws MyException {
        var env = emptyEnv();

        assertEquals(new IntType(),
                new ValueExp(new IntValue(10)).typecheck(env));

        assertEquals(new BoolType(),
                new ValueExp(new BoolValue(true)).typecheck(env));

        assertEquals(new StringType(),
                new ValueExp(new StringValue("test")).typecheck(env));
    }

    // Check the type of a declared variable
    @Test
    void variableTypecheck() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        assertEquals(new IntType(),
                new VarExp("v").typecheck(env));
    }

    // Reject an undeclared variable
    @Test
    void undeclaredVariable() {
        assertThrows(TypeCheckException.class,
                () -> new VarExp("v").typecheck(emptyEnv()));
    }

    // Check a valid arithmetic expression
    @Test
    void arithmeticTypecheck() throws MyException {
        IExp exp = new ArithExp(
                ArithOp.ADD,
                new ValueExp(new IntValue(5)),
                new ValueExp(new IntValue(3))
        );

        assertEquals(new IntType(), exp.typecheck(emptyEnv()));
    }

    // Reject invalid arithmetic operands
    @Test
    void invalidArithmeticTypes() {
        IExp first = new ArithExp(
                ArithOp.ADD,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(3))
        );

        IExp second = new ArithExp(
                ArithOp.ADD,
                new ValueExp(new IntValue(5)),
                new ValueExp(new BoolValue(true))
        );

        assertThrows(TypeCheckException.class,
                () -> first.typecheck(emptyEnv()));

        assertThrows(TypeCheckException.class,
                () -> second.typecheck(emptyEnv()));
    }

    // Check a valid logical expression
    @Test
    void logicTypecheck() throws MyException {
        IExp exp = new LogicExp(
                LogicOp.AND,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new BoolValue(false))
        );

        assertEquals(new BoolType(), exp.typecheck(emptyEnv()));
    }

    // Reject invalid logical operands
    @Test
    void invalidLogicTypes() {
        IExp first = new LogicExp(
                LogicOp.AND,
                new ValueExp(new IntValue(5)),
                new ValueExp(new BoolValue(true))
        );

        IExp second = new LogicExp(
                LogicOp.OR,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(5))
        );

        assertThrows(TypeCheckException.class,
                () -> first.typecheck(emptyEnv()));

        assertThrows(TypeCheckException.class,
                () -> second.typecheck(emptyEnv()));
    }

    // Check a valid relational expression
    @Test
    void relationalTypecheck() throws MyException {
        IExp exp = new RelationalExp(
                RelOp.LT,
                new ValueExp(new IntValue(5)),
                new ValueExp(new IntValue(10))
        );

        assertEquals(new BoolType(), exp.typecheck(emptyEnv()));
    }

    // Reject invalid relational operands
    @Test
    void invalidRelationalTypes() {
        IExp first = new RelationalExp(
                RelOp.LT,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(10))
        );

        IExp second = new RelationalExp(
                RelOp.GT,
                new ValueExp(new IntValue(10)),
                new ValueExp(new BoolValue(true))
        );

        assertThrows(TypeCheckException.class,
                () -> first.typecheck(emptyEnv()));

        assertThrows(TypeCheckException.class,
                () -> second.typecheck(emptyEnv()));
    }

    // Check the inner type of a reference
    @Test
    void readHeapTypecheck() throws MyException {
        var env = emptyEnv();

        env.put("v", new RefType(new IntType()));

        IExp exp = new ReadHeapExp(new VarExp("v"));

        assertEquals(new IntType(), exp.typecheck(env));
    }

    // Reject reading from a non-reference
    @Test
    void invalidReadHeapType() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        IExp exp = new ReadHeapExp(new VarExp("v"));

        assertThrows(TypeCheckException.class,
                () -> exp.typecheck(env));
    }

    // ==================== SIMPLE STATEMENTS ====================

    // Check if a declaration adds the variable
    @Test
    void declarationTypecheck() throws MyException {
        var env = emptyEnv();

        new VarDeclStmt("v", new IntType()).typecheck(env);

        assertTrue(env.isDefined("v"));
        assertEquals(new IntType(), env.lookup("v"));
    }

    // Reject a duplicate declaration
    @Test
    void duplicateDeclaration() throws MyException {
        var env = emptyEnv();

        new VarDeclStmt("v", new IntType()).typecheck(env);

        assertThrows(TypeCheckException.class,
                () -> new VarDeclStmt("v", new BoolType())
                        .typecheck(env));
    }

    // Accept an assignment with matching types
    @Test
    void assignmentTypecheck() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        IStmt stmt = new AssignStmt(
                "v", new ValueExp(new IntValue(10))
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject an assignment with the wrong type
    @Test
    void invalidAssignment() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        IStmt stmt = new AssignStmt(
                "v", new ValueExp(new BoolValue(true))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(env));
    }

    // Reject assignment to an undeclared variable
    @Test
    void assignmentToUndeclaredVariable() {
        IStmt stmt = new AssignStmt(
                "v", new ValueExp(new IntValue(10))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Check a valid print statement
    @Test
    void printTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new PrintStmt(
                new ValueExp(new IntValue(10))
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject printing an undeclared variable
    @Test
    void invalidPrint() {
        IStmt stmt = new PrintStmt(new VarExp("v"));

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Check statements in the correct order
    @Test
    void compoundTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt(
                        "v", new ValueExp(new IntValue(10))
                )
        );

        stmt.typecheck(env);

        assertEquals(new IntType(), env.lookup("v"));
    }

    // Nop should not change the environment
    @Test
    void nopTypecheck() throws MyException {
        var env = emptyEnv();

        assertSame(env, new NopStmt().typecheck(env));
    }

    // ==================== CONTROL STATEMENTS ====================

    // Check that an if condition is a boolean
    @Test
    void ifTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new NopStmt(),
                new NopStmt()
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject a non-boolean if condition
    @Test
    void invalidIfCondition() {
        IStmt stmt = new IfStmt(
                new ValueExp(new IntValue(10)),
                new NopStmt(),
                new NopStmt()
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Variables declared inside if stay inside it
    @Test
    void ifScope() {
        IStmt stmt = new CompStmt(
                new IfStmt(
                        new ValueExp(new BoolValue(true)),
                        new VarDeclStmt("x", new IntType()),
                        new VarDeclStmt("x", new IntType())
                ),
                new PrintStmt(new VarExp("x"))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Check errors even in unused branches
    @Test
    void invalidUnusedBranch() {
        IStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new NopStmt(),
                new PrintStmt(
                        new ArithExp(
                                ArithOp.ADD,
                                new ValueExp(new BoolValue(true)),
                                new ValueExp(new IntValue(1))
                        )
                )
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Check a valid while statement
    @Test
    void whileTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new WhileStmt(
                new ValueExp(new BoolValue(false)),
                new NopStmt()
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject a non-boolean while condition
    @Test
    void invalidWhileCondition() {
        IStmt stmt = new WhileStmt(
                new ValueExp(new IntValue(5)),
                new NopStmt()
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Variables declared inside while stay inside it
    @Test
    void whileScope() {
        IStmt stmt = new CompStmt(
                new WhileStmt(
                        new ValueExp(new BoolValue(false)),
                        new VarDeclStmt("x", new IntType())
                ),
                new PrintStmt(new VarExp("x"))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Check a valid fork statement
    @Test
    void forkTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new ForkStmt(
                new VarDeclStmt("x", new IntType())
        );

        assertSame(env, stmt.typecheck(env));
        assertFalse(env.isDefined("x"));
    }

    // Child variables are not visible in the parent
    @Test
    void forkScope() {
        IStmt stmt = new CompStmt(
                new ForkStmt(
                        new VarDeclStmt("x", new IntType())
                ),
                new PrintStmt(new VarExp("x"))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // ==================== HEAP STATEMENTS ====================

    // Check a valid heap allocation
    @Test
    void newTypecheck() throws MyException {
        var env = emptyEnv();

        env.put("v", new RefType(new IntType()));

        IStmt stmt = new NewStmt(
                "v", new ValueExp(new IntValue(20))
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject allocation with the wrong type
    @Test
    void invalidNewType() throws MyException {
        var env = emptyEnv();

        env.put("v", new RefType(new IntType()));

        IStmt stmt = new NewStmt(
                "v", new ValueExp(new BoolValue(true))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(env));
    }

    // Check a valid heap write
    @Test
    void writeHeapTypecheck() throws MyException {
        var env = emptyEnv();

        env.put("v", new RefType(new IntType()));

        IStmt stmt = new WriteHeapStmt(
                "v", new ValueExp(new IntValue(30))
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject writing the wrong type to the heap
    @Test
    void invalidWriteHeapType() throws MyException {
        var env = emptyEnv();

        env.put("v", new RefType(new IntType()));

        IStmt stmt = new WriteHeapStmt(
                "v", new ValueExp(new BoolValue(true))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(env));
    }

    // Reject undeclared variables in heap statements
    @Test
    void undeclaredHeapVariable() {
        IStmt first = new NewStmt(
                "v", new ValueExp(new IntValue(10))
        );

        IStmt second = new WriteHeapStmt(
                "v", new ValueExp(new IntValue(10))
        );

        assertThrows(TypeCheckException.class,
                () -> first.typecheck(emptyEnv()));

        assertThrows(TypeCheckException.class,
                () -> second.typecheck(emptyEnv()));
    }

    // Reject non-reference variables
    @Test
    void nonReferenceHeapVariable() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        IStmt first = new NewStmt(
                "v", new ValueExp(new IntValue(10))
        );

        IStmt second = new WriteHeapStmt(
                "v", new ValueExp(new IntValue(10))
        );

        assertThrows(TypeCheckException.class,
                () -> first.typecheck(env));

        assertThrows(TypeCheckException.class,
                () -> second.typecheck(env));
    }

    // ==================== FILE STATEMENTS ====================

    // Check a valid file name
    @Test
    void openFileTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new OpenRFileStmt(
                new ValueExp(new StringValue("test.in"))
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject a non-string file name
    @Test
    void invalidOpenFileType() {
        IStmt stmt = new OpenRFileStmt(
                new ValueExp(new IntValue(10))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Check reading into an integer variable
    @Test
    void readFileTypecheck() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        IStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")),
                "v"
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject reading into a boolean variable
    @Test
    void invalidReadFileVariableType() throws MyException {
        var env = emptyEnv();

        env.put("v", new BoolType());

        IStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")),
                "v"
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(env));
    }

    // Reject reading into an undeclared variable
    @Test
    void undeclaredReadFileVariable() {
        IStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")),
                "v"
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // Reject an invalid file name type
    @Test
    void invalidReadFileName() throws MyException {
        var env = emptyEnv();

        env.put("v", new IntType());

        IStmt stmt = new ReadFileStmt(
                new ValueExp(new IntValue(10)),
                "v"
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(env));
    }

    // Check a valid close file statement
    @Test
    void closeFileTypecheck() throws MyException {
        var env = emptyEnv();

        IStmt stmt = new CloseRFileStmt(
                new ValueExp(new StringValue("test.in"))
        );

        assertSame(env, stmt.typecheck(env));
    }

    // Reject closing a non-string file name
    @Test
    void invalidCloseFileType() {
        IStmt stmt = new CloseRFileStmt(
                new ValueExp(new IntValue(10))
        );

        assertThrows(TypeCheckException.class,
                () -> stmt.typecheck(emptyEnv()));
    }

    // ==================== EXAMPLES ====================

    // All previous examples must be accepted
    @Test
    void allExamplesAreWellTyped() {
        List<IStmt> programs = List.of(
                Examples.EX1,
                Examples.EX2,
                Examples.EX3,
                Examples.EX4,
                Examples.EX5,
                Examples.EX6,
                Examples.EX7,
                Examples.EX8,
                Examples.EX9,
                Examples.EX10,
                Examples.EX11
        );

        for (IStmt program : programs) {
            assertDoesNotThrow(
                    () -> program.typecheck(emptyEnv())
            );
        }
    }

    // All invalid examples must be rejected
    @Test
    void invalidExamplesAreRejected() {
        List<IStmt> programs = List.of(
                Examples.EX12,
                Examples.EX13,
                Examples.EX14
        );

        for (IStmt program : programs) {
            assertThrows(TypeCheckException.class,
                    () -> program.typecheck(emptyEnv()));
        }
    }
}