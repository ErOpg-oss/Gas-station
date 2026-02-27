import java.util.PriorityQueue;

public class EventQueue {
    private PriorityQueue<Event> queue = new PriorityQueue<>();

    public void add(Event e) {
        queue.add(e);
    }

    public Event poll() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}