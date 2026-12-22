public class NormalLine extends Line {
    public static final long PRICE = 12000;   // IQD per ampere

    public NormalLine(Subscriber subscriber, int amperes, String startMonth) {
        super(subscriber, amperes, startMonth);
    }

    @Override
    public long monthlyCost() { return getAmperes() * PRICE; }

    @Override
    public String type() { return "NORMAL"; }
}
