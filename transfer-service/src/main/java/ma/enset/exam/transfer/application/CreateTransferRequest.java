package ma.enset.exam.transfer.application;

import java.math.BigDecimal;
import java.util.UUID;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.enset.exam.transfer.domain.TransferType;

public record CreateTransferRequest(
        @NotBlank String beneficiaryId,
        @NotBlank String sourceRib,
        @NotNull @DecimalMin(value = "100.00", inclusive = false) BigDecimal amount,
        String description,
        @NotNull TransferType type) {
}
