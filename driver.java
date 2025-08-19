import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.PrintWriter;
import java.io.IOException;

public class driver {
    public static void main(String[] args) {
        Scanner userInput = new Scanner(System.in);

        try (PrintWriter outputFile = new PrintWriter("output.txt", "UTF-8")) {

            DataSource bookDataSource = new CSVDataSource("data.csv");
            DatasetReader bookReader = new DatasetReader(bookDataSource);
            List<Book> allBooksFromFile = bookReader.getAllBooks();

            printMenuForUser();

            System.out.println("Enter size as 0 to exit, or as 6 to do all tasks. Any other number means the number of individual tasks you want to do.");
            System.out.print("How many tasks do you want to perform (enter a number): ");

            int numberOfTasks = 0;
            try {
                numberOfTasks = Integer.parseInt(userInput.nextLine());
            } catch (Exception e) {
                System.out.println("That was not a valid number, so only 1 task will be done.");
                numberOfTasks = 1;
            }

            List<Integer> whichTasksToDo = new ArrayList<>();

            if (numberOfTasks == 0) {
                System.out.println("Exit chosen. No tasks will be performed.");
            } else if (numberOfTasks == 6) {
                for (int i = 1; i <= 5; i++) {
                    whichTasksToDo.add(i);
                }
                System.out.println("You chose all tasks; all tasks will be performed.");
            } else {
                for (int i = 1; i <= numberOfTasks; i++) {
                    System.out.print("Enter the task number for task " + i + ": ");
                    try {
                        int selectedTask = Integer.parseInt(userInput.nextLine());
                        whichTasksToDo.add(selectedTask);
                    } catch (Exception e) {
                        System.out.println("Sorry, not a valid number—skipping this task.");
                    }
                }
            }

            outputFile.println("===== HERE ARE YOUR TASK RESULTS =====");
            outputFile.println();

            for (int taskNum : whichTasksToDo) {
                switch (taskNum) {
                    case 1: showHowManyBooksByAuthor(allBooksFromFile, userInput, outputFile, taskNum); break;
                    case 2: printAllAuthors(allBooksFromFile, outputFile, taskNum); break;
                    case 3: printBooksFromAuthor(allBooksFromFile, userInput, outputFile, taskNum); break;
                    case 4: showBooksByGivenRating(allBooksFromFile, userInput, outputFile, taskNum); break;
                    case 5: showAllBookPricesByAuthor(allBooksFromFile, userInput, outputFile, taskNum); break;
                    default:
                        outputFile.println("--- Sorry, task number " + taskNum + " is not an option ---");
                        outputFile.println();
                        break;
                }
                outputFile.flush();
            }

            outputFile.println("===== All your requested tasks are finished! =====");
            outputFile.println("Check this file (output.txt) to see your results. Thank you for using my program!");
            outputFile.flush();

            System.out.println("All tasks are done! Check output.txt to see what happened.");

        } catch (IOException e) {
            System.out.println("Some problem happened with the output file: " + e.getMessage());
        } finally {
            userInput.close();
        }
    }

    private static void printMenuForUser() {
        System.out.println("Here are all the tasks you can choose from:");
        System.out.println("1 - Find out how many books an author has");
        System.out.println("2 - Print a list of all authors");
        System.out.println("3 - List all titles by one author");
        System.out.println("4 - Print books with a certain rating");
        System.out.println("5 - Print the prices of all books by an author");
    }

    private static void showHowManyBooksByAuthor(List<Book> books, Scanner userInput, PrintWriter outputFile, int taskNum) {
        outputFile.println("*** Task " + taskNum + ": Find out how many books an author has ***");
        System.out.print("Task " + taskNum + " - Please type the author's name: ");
        String nameToLookFor = userInput.nextLine();
        int counter = 0;
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(nameToLookFor)) counter++;
        }
        outputFile.println("The author \"" + nameToLookFor + "\" has " + counter + " book(s) in the list.");
        outputFile.println();
    }

    private static void printAllAuthors(List<Book> books, PrintWriter outputFile, int taskNum) {
        outputFile.println("*** Task " + taskNum + ": Print a list of all authors ***");
        List<String> discoveredAuthors = new ArrayList<>();
        for (Book book : books) {
            String foundAuthor = book.getAuthor();
            boolean alreadyIn = false;
            for (String authorName : discoveredAuthors) {
                if (authorName.equalsIgnoreCase(foundAuthor)) {
                    alreadyIn = true;
                    break;
                }
            }
            if (!alreadyIn) {
                discoveredAuthors.add(foundAuthor);
            }
        }
        for (String name : discoveredAuthors) {
            outputFile.println(name);
        }
        outputFile.println();
    }

    private static void printBooksFromAuthor(List<Book> books, Scanner userInput, PrintWriter outputFile, int taskNum) {
        outputFile.println("*** Task " + taskNum + ": List all titles by one author ***");
        System.out.print("Task " + taskNum + " - Please type the author's name: ");
        String whichAuthor = userInput.nextLine();
        boolean foundAtLeastOne = false;
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(whichAuthor)) {
                outputFile.println(book.getTitle());
                foundAtLeastOne = true;
            }
        }
        if (!foundAtLeastOne) {
            outputFile.println("Could not find any books from \"" + whichAuthor + "\".");
        }
        outputFile.println();
    }

    private static void showBooksByGivenRating(List<Book> books, Scanner userInput, PrintWriter outputFile, int taskNum) {
        outputFile.println("*** Task " + taskNum + ": Print books with a certain rating ***");
        System.out.print("Task " + taskNum + " - What rating should the books have? (Type a number, like 4.7): ");
        double wantedRating = 0.0;
        try {
            wantedRating = Double.parseDouble(userInput.nextLine());
        } catch (Exception e) {
            outputFile.println("You didn't enter a number, so I'll look for rating 0.0.");
        }
        boolean foundAtLeastOne = false;
        for (Book book : books) {
            if (book.getUserRating() == wantedRating) {
                book.printDetails(outputFile);
                foundAtLeastOne = true;
            }
        }
        if (!foundAtLeastOne) {
            outputFile.println("Sorry, I could not find any books that have the rating " + wantedRating + ".");
        }
        outputFile.println();
    }

    private static void showAllBookPricesByAuthor(List<Book> books, Scanner userInput, PrintWriter outputFile, int taskNum) {
        outputFile.println("*** Task " + taskNum + ": Print prices of all books by an author ***");
        System.out.print("Task " + taskNum + " - Please type the author's name: ");
        String authorForPrice = userInput.nextLine();
        boolean foundAtLeastOne = false;
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(authorForPrice)) {
                outputFile.println(book.getTitle() + " — $" + book.getPrice());
                foundAtLeastOne = true;
            }
        }
        if (!foundAtLeastOne) {
            outputFile.println("No books found by \"" + authorForPrice + "\".");
        }
        outputFile.println();
    }
}
