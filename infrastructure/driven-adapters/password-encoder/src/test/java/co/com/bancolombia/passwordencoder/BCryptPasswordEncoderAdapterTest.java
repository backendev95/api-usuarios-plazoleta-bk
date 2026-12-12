package co.com.bancolombia.passwordencoder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BCryptPasswordEncoderAdapterTest {

    private final BCryptPasswordEncoderAdapter adapter = new BCryptPasswordEncoderAdapter();

    @Test
    void encodedPasswordMatchesOriginal() {
        String hash = adapter.encode("Clave123").block();

        assertNotEquals("Clave123", hash);
        assertTrue(adapter.matches("Clave123", hash).block());
    }

    @Test
    void differentPasswordDoesNotMatch() {
        String hash = adapter.encode("Clave123").block();

        assertFalse(adapter.matches("Otra123", hash).block());
    }
}
