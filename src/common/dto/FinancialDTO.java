package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class FinancialDTO implements Serializable {
    private String targetUserId;
    private BigDecimal amount;

    public FinancialDTO(String targetUserId, BigDecimal amount) {
        this.targetUserId = targetUserId;
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getTargetUserId() {
        return targetUserId;
    }
}
