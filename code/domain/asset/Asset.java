package domain.asset;

import java.math.BigDecimal;

public interface Asset {

    String getSymbol();

    String getName();

    BigDecimal getCurrentPrice();

    void updatePrice(BigDecimal newPrice);

    int getAvailableQuantity();

    void adjustQuantity(int amount);

    BigDecimal getAveragePrice();
}