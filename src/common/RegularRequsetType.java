package common;

public enum RegularRequsetType {
    VIEW_MARKET_STATUS(1),
    VIEW_STOCKS(2),
    VIEW_TRANSACTIONS(3),
    BUY_STOCK(4),
    SELL_STOCK(5),
    PORTFOLIO(6),
    EXPORT_PORTFOLIO(7),
    CHANGE_PASSWORD(8),
    VIEW_ORDERS(9),
    CANCEL_ORDER(10),
    VIEW_BALANCE(11),
    WITHDRAW_FUNDS(12),
    VIEW_STOCK_LOGS(13),
    LOGOUT(14);

    private final int value;

    RegularRequsetType(int value) {
        this.value = value;
    }
}