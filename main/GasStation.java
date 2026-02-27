import java.util.*;

public class GasStation {
    private List<FuelPump> pumps;
    private Queue<Car> queue;
    private double fuelReserve;
    private double maxFuelCapacity;
    private double deliveryInterval;
    private double deliveryVolume;
    private int extraPumpsOpened = 0;
    private int maxPumps;

    public GasStation(int numberOfPumps, double initialFuelReserve, double maxFuelCapacity,
                      double deliveryInterval, double deliveryVolume, int maxPumps) {
        pumps = new ArrayList<>();
        for (int i = 1; i <= numberOfPumps; i++) {
            pumps.add(new FuelPump(Config.DEFAULT_FLOW_RATE, 0));
        }
        queue = new LinkedList<>();
        this.fuelReserve = initialFuelReserve;
        this.maxFuelCapacity = maxFuelCapacity;
        this.deliveryInterval = deliveryInterval;
        this.deliveryVolume = deliveryVolume;
        this.maxPumps = maxPumps;
    }

    public List<FuelPump> getPumps() { return pumps; }
    public Queue<Car> getQueue() { return queue; }
    public double getFuelReserve() { return fuelReserve; }
    public int getExtraPumpsOpened() { return extraPumpsOpened; }
    public int getQueueSize() { return queue.size(); }

    public boolean hasEnoughFuel(double amount) {
        return fuelReserve >= amount;
    }

    public void dispenseFuel(double amount) {
        fuelReserve -= amount;
    }

    public void receiveDelivery() {
        fuelReserve = Math.min(fuelReserve + deliveryVolume, maxFuelCapacity);
    }

    public FuelPump findFreePump() {
        for (FuelPump p : pumps) {
            if (!p.isBusy()) return p;
        }
        return null;
    }

    public boolean canAddPump() {
        return pumps.size() < maxPumps;
    }

    public void addPump(FuelPump pump) {
        pumps.add(pump);
        extraPumpsOpened++;
    }
}