public class Subscriber {
    private int number;
    private String name;
    private String phone;

    public Subscriber(int number, String name, String phone) {
        this.number = number;
        this.name = name;
        this.phone = phone;
    }

    public int getNumber() { return number; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
}
