import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class OrderThread extends Thread {
    private int id;
    private List<Order> orders;
    private long fileSize;
    private Path orderPath;
    private int P;

    public OrderThread(int id, int P, Path orderPath) throws IOException {
        this.id = id;
        this.P = P;
        this.orderPath = orderPath;

        fileSize = Files.size(orderPath);
        orders = new ArrayList<>();
    }

    @Override
    public void run() {
        long start = id * fileSize / P;
        long end = (id + 1) * fileSize / P;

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

                String[] fields = line.split(",");

                orders.add(new Order(fields[0], Integer.parseInt(fields[1]), fields[2]));
            }
        } catch (IOException e) {
            throw new RuntimeException("RandomAccessFile failed", e);
        }
    }

    public List<Order> getOrders() {
        return orders;
    }
}
