import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Stats {
    private final int[] nrOrders;
    private final int[] nrProducts;
    private final int[] nrTrips;

    public Stats() {
        nrOrders = new int[3];
        nrProducts = new int[3];
        nrTrips = new int[3];
    }

    public synchronized void registerShippedOrder(int tier, int noProducts) {
        nrOrders[tier]++;
        nrProducts[tier] += noProducts;
    }

    public synchronized void registerCourierTrip(int tier) {
        nrTrips[tier]++;
    }

    public void writeStats(Path path) throws IOException {
        BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                                                        StandardOpenOption.WRITE);

        for (int i = 0; i < 3; i++) {
            String tier = getTier(i);

            if (tier == null) {
                throw new IllegalArgumentException("Tier doesn't exist");
            }

            writer.write(tier + "," + nrOrders[i] + "," + nrProducts[i] + "," + nrTrips[i]);
            writer.newLine();
        }

        writer.flush();
    }

    private String getTier(int tierId) {
        if (tierId == 0) {
            return "EXPRESS";
        } else if (tierId == 1) {
            return "STANDARD";
        } else if (tierId == 2) {
            return "ECONOMY";
        }

        return null;
    }
}
