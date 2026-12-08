package interpreter;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

import java.util.List;

public class Main {

    public static void main(String[] args) {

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
                Examples.EX11,

                // A6 - Programs with type errors
                Examples.EX12,
                Examples.EX13,
                Examples.EX14
        );

        TextMenu menu = new TextMenu();

        menu.addCommand(new ExitCommand("0", "exit"));

        for (int i = 0; i < programs.size(); i++) {

            IStmt program = programs.get(i);

            // A6
            try {
                // Check the program before execution
                program.typecheck(new MyDictionary<>());

            } catch (MyException e) {

                // Display the type checking error
                System.out.println(
                        "Example " + (i + 1) +
                                " rejected by the type checker: " +
                                e.getMessage()
                );

                // Skip the invalid program
                continue;
            }

            PrgState state = PrgState.of(program);

            Repository repo = new Repository(
                    state,
                    "log" + (i + 1) + ".txt"
            );

            Controller controller = new Controller(repo, true);

            menu.addCommand(
                    new RunExampleCommand(
                            String.valueOf(i + 1),
                            program.toString(),
                            controller
                    )
            );
        }

        menu.show();
    }
}