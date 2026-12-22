import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class GeneratorConsole {
    private static final int CAPACITY = 1000;
    private Scanner in = new Scanner(System.in);
    private Generator generator = new Generator(CAPACITY);
    private GeneratorStorage storage = new GeneratorStorage();

    public static void main(String[] args) {
        new GeneratorConsole().run();
    }

    public void run() {
        try {
            storage.load(generator);
        } catch (Exception e) {
            System.out.println("Could not load files: " + e.getMessage());
            return;
        }
        int choice;
        do {
            System.out.println("\n===== Abu Haider Generator =====");
            System.out.println("1) Add subscriber      2) Change amperes");
            System.out.println("3) Monthly bills       4) Record payment");
            System.out.println("5) Unpaid list         6) Find by number");
            System.out.println("7) Find by name        8) Capacity and income");
            System.out.println("0) Save and exit");
            choice = readInt("Choice: ", 0, 8);
            try {
                handle(choice);
            } catch (CapacityExceededException | SubscriberNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);

        try {
            storage.save(generator);
            System.out.println("Saved. Goodbye!");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private void handle(int choice) throws CapacityExceededException {
        switch (choice) {
            case 1 -> addSubscriber();
            case 2 -> {
                int number = readNumber();
                generator.changeAmperes(number, readInt("New amperes: ", 1, CAPACITY));
                System.out.println("Updated.");
            }
            case 3 -> bills(false);
            case 4 -> pay();
            case 5 -> bills(true);
            case 6 -> print(generator.findLine(readNumber()));
            case 7 -> {
                ArrayList<Line> found = generator.findByName(readText("Name: "));
                if (found.isEmpty()) System.out.println("No match.");
                for (Line line : found) print(line);
            }
            case 8 -> {
                String month = readMonth();
                System.out.println("In use: " + generator.usedAmperes() + " A");
                System.out.println("Free:   " + generator.freeCapacity() + " A");
                System.out.printf("Expected income: %,d IQD%n", generator.expectedIncome(month));
            }
        }
    }

    private void addSubscriber() throws CapacityExceededException {
        int number = readNumber();
        if (generator.getSubscribers().containsKey(number)) {
            System.out.println("This number is already used.");
            return;
        }
        String name = readText("Name: ");
        String phone = readText("Phone: ");
        int type = readInt("Type (1 Normal, 2 Golden, 3 Commercial): ", 1, 3);
        String[] types = {"NORMAL", "GOLDEN", "COMMERCIAL"};
        int amps = readInt("Amperes: ", 1, CAPACITY);
        String month = readMonth();
        Subscriber s = new Subscriber(number, name, phone);
        generator.addLine(GeneratorStorage.createLine(types[type - 1], s, amps, month));
        System.out.println("Added.");
    }

    private void bills(boolean unpaidOnly) {
        String month = readMonth();
        int count = 0;
        for (Line line : generator.billedLines(month)) {
            long left = generator.remaining(line, month);
            if (unpaidOnly && left == 0) continue;
            print(line);
            System.out.printf("     remaining for %s: %,d IQD%n", month, left);
            count++;
        }
        System.out.println(count + " line(s).");
    }

    private void pay() {
        Line line = generator.findLine(readNumber());
        String month = readMonth();
        if (line.getStartMonth().compareTo(month) > 0) {
            System.out.println("The line had not started in that month.");
            return;
        }
        long left = generator.remaining(line, month);
        if (left == 0) {
            System.out.println("Already paid.");
            return;
        }
        System.out.printf("Remaining: %,d IQD%n", left);
        int amount = readInt("Amount: ", 1, (int) Math.min(left, Integer.MAX_VALUE));
        generator.getPayments().add(new Payment(line.getSubscriber().getNumber(), month, amount));
        System.out.println("Payment recorded.");
    }

    private void print(Line line) {
        Subscriber s = line.getSubscriber();
        System.out.printf("#%d %s (%s) | %s | %d A | bill %,d IQD%n",
                s.getNumber(), s.getName(), s.getPhone(), line.type(), line.getAmperes(),
                line.monthlyCost());
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private String readText(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty() && !text.contains(",")) return text;
            System.out.println("Must not be empty or contain a comma.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
            }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private int readNumber() {
        return readInt("Subscriber number: ", 1, 999999);
    }

    private String readMonth() {
        while (true) {
            String month = readLine("Month (YYYY-MM): ");
            if (month.matches("\\d{4}-(0[1-9]|1[0-2])")) return month;
            System.out.println("Example: 2026-12");
        }
    }
}
