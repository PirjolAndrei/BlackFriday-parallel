import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderReader {
    public static List<Order> readOrders(Path path, int P) throws IOException {
        List<Order> finalOrders = new ArrayList<>();

        OrderThread[] threads = new OrderThread[P];

        for (int i = 0; i < P; i++) {
            threads[i] = new OrderThread(i, P, path);
            threads[i].start();
        }

        for (int i = 0; i < P; i++) {
            try {
                threads[i].join();
                finalOrders.addAll(threads[i].getOrders());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        return finalOrders;
    }

    public static List<Product> readProducts(Path path) throws IOException {
        List<Product> products = new ArrayList<>();

        for (String line : Files.readAllLines(path)) {
            String[] fields = line.split(",");

            products.add(new Product(fields[0], fields[1]));
        }

        return products;
    }
}
