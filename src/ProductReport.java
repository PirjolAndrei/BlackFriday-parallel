import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

public class ProductReport {
    public static void writeReport(List<Order> orders, int P, Path path) throws IOException {
        List<String> products = OrderReader.getAllProducts(orders);

        int split = Math.max(1, products.size() / P);

        ForkJoinPool pool = new ForkJoinPool(P, ForkJoinPool.defaultForkJoinWorkerThreadFactory, null, false,
                                             P, P, 0, null, 60L, TimeUnit.SECONDS);

        ProductFrequencyTask wholeTask = new ProductFrequencyTask(products, 0, products.size(), split);

        Map<String, Integer> freq = pool.invoke(wholeTask);

        SortReport sortedReport = new SortReport(freq);

        List<Map.Entry<String, Integer>> topFive = pool.invoke(sortedReport);

        BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                                                        StandardOpenOption.WRITE);

        for (Map.Entry<String, Integer> entry : topFive) {
            writer.write(entry.getKey() + "," + entry.getValue());
            writer.newLine();
        }

        writer.flush();

        pool.shutdown();
    }
}
