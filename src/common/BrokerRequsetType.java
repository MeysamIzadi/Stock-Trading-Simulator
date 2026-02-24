package common;

public enum BrokerRequsetType {
    ADD_REGULAR_USER(1),
    UPDATE_REGULAR_USER(2),
    BAN_USER(3),
    UNBAN_USER(4),
    CHANGE_PASS(5),
    DEPOSIT_TO_USER(6),
    VIEW_USER_TRANSACTIONS(7),
    VIEW_REGULAR_USERS(8),
    LOGOUT(9);

    private final int value;

    BrokerRequsetType(int value) {
        this.value = value;
    }
}