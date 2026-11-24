package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;

import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        // All example programs from A2, A3 and A4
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
                Examples.EX10
        );

        TextMenu menu = new TextMenu();

        menu.addCommand(
                new ExitCommand("0", "exit")
        );

        // Creates a controller and log file for each program
        for (int i = 0; i < programs.size(); i++) {

            IStmt program = programs.get(i);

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