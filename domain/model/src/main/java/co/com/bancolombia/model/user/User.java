package co.com.bancolombia.model.user;
import lombok.*;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class User {

    private BigInteger id;
    private String name;
    private String lastName;
    private String documentNumber;
    private String phoneNumber;
    private String email;
    private LocalDate birthDate;
    private String password;
    private BigInteger roleId;
    private LocalDate createAt;
    private LocalDate updateAt;
}
