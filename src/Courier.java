import java.util.List;
import java.util.concurrent.BrokenBarrierException;

public class Courier  extends Thread {
    private final int id;
    private final Ramp ramp;
    private final WaveCoordinator waveCoordinator;

    private Exception caughtException;
    private final ThreadExceptionManager exceptionManager;

    private final Stats stats;

    public Courier(int id, Ramp ramp, WaveCoordinator waveCoordinator, ThreadExceptionManager exceptionManager, Stats stats) {
        this.id = id;
        this.ramp = ramp;
        this.waveCoordinator = waveCoordinator;
        this.exceptionManager = exceptionManager;

        this.stats = stats;
    }

    @Override
    public void run() {
        try {
            for (int wave = 0; wave < 3; wave++) {
                while (true) {
                    List<ProductTask> batch = ramp.takeBatch();

                    if (batch == null) {
                        break;
                    }

                    deliverBatch(batch);
                    stats.registerCourierTrip(wave);
                }

                waveCoordinator.awaitWave();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            caughtException = e;
            exceptionManager.interruptThread();
        } catch (BrokenBarrierException e) {
            caughtException = e;
            exceptionManager.interruptThread();
        }
    }

    private void deliverBatch(List<ProductTask> batch) {
        System.out.println("Courier " + id + " delivered " + batch.size() + " products.");
    }

    public Exception getCaughtException() {
        return caughtException;
    }
}
