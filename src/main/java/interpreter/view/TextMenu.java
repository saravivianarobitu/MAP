
package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;

import java.util.Scanner;

public class TextMenu {

    public void run() {

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nToy Language Interpreter");
            System.out.println("1. Run example 1");
            System.out.println("2. Run example 2");
            System.out.println("3. Run example 3");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            String option = scanner.nextLine();

            if (option.equals("0")) {
                break;
            }

            IStmt program;

            switch (option) {
                case "1":
                    program = Examples.EX1;
                    break;
                case "2":
                    program = Examples.EX2;
                    break;
                case "3":
                    program = Examples.EX3;
                    break;
                default:
                    System.out.println("Invalid option");
                    continue;
            }

            PrgState state = new PrgState(
                    new MyStack<>(),
                    new MyDictionary<>(),
                    new MyList<>(),
                    program
            );

            Controller controller = new Controller(
                    new Repository(state), true
            );

            try {
                controller.allStep();
            } catch (MyException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
