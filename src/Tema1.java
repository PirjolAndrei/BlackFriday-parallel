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

        List<Order> orders = OrderReader.readOrders(inputPath.resolve("orders.txt"), P);

        List<Product> products = OrderReader.readProducts(inputPath.resolve("order_products.txt"));


    }
}
