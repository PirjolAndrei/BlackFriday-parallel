public class ProductTask {
    private final Order order;
    private final String productId;

    public ProductTask(Order order, String productId) {
        this.order = order;
        this.productId = productId;
    }

    public Order getOrder() {
        return order;
    }

    public String getProductId() {
        return productId;
    }
}
