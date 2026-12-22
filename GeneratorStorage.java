import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GeneratorStorage {
    public void save(Generator g) throws IOException {
        List<String> subs = new ArrayList<>();
        for (Subscriber s : g.getSubscribers().values())
            subs.add(s.getNumber() + "," + s.getName() + "," + s.getPhone());
        List<String> lines = new ArrayList<>();
        for (Line l : g.getLines())
            lines.add(l.getSubscriber().getNumber() + "," + l.type() + "," + l.getAmperes()
                    + "," + l.getStartMonth());
        List<String> pays = new ArrayList<>();
        for (Payment p : g.getPayments())
            pays.add(p.getNumber() + "," + p.getMonth() + "," + p.getAmount());
        write("subscribers.csv", subs);
        write("lines.csv", lines);
        write("payments.csv", pays);
    }

    private void write(String file, List<String> rows) throws IOException {
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            for (String row : rows) out.println(row);
        }
    }

    private List<String> read(String file) throws IOException {
        Path path = Path.of(file);
        if (!Files.exists(path)) return new ArrayList<>();   // first run
        return Files.readAllLines(path);
    }

    public void load(Generator g) throws IOException, CapacityExceededException {
        for (String row : read("subscribers.csv")) {
            String[] f = row.split(",", -1);
            int number = Integer.parseInt(f[0]);
            g.getSubscribers().put(number, new Subscriber(number, f[1], f[2]));
        }
        for (String row : read("lines.csv")) {
            String[] f = row.split(",");
            Subscriber s = g.getSubscribers().get(Integer.parseInt(f[0]));
            Line line = createLine(f[1], s, Integer.parseInt(f[2]), f[3]);
            g.addLine(line);
        }
        for (String row : read("payments.csv")) {
            String[] f = row.split(",");
            g.getPayments().add(new Payment(Integer.parseInt(f[0]), f[1], Long.parseLong(f[2])));
        }
    }

    public static Line createLine(String type, Subscriber s, int amps, String month) {
        return switch (type) {
            case "GOLDEN" -> new GoldenLine(s, amps, month);
            case "COMMERCIAL" -> new CommercialLine(s, amps, month);
            default -> new NormalLine(s, amps, month);
        };
    }
}
