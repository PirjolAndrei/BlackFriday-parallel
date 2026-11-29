import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ProductOutputWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public ProductOutputWriter(Path path) throws IOException {
        writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    public synchronized void writeProduct(ProductTask productTask) throws IOException {
        writer.write(productTask.order().getOrderId() + "," + productTask.productId() + ",shipped");

        writer.newLine();
        writer.flush();
    }

    @Override
    public synchronized void close() throws IOException {
        writer.close();
    }
}
