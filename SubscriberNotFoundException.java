public class SubscriberNotFoundException extends RuntimeException {
    public SubscriberNotFoundException(int number) {
        super("No subscriber with number " + number);
    }
}
