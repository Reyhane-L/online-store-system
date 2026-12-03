package com.onlinestore.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Terminal input and output: prompts, numbers, confirmations and numbered choices. */
public class ConsoleIO {

    private static final String CANCEL_CHOICE = "0";

    private final BufferedReader reader;
    private final PrintStream out;

    /**
     * Creates the console.
     *
     * @param reader source of user input
     * @param out    destination of all output
     */
    public ConsoleIO(BufferedReader reader, PrintStream out) {
        this.reader = reader;
        this.out = out;
    }

    /**
     * Creates a console on raw streams.
     *
     * @param in  input stream
     * @param out output stream
     * @return the console
     */
    public static ConsoleIO of(InputStream in, PrintStream out) {
        return new ConsoleIO(new BufferedReader(new InputStreamReader(in,
                StandardCharsets.UTF_8)), out);
    }

    public void println(String text) {
        out.println(text);
    }

    public void print(String text) {
        out.print(text);
        out.flush();
    }

    /**
     * Asks for a text; the answer is trimmed.
     *
     * @param label what is asked
     * @return the typed text (possibly empty)
     */
    public String prompt(String label) {
        print(label + ": ");
        return readLine().trim();
    }

    /**
     * Asks for a secret exactly as typed (no trimming). Input is not hidden on a plain
     * terminal.
     *
     * @param label what is asked
     * @return the typed text
     */
    public String promptPassword(String label) {
        print(label + ": ");
        return readLine();
    }

    /**
     * Asks for an optional text.
     *
     * @param label what is asked
     * @return the text, or null if the answer was blank
     */
    public String promptOptional(String label) {
        String answer = prompt(label + " (optional, Enter to skip)");
        return answer.isEmpty() ? null : answer;
    }

    /**
     * Asks for a whole number until a valid one is typed.
     *
     * @param label what is asked
     * @return the number
     */
    public int promptInt(String label) {
        while (true) {
            String answer = prompt(label);
            try {
                return Integer.parseInt(answer);
            } catch (NumberFormatException e) {
                println("Please enter a whole number.");
            }
        }
    }

    /**
     * Asks for an optional whole number.
     *
     * @param label what is asked
     * @return the number, or null if skipped
     */
    public Integer promptOptionalInt(String label) {
        while (true) {
            String answer = prompt(label + " (optional, Enter to skip)");
            if (answer.isEmpty()) {
                return null;
            }
            try {
                return Integer.valueOf(answer);
            } catch (NumberFormatException e) {
                println("Please enter a whole number or leave it empty.");
            }
        }
    }

    /**
     * Asks for a decimal number until a valid one is typed.
     *
     * @param label what is asked
     * @return the number
     */
    public BigDecimal promptDecimal(String label) {
        while (true) {
            String answer = prompt(label);
            try {
                return new BigDecimal(answer);
            } catch (NumberFormatException e) {
                println("Please enter a number such as 19.99.");
            }
        }
    }

    /**
     * Asks for an optional decimal number.
     *
     * @param label what is asked
     * @return the number, or null if skipped
     */
    public BigDecimal promptOptionalDecimal(String label) {
        while (true) {
            String answer = prompt(label + " (optional, Enter to skip)");
            if (answer.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(answer);
            } catch (NumberFormatException e) {
                println("Please enter a number such as 19.99 or leave it empty.");
            }
        }
    }

    /**
     * Asks a yes/no question.
     *
     * @param question the question
     * @return true for yes
     */
    public boolean confirm(String question) {
        while (true) {
            String answer = prompt(question + " (y/n)").toLowerCase();
            if ("y".equals(answer) || "yes".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "no".equals(answer)) {
                return false;
            }
            println("Please answer y or n.");
        }
    }

    /**
     * Lets the user pick one item from a numbered list.
     *
     * @param title    heading of the list
     * @param items    items to choose from
     * @param describe text shown for an item
     * @param <T>      item type
     * @return the chosen item, or empty if the list is empty or the user cancelled
     */
    public <T> Optional<T> chooseFrom(String title, List<T> items, Function<T, String> describe) {
        if (items.isEmpty()) {
            println("Nothing to choose from.");
            return Optional.empty();
        }
        println(title);
        for (int i = 0; i < items.size(); i++) {
            println("  " + (i + 1) + ". " + describe.apply(items.get(i)));
        }
        println("  " + CANCEL_CHOICE + ". Cancel");
        while (true) {
            String answer = prompt("Your choice");
            if (CANCEL_CHOICE.equals(answer)) {
                return Optional.empty();
            }
            Optional<T> chosen = parseIndex(answer, items.size()).map(items::get);
            if (chosen.isPresent()) {
                return chosen;
            }
            println("Please choose a number from the list.");
        }
    }

    private static Optional<Integer> parseIndex(String answer, int size) {
        try {
            int number = Integer.parseInt(answer);
            return number >= 1 && number <= size ? Optional.of(number - 1) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String readLine() {
        try {
            String line = reader.readLine();
            if (line == null) {
                throw new InputEndedException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
