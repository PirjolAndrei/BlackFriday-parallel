import java.util.ArrayList;
import java.util.List;

public class ThreadExceptionManager {
    private final List<Thread> threads = new ArrayList<>();
    private boolean cancelled = false;

    public synchronized void addThread(Thread thread) {
        threads.add(thread);

        if (cancelled) {
            thread.interrupt();
        }
    }

    public synchronized void interruptThread() {
        if (cancelled) {
            return;
        }

        cancelled = true;

        List<Thread> threadsCopy = new ArrayList<>(threads);

        Thread currentThread = Thread.currentThread();

        for (Thread thread : threadsCopy) {
            if (thread == currentThread) {
                thread.interrupt();
            }
        }
    }
}
