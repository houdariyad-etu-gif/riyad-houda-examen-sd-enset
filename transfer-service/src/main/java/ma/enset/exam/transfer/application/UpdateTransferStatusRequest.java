package ma.enset.exam.transfer.application;

import jakarta.validation.constraints.NotNull;
import ma.enset.exam.transfer.domain.TransferStatus;

public record UpdateTransferStatusRequest(@NotNull TransferStatus status) {
}
