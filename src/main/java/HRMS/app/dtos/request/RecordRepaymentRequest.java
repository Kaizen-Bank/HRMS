package HRMS.app.dtos.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RecordRepaymentRequest(
        @NotNull
        @Positive
        BigDecimal amount) {

}
