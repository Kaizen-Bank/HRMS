package HRMS.app.data.Enum;

import java.math.BigDecimal;
import java.util.Objects;

public enum AdjustmentType {
    INCREMENT, PROMOTION, ARREARS, CORRECTION;

    /** CORRECTION replaces the calculated amount; the other types add a payroll adjustment. */
    public BigDecimal apply(BigDecimal currentAmount, BigDecimal adjustmentAmount) {
        Objects.requireNonNull(currentAmount, "currentAmount is required");
        Objects.requireNonNull(adjustmentAmount, "adjustmentAmount is required");
        return switch (this) {
            case INCREMENT, PROMOTION, ARREARS -> currentAmount.add(adjustmentAmount);
            case CORRECTION -> adjustmentAmount;
        };
    }
}
