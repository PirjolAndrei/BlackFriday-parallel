import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class WaveCoordinator {
    private final CyclicBarrier agentsBarrier;
    private final CyclicBarrier agentsFinishBarrier;
    private final CyclicBarrier waveBarrier;
    private final CyclicBarrier waveFinishBarrier;
    private final Ramp ramp;

    private int completedWaves;

    public WaveCoordinator(int P, Ramp ramp) {
        this.ramp = ramp;

        agentsBarrier = new CyclicBarrier(P);
        agentsFinishBarrier = new CyclicBarrier(P);

        waveBarrier = new CyclicBarrier(2 * P);
        waveFinishBarrier = new CyclicBarrier(2 * P);

        completedWaves = 0;
    }

    public void awaitAgents() throws BrokenBarrierException, InterruptedException {
        int finishIndex = agentsBarrier.await();

        if (finishIndex == 0) {
            ramp.closeWave();
        }

        agentsFinishBarrier.await();
    }

    public void awaitWave() throws BrokenBarrierException, InterruptedException {
        int finishIndex = waveBarrier.await();

        if (finishIndex == 0) {
            completedWaves++;

            if (completedWaves < 3) {
                ramp.openWave();
            }
        }

        waveFinishBarrier.await();
    }
}
