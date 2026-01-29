package co.istad.utils;

import co.istad.exception.ExitException;

import java.util.Scanner;

import static co.istad.utils.COLOR.*;
import static co.istad.utils.PrintUtils.*;

public class InputUtils {

    private static final Scanner scanner = new Scanner(System.in);


    public static String readText(String message) {
        print(">> " + message + ": ");
        String input = scanner.nextLine().trim();
        checkExit(input);
        return input;
    }

    public static String readRequiredText(String message) {
        while (true) {
            String input = readText(message);
            if (!input.isEmpty()) return input;
            printErr("Input cannot be empty.");
        }
    }

    public static String readRequiredEmail(String message) {
        while (true) {
            String input = readRequiredText(message);
            if (isValidEmail(input)) return input;
            printErr("Must be a valid email address (rotana@istad.com).");
        }
    }

    public static int readInt(String message) {
        while (true) {
            try {
                int value = Integer.parseInt(readText(message));
                if (value < 0) {
                    printErr("Number must be 0 or greater.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                printErr("Invalid integer.");
            }
        }
    }

    public static int readPositiveInt(String message) {
        while (true) {
            try {
                int value = Integer.parseInt(readText(message));
                if (value <= 0) {
                    printErr("Number must be greater than 0.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                printErr("Invalid integer.");
            }
        }
    }

    public static double readDouble(String message) {
        while (true) {
            try {
                double value = Double.parseDouble(readText(message));
                if (value < 0) {
                    printErr("Value must be 0 or positive.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                printErr("Invalid number! Try again:");
            }
        }
    }

    public static boolean readConfirm(String message) {
        while (true) {
            String input = readText(YELLOW+ message + " (y/n)"+RESET).toLowerCase();
            if (input.equals("y") || input.equals("yes")) return true;
            if (input.equals("n") || input.equals("no")) return false;
            printErr("Please enter y or n.");
        }
    }

//    public static String readChoice(String title, String... options) {
//        while (true) {
//            printTitle(title);
//            for (int i = 0; i < options.length; i++) {
//                println("[" + (i + 1) + "] " + options[i]);
//            }
//            String input = readText("Choose option");
//            try {
//                int choice = Integer.parseInt(input);
//                if (choice >= 1 && choice <= options.length) {
//                    return options[choice - 1];
//                }
//            } catch (NumberFormatException ignored) {
//            }
//            printErr("Invalid choice.");
//        }
//    }

    public static void pressEnter() {
        println(CYAN+"\nPress ENTER to continue..."+RESET);
        scanner.nextLine();
    }

    public static <E extends Enum<E>> E readEnum(
            String title,
            Class<E> enumClassName
    ) {
        E[] values = enumClassName.getEnumConstants();

        while (true) {
            printTitle(title);
            for (int i = 0; i < values.length; i++) {
                println("[" + (i + 1) + "] " + values[i].name());
            }
            String enumInput = readText("Choose option");
            try {
                int choice = Integer.parseInt(enumInput);
                if (choice >= 1 && choice <= values.length) {
                    return values[choice - 1];
                }
            } catch (NumberFormatException ignored) {
            }

            printErr("Invalid choice.");
        }
    }

    private static void checkExit(String input) {
        if (input.equalsIgnoreCase("exit")) throw new ExitException();
    }

    public static boolean isValidEmail(String input) {
        if (input == null) return false;
        int atIndex = input.indexOf('@');
        if (atIndex < 4) return false;
        String lower = input.toLowerCase();
        if (!lower.endsWith(".com")) return false;
        return atIndex < input.length() - 4;
    }

    public static Integer readOptionalInt(String message) {
        while (true) {
            String input = readText(message);
            if (input.isEmpty()) return null;
            try {
                int value = Integer.parseInt(input);
                if (value < 0) {
                    printErr("Number must be 0 or greater.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                printErr("Invalid integer.");
            }
        }
    }

    public static String readOptionalText(String message) {
        String input = readText(message);
        return input.isEmpty() ? null : input;
    }

    public static String readOptionalEmail(String message) {
        while (true) {
            String input = readText(message);
            if (input.isEmpty()) return "";
            if (isValidEmail(input)) return input;
            printErr("Must be a valid email address.");
        }
    }
}

