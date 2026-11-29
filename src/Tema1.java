import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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
        Courier[] couriers = new Courier[P];

        Ramp ramp = new Ramp();
        WaveCoordinator waveCoordinator = new WaveCoordinator(P, ramp);

        ProductOutputWriter productOutputWriter = new ProductOutputWriter(Paths.get("order_products_out.txt"));

        ThreadExceptionManager exceptionManager = new ThreadExceptionManager();

        Stats stats = new Stats();

        for (int i = 0; i < P; i++) {
            agents[i] = new OrderThread(i, P, orderPath, productsPath, taskQueue, waveCoordinator, outputWriter, exceptionManager, stats);
            exceptionManager.addThread(agents[i]);

            workers[i] = new TaskWorker(taskQueue, ramp, productOutputWriter, exceptionManager);
            exceptionManager.addThread(workers[i]);

            couriers[i] = new Courier(i, ramp, waveCoordinator, exceptionManager, stats);
            exceptionManager.addThread(couriers[i]);
        }

        for (int i = 0; i < P; i++) {
            workers[i].start();
        }

        for (int i = 0; i < P; i++) {
            couriers[i].start();
        }

        for (int i = 0; i < P; i++) {
            agents[i].start();
        }

        for (int i = 0; i < P; i++) {
            agents[i].join();
        }

        List<Order> allOrders = new ArrayList<>();

        for (OrderThread agent : agents) {
            allOrders.addAll(agent.getOrders());
        }

        for (int i = 0; i < P; i++) {
            couriers[i].join();
        }

        taskQueue.close();

        for (int i = 0; i < P; i++) {
            workers[i].join();
        }

        outputWriter.close();
        productOutputWriter.close();

        for (int i = 0; i < P; i++) {
            if (agents[i].getCaughtException() != null) {
                throw new RuntimeException("Agent " + i + "caught an exception: " + agents[i].getCaughtException());
            }

            if (workers[i].getCaughtException() != null) {
                throw new RuntimeException("TaskWorker " + i +  "caught an exception: " + workers[i].getCaughtException());
            }

            if (couriers[i].getCaughtException() != null) {
                throw new RuntimeException("Courier " + i + " caught an exception: " + couriers[i].getCaughtException());
            }
        }

        stats.writeStats(Path.of("stats_out.txt"));

        ProductReport.writeReport(allOrders, P, Path.of("raport_out.txt"));
    }
}
