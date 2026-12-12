package co.com.bancolombia.api.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateUserRequest(

        @NotBlank(message = "El nombre el requerido.")
        @Size(max = 100, message = "En nombre admite máximo 100 caracteres.")
        String name,

        @NotBlank(message = "El apellido el requerido.")
        @Size(max = 100, message = "En apellido admite máximo 100 caracteres.")
        String lastName,

        @NotBlank(message = "El documento es obligatorio.")
        @Pattern(regexp = "^\\d{5,20}$", message = "El documento debe ser numérico (5 a 20 dígitos).")
        String documentNumber,

        @NotBlank(message = "El celular es obligatorio.")
        @Pattern(regexp = "^\\+?\\d{1,12}$", message = "El celular debe tener máximo 13 caracteres y puede iniciar con +.")
        String phoneNumber,

        @NotNull(message = "La fecha de nacimiento es obligatoria.")
        @Past(message = "La fecha de nacimiento debe ser menor a la fecha actual.")
        LocalDate birthDate,

        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato valido.")
        @Size(max = 150)
        String email,

        @NotBlank(message = "La clave es obligatoria.")
        @Size(min = 8, max = 64, message = "La clave debe tener entre 8 y 64 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La clave debe tener letras y números")
        String password
) {
    @Override
    public String toString() {
        return "CreateUserRequest{" +
                "email='" + email + '}';
    }
}
