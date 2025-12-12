public interface Asset {

    String getSymbol();
    String getName();
    double getCurrentPrice();
    void updatePrice(double newPrice);
    int getAvailableQuantity();
    void adjustQuantity(int amount);
    double getAveragePrice();
}