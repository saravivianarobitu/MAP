package interpreter.model;

import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.TreeMap;

public class PrgState {

    // Structures used by the interpreter
    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private IHeap heap;

    private final IStmt originalProgram;

    // Creates a program state with all five structures
    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IDictionary<StringValue, BufferedReader> fileTable,
            IHeap heap,
            IStmt program
    ) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = program;

        exeStack.push(program);
    }

    // Old A3 constructor
    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IDictionary<StringValue, BufferedReader> fileTable,
            IStmt program
    ) {
        this(exeStack, symTable, out, fileTable, new MyHeap(), program);
    }

    // Old A2 constructor
    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IStmt program
    ) {
        this(exeStack, symTable, out, new MyDictionary<>(), new MyHeap(), program);
    }

    // Creates a new program state with empty structures
    public static PrgState of(IStmt program) {
        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                new MyHeap(),
                program
        );
    }

    // Getters for the program structures
    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    public IDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return fileTable;
    }

    public IHeap getHeap() {
        return heap;
    }

    public IStmt getOriginalProgram() {
        return originalProgram;
    }

    // Displays the current program state
    @Override
    public String toString() {
        return "ExeStack: " + exeStack +
                "\nSymTable: " + symTable +
                "\nOut: " + out +
                "\nFileTable: " + fileTable.toMap().keySet() +
                "\nHeap: " + new TreeMap<>(heap.getContent());
    }

    // Converts the program state into a string for logging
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

        // Adds the heap to the log in sorted order
        sb.append("Heap:\n");

        new TreeMap<>(heap.getContent()).forEach(
                (address, value) -> sb.append(address)
                        .append(" --> ")
                        .append(value)
                        .append('\n')
        );

        return sb.toString();
    }
}