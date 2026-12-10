package mx.uv.eventos.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Completa este campo para continuar.")
            @Email(message = "Revisa el formato del correo institucional e inténtalo nuevamente.")
            String correo,

            @NotBlank(message = "Completa este campo para continuar.")
            String contrasena
    ) {
    }

    public record UsuarioSesionDto(
            Integer idUsuario,
            String correo,
            String nombre,
            String apellidos,
            String nombreCompleto,
            String telefono,
            Set<String> roles
    ) {
    }

    public record LoginResponse(
            String token,
            long inactividadMinutos,
            UsuarioSesionDto usuario
    ) {
    }

    public record RecuperarContrasenaRequest(
            @NotBlank(message = "Completa este campo para continuar.")
            @Email(message = "Revisa el formato del correo institucional e inténtalo nuevamente.")
            String correo
    ) {
    }

    public record RestablecerContrasenaRequest(
            @NotBlank(message = "El enlace de restablecimiento no es válido.")
            String token,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 10, max = 128, message = "La contraseña debe tener al menos 10 caracteres.")
            String nuevaContrasena
    ) {
    }

    public record RecuperarContrasenaResponse(
            String enlaceDesarrollo
    ) {
    }
}
