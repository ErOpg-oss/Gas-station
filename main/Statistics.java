import java.util.*;

public class Statistics {
    private int totalArrived = 0;
    private int served = 0;
    private int refusals = 0;
    private int deliveries = 0;
    private double totalWaitTime = 0;
    private double totalServiceTime = 0;
    private double maxWaitTime = 0;
    private int maxQueueLength = 0;
    private double minFuelReserve = Double.MAX_VALUE;
    private double fuelReserveSum = 0;    
    private int fuelReserveSamples = 0;         
    private Map<Integer, Double> pumpBusyTime = new HashMap<>();
    private List<Integer> pumpOpenDays = new ArrayList<>(); 

    private Map<Integer, DailyStats> dailyStats = new LinkedHashMap<>();

    public void recordArrival() {
        totalArrived++;
    }

    public void recordService(Car car) {
        served++;
        double wait = car.getWaitingTime();
        totalWaitTime += wait;
        if (wait > maxWaitTime) maxWaitTime = wait;
        double service = car.getEndServiceTime() - car.getStartServiceTime();
        totalServiceTime += service;

        int day = getDay(car.getArrivalTime());
        DailyStats ds = dailyStats.computeIfAbsent(day, k -> new DailyStats());
        ds.served++;
        ds.totalWait += wait;
        if (wait > ds.maxWait) ds.maxWait = wait;
    }

    public void recordRefusal(double currentTime) {
        refusals++;
        int day = getDay(currentTime);
        DailyStats ds = dailyStats.computeIfAbsent(day, k -> new DailyStats());
        ds.refusals++;
    }

    public void recordDelivery(double newFuelLevel) {
        deliveries++;
        recordFuelLevel(newFuelLevel);
    }

    public void recordFuelLevel(double fuelLevel) {
        if (fuelLevel < minFuelReserve) minFuelReserve = fuelLevel;
        fuelReserveSum += fuelLevel;
        fuelReserveSamples++;
    }

    public void recordMinFuel(double fuelLevel) {
        if (fuelLevel < minFuelReserve) minFuelReserve = fuelLevel;
    }

    public void recordQueueLength(int length, double currentTime) {
        if (length > maxQueueLength) maxQueueLength = length;
    }

    public void recordPumpUsage(FuelPump pump, double startTime, double endTime) {
        double duration = endTime - startTime;
        pumpBusyTime.merge(pump.getId(), duration, Double::sum);
    }

    public void recordPumpOpen(int day) {
        pumpOpenDays.add(day);
    }

    public void recordEndOfDayFuel(int day, double fuel) {
        DailyStats ds = dailyStats.computeIfAbsent(day, k -> new DailyStats());
        ds.endFuel = fuel;
    }

    private int getDay(double timeMinutes) {
        return (int) (timeMinutes / (24 * 60)) + 1;
    }

    public void printReport(double simulationEnd, List<FuelPump> pumps, int extraPumpsOpened) {
        System.out.printf("=== Результаты симуляции АЗС (%d дней) ===\n\n", Config.SIMULATION_DAYS);

        System.out.printf("Прибыло автомобилей: %d\n", totalArrived);
        System.out.printf("Обслужено: %d\n", served);
        System.out.printf("Отказов (нет топлива): %d\n", refusals);

        double avgWait = served > 0 ? totalWaitTime / served : 0;
        System.out.printf("Ср. ожидание в очереди: %.2f мин\n", avgWait);
        System.out.printf("Макс. ожидание: %.2f мин\n", maxWaitTime);

        double avgService = served > 0 ? totalServiceTime / served : 0;
        System.out.printf("Ср. время обслуживания: %.2f мин\n", avgService);

        System.out.printf("Макс. длина очереди: %d\n", maxQueueLength);
        System.out.printf("Колонок в начале: %d\n", Config.INITIAL_PUMPS);
        System.out.printf("Колонок в конце: %d", pumps.size());
        if (extraPumpsOpened > 0) {
            System.out.printf(" (+%d открыто на дни: ", extraPumpsOpened);
            for (int i = 0; i < pumpOpenDays.size(); i++) {
                if (i > 0) System.out.print(", ");
                System.out.print(pumpOpenDays.get(i));
            }
            System.out.print(")");
        }
        System.out.println();

        System.out.printf("Доставок топлива: %d\n", deliveries);
        System.out.printf("Мин. остаток топлива: %.2f л\n", minFuelReserve == Double.MAX_VALUE ? 0 : minFuelReserve);
        System.out.printf("Ср. остаток топлива (по доставкам): %.2f л\n", fuelReserveSamples > 0 ? fuelReserveSum / fuelReserveSamples : 0);

        System.out.print("Загрузка колонок: ");
        for (FuelPump p : pumps) {
            double busy = pumpBusyTime.getOrDefault(p.getId(), 0.0);
            double load = (busy / simulationEnd) * 100;
            System.out.printf("#%d: %.1f%% ", p.getId(), load);
        }
        System.out.println("\n");

        System.out.println("=== Подневная разбивка ===");
        System.out.printf("%-4s %-10s %-15s %-10s %-15s\n", "День", "Обслужено", "Ср.ожидание(мин)", "Отказы", "Остаток(л)");
        for (int day = 1; day <= Config.SIMULATION_DAYS; day++) {
            DailyStats ds = dailyStats.get(day);
            if (ds == null) ds = new DailyStats();
            double avgDailyWait = ds.served > 0 ? ds.totalWait / ds.served : 0;
            System.out.printf("%-4d %-10d %-15.2f %-10d %-15.2f\n",
                    day, ds.served, avgDailyWait, ds.refusals, ds.endFuel);
        }
        System.out.println();
    }

    private static class DailyStats {
        int served = 0;
        double totalWait = 0;
        double maxWait = 0;
        int refusals = 0;
        double endFuel = 0;
    }
}