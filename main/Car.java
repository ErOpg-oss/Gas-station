import java.util.Random;

public class Car {
    private static int nextId = 1;
    private int id;
    private double tankCapacity;
    private double fuelLevel;
    private double desiredFuel;
    private double arrivalTime;
    private double startServiceTime = 0;
    private double endServiceTime = 0;

    public Car(double arrivalTime, Random rand) {
        this.id = nextId++;
        this.arrivalTime = arrivalTime;

        int[] capacities = {40, 50, 60, 70, 80};
        this.tankCapacity = capacities[rand.nextInt(capacities.length)];

        double minFuel = 0.1 * tankCapacity;
        double maxFuel = 0.9 * tankCapacity;
        this.fuelLevel = minFuel + rand.nextDouble() * (maxFuel - minFuel);

        double freeSpace = tankCapacity - fuelLevel;
        if (freeSpace >= 5) {
            this.desiredFuel = 5 + rand.nextDouble() * (freeSpace - 5);
        } else {
            this.desiredFuel = freeSpace;
        }
    }

    public int getId() { return id; }
    public double getTankCapacity() { return tankCapacity; }
    public double getFuelLevel() { return fuelLevel; }
    public double getDesiredFuel() { return desiredFuel; }
    public double getArrivalTime() { return arrivalTime; }
    public double getStartServiceTime() { return startServiceTime; }
    public double getEndServiceTime() { return endServiceTime; }
    public void setStartServiceTime(double t) { startServiceTime = t; }
    public void setEndServiceTime(double t) { endServiceTime = t; }
    public double getWaitingTime() {
        return startServiceTime - arrivalTime;
    }
}