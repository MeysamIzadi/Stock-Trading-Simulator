package common.dto;

// ارث‌بری از کلاس Asset
public class PortfolioDTO extends Asset {
    private int quantity;
    private double currentPrice;

    public PortfolioDTO(String stockSymbol, String stockName, int quantity, double currentPrice) {
        super(stockSymbol, stockName); // ارسال نماد و نام به کلاس پدر
        this.quantity = quantity;
        this.currentPrice = currentPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public double getTotalValue() {
        return quantity * currentPrice;
    }

    // این دو متد را نگه داشتیم تا کدهای بقیه بخش‌های برنامه دست‌نخورده باقی بماند
    public String getStockSymbol() {
        return getSymbol(); // فراخوانی متد کلاس پدر
    }

    public String getStockName() {
        return getName(); // فراخوانی متد کلاس پدر
    }
}