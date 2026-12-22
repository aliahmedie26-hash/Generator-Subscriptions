public class CommercialLine extends Line {
    public static final long PRICE = 20000;
    public static final long FIXED_FEE = 10000;

    public CommercialLine(Subscriber subscriber, int amperes, String startMonth) {
        super(subscriber, amperes, startMonth);
    }

    @Override
    public long monthlyCost() { return getAmperes() * PRICE + FIXED_FEE; }

    @Override
    public String type() { return "COMMERCIAL"; }
}
