package common.dto;

import java.io.Serializable;

public class CancelOrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private int orderId;

    public CancelOrderDTO(int orderId) {
        this.orderId = orderId;
    }

    public int getOrderId() {
        return orderId;
    }
}