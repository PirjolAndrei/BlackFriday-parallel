import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class OrderThread extends Thread {
    private final int id;
    private final List<Order> orders;
    private final long fileSize;
    private final Path orderPath;
    private final Path productPath;
    private final int P;
    private final WaveCoordinator waveCoordinator;
    private final OrderOutputWriter outputWriter;

    private final TaskQueue taskQueue;

    private Exception caughtException;

    private final List<List<Order>> tieredOrders;

    public OrderThread(int id, int P, Path orderPath, Path productPath, TaskQueue taskQueue,
                       WaveCoordinator waveCoordinator, OrderOutputWriter outputWriter) throws IOException {
        this.id = id;
        this.P = P;
        this.orderPath = orderPath;
        this.productPath = productPath;
        this.taskQueue = taskQueue;
        this.waveCoordinator = waveCoordinator;
        this.outputWriter = outputWriter;

        fileSize = Files.size(orderPath);
        orders = new ArrayList<>();

        tieredOrders = new ArrayList<>();

        for (int i = 0; i <= 2; i++) {
            tieredOrders.add(new ArrayList<>());
        }
    }

    @Override
    public void run() {
        long start = id * fileSize / P;
        long end = (id + 1) * fileSize / P;

        try {
            OrderReader.readCurrSectionOrder(start, end, orderPath, orders);

            OrderReader.readProductsForOrders(productPath, orders);

            divideByTiers();

            for (int tier = 0; tier <= 2; tier++) {
                List<Order> currOrders = tieredOrders.get(tier);

                processOrders(currOrders);

                waveCoordinator.awaitAgents();
            }
        } catch (Exception e) {
            caughtException = e;
        }
    }

    public List<Order> getOrders() {
        return orders;
    }

    public Exception getCaughtException() {
        return caughtException;
    }

    private void divideByTiers() {
        for (Order order : orders) {
            int index = getTierIndex(order.getTier());
            tieredOrders.get(index).add(order);
        }
    }

    private int getTierIndex(String tier) {
        if (tier == null) {
            throw new NullPointerException("tier is null");
        }

        return switch (tier) {
            case "EXPRESS" -> 0;
            case "STANDARD" -> 1;
            case "ECONOMY" -> 2;
            default -> throw new IllegalArgumentException("Invalid tier: " + tier);
        };
    }

    private void submitTasks(List<Order> currOrders) {
        for (Order order : currOrders) {
            for (String productId : order.getProducts()) {
                ProductTask task = new ProductTask(order, productId);

                taskQueue.submit(task);
            }
        }
    }

    private void waitForOrders(List<Order> currOrders) throws InterruptedException {
        for (Order order : currOrders) {
            order.waitUntilCompleted();
        }
    }
    
    private void processOrders(List<Order> currOrders) throws InterruptedException, IOException {
        for (Order order : currOrders) {
            if (order.getNrProducts() == 0) {
                continue;
            }
            
            for (String productId : order.getProducts()) {
                ProductTask task = new ProductTask(order, productId);
                taskQueue.submit(task);
            }
            
            order.waitUntilCompleted();
            
            outputWriter.writeOrder(order);
        }
    }
}
