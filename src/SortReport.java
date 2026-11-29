import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.RecursiveTask;

public class SortReport extends RecursiveTask<List<Map.Entry<String, Integer>>> {
    private final Map<String, Integer> freq;

    public SortReport(Map<String, Integer> freq) {
        this.freq = freq;
    }

    @Override
    protected List<Map.Entry<String,Integer>> compute() {
        List<Map.Entry<String,Integer>> sortedFreq = new ArrayList<>(freq.entrySet());

        sortedFreq.sort((entry1, entry2) -> {
            int freqCmp = Integer.compare(entry2.getValue(), entry1.getValue());

            if (freqCmp == 0) {
                return entry1.getKey().compareTo(entry2.getKey());
            }

            return freqCmp;
        });

        List<Map.Entry<String, Integer>> topFive = new ArrayList<>();

        int addedProducts = 1;
        for (Map.Entry<String, Integer> entry : sortedFreq) {
            if (addedProducts > 5) {
                break;
            }

            topFive.add(entry);
            addedProducts++;
        }

        return topFive;
    }
}
