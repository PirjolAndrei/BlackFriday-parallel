import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Tema1 {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Not the right amount of arguments: java Tema1 input_path P");
        }

        Path inputPath = Paths.get(args[0]);
        int P = Integer.parseInt(args[1]);

        if (P <= 0) {
            throw new IllegalArgumentException("P must be a positive integer");
        }

        Path orderPath = inputPath.resolve("orders.txt");
        Path productsPath = inputPath.resolve("order_products.txt");
        OrderOutputWriter outputWriter = new OrderOutputWriter(Paths.get("orders_out.txt"));
        TaskQueue taskQueue = new TaskQueue();
        OrderThread[] agents = new OrderThread[P];
        TaskWorker[] workers = new TaskWorker[P];

        WaveCoordinator waveCoordinator = new WaveCoordinator(P);

        for (int i = 0; i < P; i++) {
            agents[i] = new OrderThread(i, P, orderPath, productsPath, taskQueue, waveCoordinator, outputWriter);

            workers[i] = new TaskWorker(i, taskQueue);
        }

        for (int i = 0; i < P; i++) {
            workers[i].start();
        }

        for (int i = 0; i < P; i++) {
            agents[i].start();
        }

        for (int i = 0; i < P; i++) {
            agents[i].join();
        }

        outputWriter.close();

        taskQueue.close();

        for (int i = 0; i < P; i++) {
            workers[i].join();
        }

        for (int i = 0; i < P; i++) {
            if (agents[i].getCaughtException() != null) {
                throw new RuntimeException("Agent " + i + "caught an exception: " + agents[i].getCaughtException());
            }
        }

        List<Order> orders = OrderReader.collectOrders(P, agents);
    }
}
