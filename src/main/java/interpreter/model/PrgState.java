package interpreter.model;

import interpreter.model.adt.IStack;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IList;
import interpreter.model.adt.MyStack;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;

public class PrgState {

    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;

    // A3
    private IDictionary<StringValue, BufferedReader> fileTable;

    private final IStmt originalProgram;

    // CONSTRUCTOR for A3
    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IDictionary<StringValue, BufferedReader> fileTable,
            IStmt program
    ) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.originalProgram = program;

        exeStack.push(program);
    }

    // old constructor A2 for tests
    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IStmt program
    ) {
        this(exeStack, symTable, out, new MyDictionary<>(), program);
    }

    // A3
    public static PrgState of(IStmt program) {
        return new PrgState(
                new MyStack<>(),        //instructions stack
                new MyDictionary<>(),   //SymTable, variables dictionary
                new MyList<>(),         //Out, result list
                new MyDictionary<>(),   //FileTable, opened files dictionary
                program                 //the program we want to execute
        );
    }

    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    public IDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    // A3
    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return fileTable;
    }

    public IStmt getOriginalProgram() {
        return originalProgram;
    }

    @Override
    public String toString() {
        return "ExeStack: " + exeStack +
                "\nSymTable: " + symTable +
                "\nOut: " + out +
                "\nFileTable: " + fileTable.toMap().keySet();
    }

    public String toLogString() {

        var sb = new StringBuilder();

        sb.append("ExeStack:\n");

        exeStack.toList().forEach(
                s -> sb.append(s).append('\n')
        );

        sb.append("SymTable:\n");

        symTable.toMap().forEach(
                (k, v) -> sb.append(k)
                        .append(" --> ")
                        .append(v)
                        .append('\n')
        );

        sb.append("Out:\n");

        out.toList().forEach(
                v -> sb.append(v).append('\n')
        );

        sb.append("FileTable:\n");

        fileTable.toMap().keySet().forEach(
                f -> sb.append(f.val()).append('\n')
        );

        return sb.toString();
    }
}