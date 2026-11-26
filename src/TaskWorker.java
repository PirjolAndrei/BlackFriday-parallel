public class TaskWorker extends Thread {
    private TaskQueue taskQueue;
    private int id;

    public TaskWorker(int id, TaskQueue taskQueue) {
        this.id = id;
        this.taskQueue = taskQueue;
    }

    @Override
    public void run() {
        while (true) {
            ProductTask task = null;

            try  {
                task = (ProductTask) taskQueue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            if (task == null) {
                return;
            }

            processTask(task);
        }
    }

    private void processTask(ProductTask task) {
        System.out.println("Worker " + id + " is processing task " + task.getProductId());

        task.getOrder().markProductCompleted();
    }
}
