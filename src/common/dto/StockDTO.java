package common.dto;

// ارث‌بری از کلاس Asset
public class StockDTO extends Asset {
    private double price;
    private int quantity;

    public StockDTO(String symbol, String name, double price, int quantity) {
        super(symbol, name); // ارسال نماد و نام به کلاس پدر
        this.price = price;
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}