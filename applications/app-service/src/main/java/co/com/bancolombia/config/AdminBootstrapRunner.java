package co.com.bancolombia.config;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.usecase.auth.AdminBootstrapUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements ApplicationRunner {

    private final AdminBootstrapUseCase adminBootstrapUseCase;
    private final Clock clock;

    @Value("${bootstrap.admin.email:}")
    private String email;
    @Value("${bootstrap.admin.password:}")
    private String password;
    @Value("${bootstrap.admin.name:Super}")
    private String name;
    @Value("${bootstrap.admin.last-name:Admin}")
    private String lastName;
    @Value("${bootstrap.admin.document:1090493388}")
    private String document;
    @Value("${bootstrap.admin.phone:+573123504549}")
    private String phoneNumber;
    @Value("${bootstrap.admin.birth-date:1995-12-28}")
    private LocalDate birthDate;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (email.isBlank() || password.isBlank()) {
            log.warn("Correo y contraseña del super admin no configurados: no se crea el super admin.");
            return;
        }

        User admin = User.builder()
                .name(name)
                .lastName(lastName)
                .email(email.trim().toLowerCase())
                .password(password)
                .documentNumber(document)
                .phoneNumber(phoneNumber)
                .birthDate(birthDate)
                .createAt(LocalDate.now(clock))
                .build();

        adminBootstrapUseCase.createAdmin(admin)
                .doOnNext(user -> log.info("Super admin creado con id: {} y correo: {} ", user.getId(), user.getEmail()))
                .switchIfEmpty(Mono.fromRunnable(() -> log.info("El super admin ya existe con el correo: {}.", email)))
                .onErrorResume(error -> {
                    log.error("No se pudo crear el super admin", error);
                    return Mono.empty();
                })
                .block();
    }
}
