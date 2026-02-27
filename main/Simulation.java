import java.util.*;

public class Simulation {
    private GasStation gasStation;
    private CarGenerator carGenerator;
    private EventQueue eventQueue;
    private Statistics stats;
    private Random rand;
    private double simulationEnd;
    private double currentTime = 0;
    private boolean expansionScheduled = false;

    public Simulation() {
        rand = new Random(Config.RANDOM_SEED);
        gasStation = new GasStation(Config.INITIAL_PUMPS, Config.INITIAL_FUEL,
                Config.MAX_FUEL_CAPACITY, Config.DELIVERY_INTERVAL,
                Config.DELIVERY_VOLUME, Config.MAX_PUMPS);
        carGenerator = new CarGenerator(rand);
        eventQueue = new EventQueue();
        stats = new Statistics();
        simulationEnd = Config.SIMULATION_DAYS * 24 * 60.0;
    }

    public void run() {
        stats.recordMinFuel(gasStation.getFuelReserve());

        double firstArrival = carGenerator.generateNextArrival(0);
        eventQueue.add(new Event(firstArrival, Event.CAR_ARRIVAL, null, null));
        eventQueue.add(new Event(Config.DELIVERY_INTERVAL, Event.DELIVERY_START, null, null));

        int lastDay = 0;
        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.poll();
            currentTime = event.time;
            if (currentTime > simulationEnd) break;

            int currentDay = (int) (currentTime / (24 * 60)) + 1;
            if (currentDay > lastDay) {
                if (lastDay > 0 && lastDay <= Config.SIMULATION_DAYS) {
                    stats.recordEndOfDayFuel(lastDay, gasStation.getFuelReserve());
                }
                lastDay = currentDay;
            }

            switch (event.type) {
                case Event.CAR_ARRIVAL:
                    handleCarArrival(event);
                    double nextArrival = carGenerator.generateNextArrival(currentTime);
                    if (nextArrival <= simulationEnd) {
                        eventQueue.add(new Event(nextArrival, Event.CAR_ARRIVAL, null, null));
                    }
                    break;
                case Event.SERVICE_END:
                    handleServiceEnd(event);
                    break;
                case Event.DELIVERY_START:
                    handleDeliveryStart(event);
                    break;
                case Event.DELIVERY_END:
                    handleDeliveryEnd(event);
                    break;
                case Event.PUMP_OPEN:
                    handlePumpOpen(event);
                    break;
            }

            stats.recordQueueLength(gasStation.getQueueSize(), currentTime);
        }

        if (lastDay <= Config.SIMULATION_DAYS) {
            stats.recordEndOfDayFuel(lastDay, gasStation.getFuelReserve());
        }

        stats.printReport(simulationEnd, gasStation.getPumps(), gasStation.getExtraPumpsOpened());
    }

    private void handleCarArrival(Event event) {
        Car car = new Car(currentTime, rand);
        stats.recordArrival();

        FuelPump freePump = gasStation.findFreePump();
        if (freePump != null) {
            startService(freePump, car);
        } else {
            gasStation.getQueue().add(car);
        }
    }

    private boolean startService(FuelPump pump, Car car) {
        if (!gasStation.hasEnoughFuel(car.getDesiredFuel())) {
            stats.recordRefusal(currentTime);
            return false;
        }
        pump.serve(car, currentTime);
        eventQueue.add(new Event(car.getEndServiceTime(), Event.SERVICE_END, car, pump));
        return true;
    }

    private void handleServiceEnd(Event event) {
        FuelPump pump = event.pump;
        Car car = event.car;

        gasStation.dispenseFuel(car.getDesiredFuel());
        stats.recordMinFuel(gasStation.getFuelReserve());

        stats.recordService(car);
        stats.recordPumpUsage(pump, car.getStartServiceTime(), car.getEndServiceTime());

        pump.finishService();

        while (!gasStation.getQueue().isEmpty()) {
            Car nextCar = gasStation.getQueue().poll();
            double waitTime = currentTime - nextCar.getArrivalTime();
            if (waitTime > Config.QUEUE_THRESHOLD && !expansionScheduled && gasStation.canAddPump()) {
                double openTime = currentTime + Config.EXPANSION_DELAY;
                if (openTime <= simulationEnd) {
                    eventQueue.add(new Event(openTime, Event.PUMP_OPEN, null, null));
                    expansionScheduled = true;
                }
            }
            if (startService(pump, nextCar)) {
                break;
            }
        }
    }

    private void handleDeliveryStart(Event event) {
        eventQueue.add(new Event(currentTime + Config.DELIVERY_DURATION, Event.DELIVERY_END, null, null));
    }

    private void handleDeliveryEnd(Event event) {
        gasStation.receiveDelivery();
        stats.recordDelivery(gasStation.getFuelReserve());
        double nextDelivery = currentTime + Config.DELIVERY_INTERVAL;
        if (nextDelivery <= simulationEnd) {
            eventQueue.add(new Event(nextDelivery, Event.DELIVERY_START, null, null));
        }
    }

    private void handlePumpOpen(Event event) {
        if (!gasStation.canAddPump()) return;
        int day = (int) (currentTime / (24*60)) + 1;
        FuelPump newPump = new FuelPump(Config.DEFAULT_FLOW_RATE, day);
        gasStation.addPump(newPump);
        stats.recordPumpOpen(day);
        expansionScheduled = false;

        while (!gasStation.getQueue().isEmpty()) {
            Car car = gasStation.getQueue().poll();
            if (startService(newPump, car)) {
                break;
            }
        }
    }

    public static void main(String[] args) {
        Simulation sim = new Simulation();
        sim.run();
    }
}