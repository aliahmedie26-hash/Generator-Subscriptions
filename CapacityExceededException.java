public class CapacityExceededException extends Exception {
    public CapacityExceededException(int wanted, int free) {
        super("Not enough capacity: need " + wanted + " A, only " + free + " A free.");
    }
}
