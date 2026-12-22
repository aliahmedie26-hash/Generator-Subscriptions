public class Payment {
    private int number;
    private String month;
    private long amount;

    public Payment(int number, String month, long amount) {
        this.number = number;
        this.month = month;
        this.amount = amount;
    }

    public int getNumber() { return number; }
    public String getMonth() { return month; }
    public long getAmount() { return amount; }
}
