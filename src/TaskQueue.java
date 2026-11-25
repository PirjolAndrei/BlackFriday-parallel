import java.util.ArrayDeque;
import java.util.Deque;

public class TaskQueue {
    private final Deque<ProductTask> tasks = new ArrayDeque<>();
    private boolean closed = false;

    public synchronized void submit(ProductTask productTask) {
        if (closed) {
            throw new IllegalStateException("Queue is closed");
        }

        tasks.add(productTask);

        notifyAll();
    }

    public synchronized ProductTask take() throws InterruptedException {
        while (tasks.isEmpty() && !closed) {
            wait();
        }

        if (tasks.isEmpty()) {
            return null;
        }

        return tasks.removeFirst();
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}
