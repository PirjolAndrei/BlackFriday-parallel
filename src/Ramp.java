import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Ramp {
    private static final int MAX_RAMP_CAPACITY = 20;
    private static final int MAX_COURIER_CAPACITY = 10;
    private final Deque<ProductTask> products = new ArrayDeque<>();
    private boolean waveClosed = false;

    public synchronized void putProduct(ProductTask product) throws InterruptedException {
        while (products.size() >= MAX_RAMP_CAPACITY && !waveClosed) {
            wait();
        }

        if (waveClosed) {
            throw new IllegalStateException("Wave is closed, worker should stop");
        }

        products.addLast(product);

        notifyAll();
    }

    public synchronized List<ProductTask> takeBatch() throws InterruptedException {
        while (products.size() < MAX_COURIER_CAPACITY && !waveClosed) {
            wait();
        }

        if (products.isEmpty()) {
            return null;
        }

        int batchSize = Math.min(products.size(), MAX_COURIER_CAPACITY);

        List<ProductTask> batch = new ArrayList<>(batchSize);

        for (int i = 0; i < batchSize; i++) {
            batch.add(products.pop());
        }

        notifyAll();

        return batch;
    }

    public synchronized void openWave() {
        if (!waveClosed) {
            throw new IllegalStateException("Wave is open, don't open another one");
        }

        if (!products.isEmpty()) {
            throw new IllegalStateException("Ramp still has products");
        }

        waveClosed = false;

        notifyAll();
    }

    public synchronized void closeWave() {
        if (waveClosed) {
            throw new IllegalStateException("Wave is closed, there is nothing to close");
        }

        waveClosed = true;

        notifyAll();
    }
}
