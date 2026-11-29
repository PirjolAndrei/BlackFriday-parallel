import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.RecursiveTask;

public class ProductFrequencyTask extends RecursiveTask<Map<String, Integer>> {
    private final List<String> productIds;
    private final int start;
    private final int end;
    private final int split;

    public ProductFrequencyTask(List<String> productIds, int start, int end, int split) {
        this.productIds = productIds;
        this.start = start;
        this.end = end;
        this.split = split;
    }

    @Override
    public Map<String, Integer> compute() {
        if (end - start <= split) {
            Map<String, Integer> freq = new HashMap<>();

            for (int i = start; i < end; i++) {
                String productId = productIds.get(i);
                freq.merge(productId, 1, Integer::sum);
            }

            return freq;
        }

        int mid = (start + end) / 2;

        ProductFrequencyTask leftTask = new ProductFrequencyTask(productIds, start, mid, split);
        ProductFrequencyTask rightTask = new ProductFrequencyTask(productIds, mid, end, split);

        leftTask.fork();

        Map<String, Integer> rightResult = rightTask.compute();
        Map<String, Integer> leftResult = leftTask.join();

        leftResult.forEach((productId, cnt) -> rightResult.merge(productId, cnt, Integer::sum));

        return rightResult;
    }
}
