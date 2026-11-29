import java.util.List;
import java.util.ArrayList;

public class Order {
        private final String orderId;
        private final int nrProducts;
        private final String tier;
        private final List<String> products;
        private int completedProducts;

        public Order(String orderId, int nrProducts, String tier) {
            this.orderId = orderId;
            this.nrProducts = nrProducts;
            this.tier = tier;

            products = new ArrayList<>();
            completedProducts = 0;
        }

        public synchronized void markProductCompleted() {
            completedProducts++;

            if (completedProducts == nrProducts) {
                notifyAll();
            }
        }

        public synchronized void waitUntilCompleted() throws InterruptedException {
            while (completedProducts < nrProducts) {
                wait();
            }
        }

        public String getOrderId() {
            return orderId;
        }

        public int getNrProducts() {
            return nrProducts;
        }

        public List<String> getProducts() {
            return products;
        }

        public String getTier() {
            return tier;
        }
}
