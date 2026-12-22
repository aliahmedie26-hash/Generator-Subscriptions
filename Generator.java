import java.util.ArrayList;
import java.util.HashMap;

public class Generator {
    private final int capacity;
    private ArrayList<Line> lines = new ArrayList<>();
    private HashMap<Integer, Subscriber> subscribers = new HashMap<>();
    private ArrayList<Payment> payments = new ArrayList<>();

    public Generator(int capacity) { this.capacity = capacity; }

    public ArrayList<Line> getLines() { return lines; }
    public HashMap<Integer, Subscriber> getSubscribers() { return subscribers; }
    public ArrayList<Payment> getPayments() { return payments; }

    public int usedAmperes() {
        int total = 0;
        for (Line line : lines) total += line.getAmperes();
        return total;
    }

    public int freeCapacity() { return capacity - usedAmperes(); }

    private void checkCapacity(int extra) throws CapacityExceededException {
        if (extra > freeCapacity()) throw new CapacityExceededException(extra, freeCapacity());
    }

    public void addLine(Line line) throws CapacityExceededException {
        checkCapacity(line.getAmperes());
        subscribers.put(line.getSubscriber().getNumber(), line.getSubscriber());
        lines.add(line);
    }

    public void changeAmperes(int number, int amperes) throws CapacityExceededException {
        Line line = findLine(number);
        checkCapacity(amperes - line.getAmperes());
        line.setAmperes(amperes);
    }

    public Line findLine(int number) {
        for (Line line : lines) {
            if (line.getSubscriber().getNumber() == number) return line;
        }
        throw new SubscriberNotFoundException(number);
    }

    public ArrayList<Line> findByName(String text) {
        ArrayList<Line> found = new ArrayList<>();
        for (Line line : lines) {
            if (line.getSubscriber().getName().toLowerCase().contains(text.toLowerCase())) found.add(line);
        }
        return found;
    }

    public ArrayList<Line> billedLines(String month) {
        ArrayList<Line> result = new ArrayList<>();
        for (Line line : lines) {
            if (line.getStartMonth().compareTo(month) <= 0) result.add(line);
        }
        return result;
    }

    public long paid(int number, String month) {
        long total = 0;
        for (Payment p : payments) {
            if (p.getNumber() == number && p.getMonth().equals(month)) total += p.getAmount();
        }
        return total;
    }

    public long remaining(Line line, String month) {
        return Math.max(0, line.monthlyCost() - paid(line.getSubscriber().getNumber(), month));
    }

    public long expectedIncome(String month) {
        long total = 0;
        for (Line line : billedLines(month)) total += line.monthlyCost();   // polymorphism
        return total;
    }
}
