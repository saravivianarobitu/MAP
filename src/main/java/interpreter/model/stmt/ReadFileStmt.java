package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();
        var fileTable = state.getFileTable();

        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "readFile: variable " + varName + " is not declared"
            );
        }

        if (!symTable.lookup(varName).getType().equals(new IntType())) {
            throw new StatementException(
                    "readFile: variable " + varName + " is not an integer"
            );
        }

        if (!(exp.eval(symTable, state.getHeap()) instanceof StringValue fileName)) {
            throw new StatementException(
                    "readFile: " + exp + " is not a string"
            );
        }

        if (!fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "readFile: file " + fileName + " is not open"
            );
        }

        try {
            BufferedReader reader = fileTable.lookup(fileName);

            String line = reader.readLine();

            int value = line == null ? 0 : Integer.parseInt(line.strip());

            symTable.update(varName, new IntValue(value));

        } catch (IOException | NumberFormatException e) {
            throw new StatementException(
                    "readFile: " + e.getMessage()
            );
        }

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the variable exists
        if (!typeEnv.isDefined(varName)) {
            throw new TypeCheckException(
                    "readFile: variable " + varName + " is not declared"
            );
        }

        // Get the variable and expression types
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);

        // Check if the variable is an integer
        if (!typeVar.equals(new IntType())) {
            throw new TypeCheckException(
                    "readFile: variable " + varName + " is not an integer"
            );
        }

        // Check if the file name is a string
        if (!typeExp.equals(new StringType())) {
            throw new TypeCheckException(
                    "readFile: expression is not a string"
            );
        }

        // Return the unchanged environment
        return typeEnv;
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}