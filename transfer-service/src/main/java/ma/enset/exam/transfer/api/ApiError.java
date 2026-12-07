package ma.enset.exam.transfer.api;

import java.time.Instant;

public record ApiError(Instant timestamp, String message) {
}
