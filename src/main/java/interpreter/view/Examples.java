package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import java.util.List;

public class Examples {

    // EX1: Declare an integer variable, assign 2 to it, and print its value.
    // Expected output: 2
    public static final IStmt EX1 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v", new ValueExp(new IntValue(2))),
                    new PrintStmt(new VarExp("v"))
            )
    );

    // EX2: Declare two integers, evaluate arithmetic expressions, and print b.
    // a = 2 + 3 * 5 = 17
    // b = a + 1 = 18
    // Expected output: 18
    public static final IStmt EX2 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a",
                                    new ArithExp(ArithOp.ADD,
                                            new ValueExp(new IntValue(2)),
                                            new ArithExp(ArithOp.MUL,
                                                    new ValueExp(new IntValue(3)),
                                                    new ValueExp(new IntValue(5))
                                            )
                                    )
                            ),
                            new CompStmt(
                                    new AssignStmt("b",
                                            new ArithExp(ArithOp.ADD,
                                                    new VarExp("a"),
                                                    new ValueExp(new IntValue(1))
                                            )
                                    ),
                                    new PrintStmt(new VarExp("b"))
                            )
                    )
            )
    );

    // EX3: Declare a boolean and an integer.
    // If a is true, assign 2 to v; otherwise, assign 3.
    // Expected output: 2
    public static final IStmt EX3 = new CompStmt(
            new VarDeclStmt("a", new BoolType()),
            new CompStmt(
                    new VarDeclStmt("v", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new BoolValue(true))),
                            new CompStmt(
                                    new IfStmt(
                                            new VarExp("a"),
                                            new AssignStmt("v", new ValueExp(new IntValue(2))),
                                            new AssignStmt("v", new ValueExp(new IntValue(3)))
                                    ),
                                    new PrintStmt(new VarExp("v"))
                            )
                    )
            )
    );


    // EX4: Demonstrates file operations introduced in Assignment 3.
    // The method receives the name of the file we want to read.
    // CompStmt is used to execute multiple statements in order.
    public static IStmt fileExample(String fileName) {

        return new CompStmt(

                // Declare a string variable to store the file name.
                // Its default value is an empty string.
                new VarDeclStmt("varf", new StringType()),

                new CompStmt(

                        // Assign the file name received as a parameter to varf.
                        new AssignStmt(
                                "varf",
                                new ValueExp(new StringValue(fileName))
                        ),

                        new CompStmt(

                                // Open the file for reading.
                                // A BufferedReader is created and stored in FileTable.
                                new OpenRFileStmt(new VarExp("varf")),

                                new CompStmt(

                                        // Declare an integer variable to store the values read.
                                        // Its initial value is 0.
                                        new VarDeclStmt(
                                                "varc",
                                                new IntType()
                                        ),

                                        new CompStmt(

                                                // Read the first line from the file.
                                                // Convert it to an integer and store it in varc.
                                                new ReadFileStmt(
                                                        new VarExp("varf"),
                                                        "varc"
                                                ),

                                                new CompStmt(

                                                        // Print the first value stored in varc.
                                                        // The value is added to the Out list.
                                                        new PrintStmt(
                                                                new VarExp("varc")
                                                        ),

                                                        new CompStmt(

                                                                // Read the next line from the same file.
                                                                // The new value replaces the old value of varc.
                                                                new ReadFileStmt(
                                                                        new VarExp("varf"),
                                                                        "varc"
                                                                ),

                                                                new CompStmt(

                                                                        // Print the second value.
                                                                        new PrintStmt(
                                                                                new VarExp("varc")
                                                                        ),

                                                                        // Close the file and remove it from FileTable.
                                                                        new CloseRFileStmt(
                                                                                new VarExp("varf")
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    // Create EX4 using the test.in file.
    // The file contains 15 and 50 on separate lines.
    // Expected output: 15, 50
    public static final IStmt EX4 = fileExample("test.in");


    // EX5: Demonstrates relational expressions introduced in Assignment 3.
    // Declare two integers, compare them, and print the smaller value.
    // Expected output: 5
    public static final IStmt EX5 = new CompStmt(

            // Declare integer variable a.
            new VarDeclStmt("a", new IntType()),

            new CompStmt(

                    // Declare integer variable b.
                    new VarDeclStmt("b", new IntType()),

                    new CompStmt(

                            // Assign 5 to a.
                            new AssignStmt("a", new ValueExp(new IntValue(5))),

                            new CompStmt(

                                    // Assign 7 to b.
                                    new AssignStmt("b", new ValueExp(new IntValue(7))),

                                    // Execute one of the two branches based on the condition.
                                    new IfStmt(

                                            // Compare a and b using the less-than operator (<).
                                            // RelationalExp returns a BoolValue.
                                            new RelationalExp(
                                                    RelOp.LT,
                                                    new VarExp("a"),
                                                    new VarExp("b")
                                            ),

                                            // THEN: If a < b is true, print a.
                                            new PrintStmt(new VarExp("a")),

                                            // ELSE: If a < b is false, print b.
                                            new PrintStmt(new VarExp("b"))
                                    )
                            )
                    )
            )
    );


    // Combines multiple statements into one program
    private static IStmt sequence(IStmt... statements) {
        if (statements.length == 0) {
            return new NopStmt();
        }

        IStmt result = statements[statements.length - 1];

        for (int i = statements.length - 2; i >= 0; i--) {
            result = new CompStmt(statements[i], result);
        }

        return result;
    }

    // EX6: Allocate two references and print their addresses
    // Expected output: (1, int), (2, Ref(int))
    public static final IStmt EX6 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),
            new NewStmt("v", new ValueExp(new IntValue(20))),

            new VarDeclStmt("a",
                    new RefType(new RefType(new IntType()))),

            new NewStmt("a", new VarExp("v")),

            new PrintStmt(new VarExp("v")),
            new PrintStmt(new VarExp("a"))
    );

    // EX7: Read values from the heap
    // Expected output: 20, 25
    public static final IStmt EX7 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),
            new NewStmt("v", new ValueExp(new IntValue(20))),

            new VarDeclStmt("a",
                    new RefType(new RefType(new IntType()))),

            new NewStmt("a", new VarExp("v")),

            new PrintStmt(new ReadHeapExp(new VarExp("v"))),

            new PrintStmt(
                    new ArithExp(
                            ArithOp.ADD,
                            new ReadHeapExp(
                                    new ReadHeapExp(new VarExp("a"))
                            ),
                            new ValueExp(new IntValue(5))
                    )
            )
    );

    // EX8: Modify a value stored in the heap
    // Expected output: 20, 35
    public static final IStmt EX8 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),

            new NewStmt("v", new ValueExp(new IntValue(20))),

            new PrintStmt(new ReadHeapExp(new VarExp("v"))),

            new WriteHeapStmt("v", new ValueExp(new IntValue(30))),

            new PrintStmt(
                    new ArithExp(
                            ArithOp.ADD,
                            new ReadHeapExp(new VarExp("v")),
                            new ValueExp(new IntValue(5))
                    )
            )
    );

    // EX9: Tests the safe garbage collector
    // Expected output: 20
    public static final IStmt EX9 = sequence(
            new VarDeclStmt("v", new RefType(new IntType())),

            new NewStmt("v", new ValueExp(new IntValue(20))),

            new VarDeclStmt("a",
                    new RefType(new RefType(new IntType()))),

            new NewStmt("a", new VarExp("v")),

            new NewStmt("v", new ValueExp(new IntValue(30))),

            new PrintStmt(
                    new ReadHeapExp(
                            new ReadHeapExp(new VarExp("a"))
                    )
            )
    );

    // EX10: Countdown using a while loop
    // Expected output: 4, 3, 2, 1, 0
    public static final IStmt EX10 = sequence(
            new VarDeclStmt("v", new IntType()),

            new AssignStmt("v", new ValueExp(new IntValue(4))),

            new WhileStmt(
                    new RelationalExp(
                            RelOp.GT,
                            new VarExp("v"),
                            new ValueExp(new IntValue(0))
                    ),

                    new CompStmt(
                            new PrintStmt(new VarExp("v")),

                            new AssignStmt(
                                    "v",
                                    new ArithExp(
                                            ArithOp.SUB,
                                            new VarExp("v"),
                                            new ValueExp(new IntValue(1))
                                    )
                            )
                    )
            ),

            new PrintStmt(new VarExp("v"))
    );

    // A5 - Concurrent execution using fork
    public static final IStmt EX11 =
            new CompStmt(
                    new VarDeclStmt("v", new IntType()),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new IntType())),
                            new CompStmt(
                                    new AssignStmt("v", new ValueExp(new IntValue(10))),
                                    new CompStmt(
                                            new NewStmt("a", new ValueExp(new IntValue(22))),
                                            new CompStmt(
                                                    new ForkStmt(
                                                            new CompStmt(
                                                                    new WriteHeapStmt("a",
                                                                            new ValueExp(new IntValue(30))),
                                                                    new CompStmt(
                                                                            new AssignStmt("v",
                                                                                    new ValueExp(new IntValue(32))),
                                                                            new CompStmt(
                                                                                    new PrintStmt(new VarExp("v")),
                                                                                    new PrintStmt(
                                                                                            new ReadHeapExp(new VarExp("a"))
                                                                                    )
                                                                            )
                                                                    )
                                                            )
                                                    ),
                                                    new CompStmt(
                                                            new PrintStmt(new VarExp("v")),
                                                            new PrintStmt(
                                                                    new ReadHeapExp(new VarExp("a"))
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            );

    // A6 - Invalid assignment
    // Assign a boolean to an integer variable
    //int v;
    //v = true;
    public static final IStmt EX12 = sequence(
            new VarDeclStmt("v", new IntType()),
            new AssignStmt("v", new ValueExp(new BoolValue(true)))
    );

    // A6 - Invalid heap allocation
    // Store a boolean in an integer reference
    //Ref int a;
    //new(a, true);
    public static final IStmt EX13 = sequence(
            new VarDeclStmt("a", new RefType(new IntType())),
            new NewStmt("a", new ValueExp(new BoolValue(true)))
    );

    // A6 - Invalid while condition
    // Use an integer instead of a boolean
    //int v;
    //while (v) print(v);
    public static final IStmt EX14 = sequence(
            new VarDeclStmt("v", new IntType()),
            new WhileStmt(
                    new VarExp("v"),
                    new PrintStmt(new VarExp("v"))
            )
    );

    // A7 - Return all example programs for the GUI
    public static List<IStmt> all() {
        return List.of(
                EX1,
                EX2,
                EX3,
                EX4,
                EX5,
                EX6,
                EX7,
                EX8,
                EX9,
                EX10,
                EX11,
                EX12,
                EX13,
                EX14
        );
    }
}