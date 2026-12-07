package HRMS.app.data.Enum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public enum CalcType {
    FIXED, PERCENTAGE;

    public BigDecimal calculate(BigDecimal configuredAmount, BigDecimal baseAmount) {
        Objects.requireNonNull(configuredAmount, "configuredAmount is required");
        Objects.requireNonNull(baseAmount, "baseAmount is required");

        return switch (this) {
            case FIXED -> configuredAmount;
            case PERCENTAGE -> baseAmount.multiply(configuredAmount)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        };
    }
}
