package common.dto;

import java.io.Serializable;

// کلاس انتزاعی پدر که قابلیت انتقال در شبکه را دارد
public abstract class Asset implements Serializable {
    protected String symbol;
    protected String name;

    public Asset(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }
}