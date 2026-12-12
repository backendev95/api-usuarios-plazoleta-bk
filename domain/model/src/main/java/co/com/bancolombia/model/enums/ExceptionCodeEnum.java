package co.com.bancolombia.model.enums;

import co.com.bancolombia.model.exceptions.BusinessException;
import lombok.Getter;
import reactor.core.publisher.Mono;

import javax.lang.model.type.ErrorType;


@Getter
public enum ExceptionCodeEnum {

    USR001("Usuario no encontrado.", ErrorTypeEnum.NOT_FOUND),
    USR002("El documento ya se encuentra registrado.", ErrorTypeEnum.CONFLICT),
    USR003("El correo ya se encuentra registrado.", ErrorTypeEnum.CONFLICT),
    USR004("EL usuario debe ser mayor de edad.", ErrorTypeEnum.BAD_REQUEST),
    USR005("Rol no encontrado.", ErrorTypeEnum.NOT_FOUND),
    USR006("No tiene permiso sobre este usuario.", ErrorTypeEnum.FORBIDDEN),
    USR007("El correo no tiene un formato válido.", ErrorTypeEnum.BAD_REQUEST),
    USR008("El celular debe tener máximo 13 caracteres y puede iniciar con +.", ErrorTypeEnum.BAD_REQUEST),
    USR009("El documento debe ser numérico (5 a 20 dígitos).", ErrorTypeEnum.BAD_REQUEST),
    USR010("El campo es obligatorio.", ErrorTypeEnum.BAD_REQUEST),
    USR011("El campo supera la longitud máxima permitida.", ErrorTypeEnum.BAD_REQUEST),
    USR012("La fecha de nacimiento debe ser anterior a hoy.", ErrorTypeEnum.BAD_REQUEST),
    USR013("La clave debe tener entre 8 y 64 caracteres, con letras y números.", ErrorTypeEnum.BAD_REQUEST),
    AUT001("Correo o clave incorrectos.", ErrorTypeEnum.UNAUTHORIZED),
    AUT002("Token ausente, inválido o expirado.", ErrorTypeEnum.UNAUTHORIZED),
    AUT003("No tiene permisos para realizar esta acción.", ErrorTypeEnum.FORBIDDEN),
    AUT004("El usuario no tiene un rol valido.", ErrorTypeEnum.FORBIDDEN),
    AUT005("El correo y la clave son obligatorios.", ErrorTypeEnum.BAD_REQUEST),
    GEN001("La petición no es válida.", ErrorTypeEnum.BAD_REQUEST),
    GEN002("Ocurrió un error inesperado.", ErrorTypeEnum.INTERNAL),
    ;

    private final String code;
    private final String description;
    private final ErrorTypeEnum type;

    ExceptionCodeEnum(String description, ErrorTypeEnum type) {
        this.code = this.name();
        this.description = description;
        this.type = type;
    }

}
