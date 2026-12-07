package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record VarDeclStmt(String name, IType type) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();

        if (symTable.isDefined(name)) {
            throw new StatementException(
                    "variable " + name + " is already declared"
            );
        }

        symTable.put(name, type.defaultValue());

        return Optional.empty();
    }

    // A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {

        // Check if the variable is already declared
        if (typeEnv.isDefined(name)) {
            throw new TypeCheckException(
                    "variable " + name + " is already declared"
            );
        }

        // Store the variable and its type
        typeEnv.put(name, type);

        return typeEnv;
    }

    @Override
    public String toString() {
        return type + " " + name;
    }
}