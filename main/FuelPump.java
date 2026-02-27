public class FuelPump {
    private static int nextId = 1;
    private int id;
    private double flowRate;
    private boolean busy;
    private Car currentCar;
    private int openedAtDay;

    public FuelPump(double flowRate, int openedAtDay) {
        this.id = nextId++;
        this.flowRate = flowRate;
        this.busy = false;
        this.currentCar = null;
        this.openedAtDay = openedAtDay;
    }

    public int getId() { return id; }
    public double getFlowRate() { return flowRate; }
    public boolean isBusy() { return busy; }
    public Car getCurrentCar() { return currentCar; }
    public int getOpenedAtDay() { return openedAtDay; }

    public void serve(Car car, double currentTime) {
        this.busy = true;
        this.currentCar = car;
        car.setStartServiceTime(currentTime);
        double serviceTime = car.getDesiredFuel() / flowRate;
        car.setEndServiceTime(currentTime + serviceTime);
    }

    public void finishService() {
        this.busy = false;
        this.currentCar = null;
    }
}