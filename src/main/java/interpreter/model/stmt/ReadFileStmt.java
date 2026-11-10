package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {

    @Override
    public PrgState execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();
        var fileTable = state.getFileTable();

        // Verificam daca variabila exista
        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "readFile: variable " + varName + " was not declared"
            );
        }

        // Verificam daca variabila este de tip int
        if (!symTable.lookup(varName).getType().equals(new IntType())) {
            throw new StatementException(
                    "readFile: variable " + varName + " is not an integer"
            );
        }

        // Evaluam expresia si verificam daca este StringValue
        if (!(exp.eval(symTable) instanceof StringValue fileName)) {
            throw new StatementException(
                    "readFile: " + exp + " is not a string"
            );
        }

        // Verificam daca fisierul este deschis
        if (!fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "readFile: file " + fileName + " is not open"
            );
        }

        try {
            BufferedReader reader = fileTable.lookup(fileName);

            String line = reader.readLine();

            int value;

            if (line == null) {
                value = 0;
            } else {
                value = Integer.parseInt(line.strip());
            }

            symTable.update(varName, new IntValue(value));

        } catch (IOException | NumberFormatException e) {
            throw new StatementException(
                    "readFile: cannot read file " + fileName +
                            ": " + e.getMessage()
            );
        }

        return state;
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}