package ma.enset.exam.beneficiary.api;

import java.time.Instant;

public record ApiError(Instant timestamp, String message) {
}
