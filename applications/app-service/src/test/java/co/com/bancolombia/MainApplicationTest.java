package co.com.bancolombia;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

class MainApplicationTest {

    /** Verifica que main arranque Spring, sin levantar la aplicación de verdad. */
    @Test
    void mainStartsSpringApplication() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            String[] args = {};

            MainApplication.main(args);

            spring.verify(() -> SpringApplication.run(eq(MainApplication.class), any(String[].class)));
        }
    }
}
