package co.com.bancolombia.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "usuarios", uniqueConstraints = {
        @UniqueConstraint(name = UserEntity.UK_EMAIL, columnNames = "correo"),
        @UniqueConstraint(name = UserEntity.UK_DOCUMENT, columnNames = "numero_documento")
})
public class UserEntity {

    public static final String UK_EMAIL = "uk_usuarios_correo";
    public static final String UK_DOCUMENT = "uk_usuarios_documento";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "BIGINT")
    private BigInteger id;
    @Column(name = "nombre", nullable = false, length = 100)
    private String name;
    @Column(name = "apellido", nullable = false, length = 100)
    private String lastName;
    @Column(name = "correo", nullable = false, length = 100)
    private String email;
    @Column(name = "numero_documento", nullable = false, length = 100)
    private String documentNumber;
    @Column(name = "numero_telefono", nullable = false, length = 13)
    private String phoneNumber;
    @Column(name = "clave", nullable = false, length = 100)
    private String password;
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate birthDate;
    @Column(name = "id_rol", nullable = false)
    private BigInteger roleId;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime createAt;
    @Column(name = "fecha_modificacion", nullable = false)
    private LocalDateTime updateAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createAt = now;
        this.updateAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updateAt = LocalDateTime.now();
    }
}
