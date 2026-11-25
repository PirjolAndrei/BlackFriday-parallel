import java.util.List;
import java.util.ArrayList;

public class Order {
        String orderId;
        int nrProducts;
        String tier;

        List<String> products;

        public Order(String orderId, int nrProducts, String tier) {
            this.orderId = orderId;
            this.nrProducts = nrProducts;
            this.tier = tier;

            products = new ArrayList<>();
        }

        public void addProduct(String orderId) {
            products.add(orderId);
        }
}
