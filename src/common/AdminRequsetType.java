package common;

import java.net.Authenticator.RequestorType;

public enum AdminRequsetType {
    OPEN_MARKET(1),
    CLOSE_MARKET(2),
    ADD_BROKER_USER(3),
    REMOVE_BROKER_USER(4),
    UPDATE_BROKER_USER(5),
    VIEW_USERS(6),
    ADD_STOCK(7),
    REMOVE_STOCK(8),
    UPDATE_STOCK(9),
    VIEW_STOCKS(10),
    VIEW_TRANSACTIONS(11),
    VIEW_MARKET_STATUS(12),
    GET_STOCK_LOGS(13),
    LOGOUT(14);

    private final int value;

    AdminRequsetType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}