import java.io.IOException;

public class TaskWorker extends Thread {
    private final TaskQueue taskQueue;
    private final Ramp ramp;

    private final ProductOutputWriter outputWriter;

    private Exception caughtException;
    private final ThreadExceptionManager exceptionManager;

    public TaskWorker(TaskQueue taskQueue, Ramp ramp, ProductOutputWriter outputWriter,
                      ThreadExceptionManager exceptionManager) {
        this.taskQueue = taskQueue;
        this.ramp = ramp;
        this.outputWriter = outputWriter;
        this.exceptionManager = exceptionManager;
    }

    @Override
    public void run() {
        while (true) {
            ProductTask task;

            try  {
                task = taskQueue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            if (task == null) {
                return;
            }

            try {
                processTask(task);
            } catch (Exception e) {
                caughtException = e;
                exceptionManager.interruptThread();
                return;
            }
        }
    }

    private void processTask(ProductTask task) throws IOException, InterruptedException {
        outputWriter.writeProduct(task);

        ramp.putProduct(task);

        task.order().markProductCompleted();
    }

    public Exception getCaughtException() {
        return caughtException;
    }
}
