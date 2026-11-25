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

    private TaskQueue taskQueue;

    private Exception caughtException;

    public OrderThread(int id, int P, Path orderPath, Path productPath, TaskQueue taskQueue) throws IOException {
        this.id = id;
        this.P = P;
        this.orderPath = orderPath;
        this.productPath = productPath;
        this.taskQueue = taskQueue;

        fileSize = Files.size(orderPath);
        orders = new ArrayList<>();
    }

    @Override
    public void run() {
        long start = id * fileSize / P;
        long end = (id + 1) * fileSize / P;

        try {
            OrderReader.readCurrSectionOrder(start, end, orderPath, orders);

            OrderReader.readProductsForOrders(productPath, orders);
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
}
