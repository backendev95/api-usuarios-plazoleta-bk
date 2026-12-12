package co.com.bancolombia.config;

import org.junit.jupiter.api.Test;

import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClockConfigTest {

    @Test
    void clockUsesBogotaTimeZone() {
        assertEquals(ZoneId.of("America/Bogota"), new UseCasesConfig().clock().getZone());
    }
}
