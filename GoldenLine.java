public class GoldenLine extends Line {
    public static final long PRICE = 18000;

    public GoldenLine(Subscriber subscriber, int amperes, String startMonth) {
        super(subscriber, amperes, startMonth);
    }

    @Override
    public long monthlyCost() { return getAmperes() * PRICE; }

    @Override
    public String type() { return "GOLDEN"; }
}
