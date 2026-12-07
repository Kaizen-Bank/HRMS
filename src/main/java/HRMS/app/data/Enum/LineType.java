package HRMS.app.data.Enum;

import java.math.BigDecimal;
import java.util.Objects;

public enum LineType {
    EARNING, DEDUCTION;

    public BigDecimal signedAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount is required");
        return switch (this) {
            case EARNING -> amount;
            case DEDUCTION -> amount.negate();
        };
    }
}
