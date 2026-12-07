package ma.enset.exam.transfer.api;

import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.exam.transfer.domain.TransferStatus;
import ma.enset.exam.transfer.domain.TransferType;

public record TransferResponse(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal amount,
        String description,
        Instant date,
        TransferType type,
        TransferStatus status) {
}
