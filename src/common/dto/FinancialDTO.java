package common.dto;

import java.io.Serializable;

public class FinancialDTO implements Serializable {
    private String targetUserId;
    private double amount;

    public FinancialDTO(String targetUserId, double amount) {
        this.targetUserId = targetUserId;
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public String getTargetUserId() {
        return targetUserId;
    }
}
