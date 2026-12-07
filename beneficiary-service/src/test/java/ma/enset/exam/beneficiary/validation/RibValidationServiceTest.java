package ma.enset.exam.beneficiary.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RibValidationServiceTest {

    private final RibValidationService service = new RibValidationService();

    @Test
    void acceptsA24DigitRib() {
        assertThatCode(() -> service.validate("123456789012345678901234"))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsRibWithWrongLength() {
        assertThatThrownBy(() -> service.validate("123456"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("24 chiffres");
    }

    @Test
    void rejectsRibContainingNonDigits() {
        assertThatThrownBy(() -> service.validate("12345678901234567890123A"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
