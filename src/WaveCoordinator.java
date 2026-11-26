import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class WaveCoordinator {
    private CyclicBarrier agentsBarrier;
    private CyclicBarrier waveBarrier;

    public WaveCoordinator(int P) {
        agentsBarrier = new CyclicBarrier(P);

        waveBarrier = new CyclicBarrier(2 * P);
    }

    public void awaitAgents() throws BrokenBarrierException, InterruptedException {
        agentsBarrier.await();
    }

    public void awaitWave() throws BrokenBarrierException, InterruptedException {
        waveBarrier.await();
    }
}
