import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class OrderOutputWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public OrderOutputWriter(Path path) throws IOException {
        writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    public synchronized void writeOrder(Order order) throws IOException {
        if (order.getNrProducts() == 0) {
            return;
        }

        writer.write(order.getOrderId() + "," + order.getNrProducts() + ",shipped");

        writer.newLine();

        writer.flush();
    }

    @Override
    public synchronized void close() throws IOException {
        writer.close();
    }
}
