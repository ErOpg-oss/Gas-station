public class Event implements Comparable<Event> {
    public static final int CAR_ARRIVAL = 1;
    public static final int SERVICE_END = 2;
    public static final int DELIVERY_START = 3;
    public static final int DELIVERY_END = 4;
    public static final int PUMP_OPEN = 5;

    public double time;
    public int type;
    public Car car;
    public FuelPump pump;

    public Event(double time, int type, Car car, FuelPump pump) {
        this.time = time;
        this.type = type;
        this.car = car;
        this.pump = pump;
    }

    @Override
    public int compareTo(Event other) {
        return Double.compare(this.time, other.time);
    }
}