import java.io.BufferedReader;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderReader {
    public static void readCurrSectionOrder(long start, long end, Path orderPath, List<Order> orders) throws IOException {
        try (RandomAccessFile file = new RandomAccessFile(orderPath.toFile(), "r")) {
            if (start > 0) {
                file.seek(start - 1);

                int previousByte = file.read();

                if (previousByte != '\n') {
                    file.readLine();
                }
            } else {
                file.seek(start);
            }

            while (file.getFilePointer() < end) {
                String line = file.readLine();

                if (line == null) {
                    break;
                }

                String[] fields = line.split(",");

                orders.add(new Order(fields[0], Integer.parseInt(fields[1]), fields[2]));
            }
        }
    }

    public static List<Order> readOrders(Path orderPath, Path productsPath, int P, TaskQueue taskQueue) throws IOException {
        List<Order> finalOrders = new ArrayList<>();

        OrderThread[] threads = new OrderThread[P];

        for (int i = 0; i < P; i++) {
            threads[i] = new OrderThread(i, P, orderPath, productsPath, taskQueue);
            threads[i].start();
        }

        for (int i = 0; i < P; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        for (int i = 0; i < P; i++) {
            if (threads[i].getCaughtException() != null) {
                throw (new IOException("Thread" + i + "caught an exception", threads[i].getCaughtException()));
            }

            finalOrders.addAll(threads[i].getOrders());
        }

        return finalOrders;
    }

    public static void readProductsForOrders(Path productsPath, List<Order> orders) throws IOException {
        Map<String, Order> orderMap = new HashMap<>();

        for (Order order : orders) {
            if (order.getNrProducts() > 0) {
                orderMap.put(order.getOrderId(), order);
            }
        }

        try (BufferedReader reader = Files.newBufferedReader(productsPath)) {
            String line = reader.readLine();
            while (line != null) {
                String[] fields = line.split(",");
                String orderId = fields[0];
                String productId = fields[1];

                Order order = orderMap.get(orderId);

                if (order != null) {
                    order.getProducts().add(productId);
                }

                line = reader.readLine();
            }
        }
    }
}
