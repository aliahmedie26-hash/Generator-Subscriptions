public abstract class Line {
    private Subscriber subscriber;
    private int amperes;
    private String startMonth;

    public Line(Subscriber subscriber, int amperes, String startMonth) {
        this.subscriber = subscriber;
        this.amperes = amperes;
        this.startMonth = startMonth;
    }

    public abstract long monthlyCost();
    public abstract String type();

    public Subscriber getSubscriber() { return subscriber; }
    public int getAmperes() { return amperes; }
    public void setAmperes(int amperes) { this.amperes = amperes; }
    public String getStartMonth() { return startMonth; }
}
