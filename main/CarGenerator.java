import java.util.Random;

public class CarGenerator {
    private Random rand;

    public CarGenerator(Random rand) {
        this.rand = rand;
    }

    public double generateNextArrival(double currentTime) {
        double lambda = getLambda(currentTime);
        double dt = -Math.log(1 - rand.nextDouble()) / lambda;
        return currentTime + dt;
    }

    private double getLambda(double timeMinutes) {
        double hour = (timeMinutes / 60.0) % 24;
        if (hour < 6) return 0.03;
        else if (hour < 10) return 0.25;
        else if (hour < 16) return 0.12;
        else if (hour < 20) return 0.30;
        else return 0.08;
    }
}