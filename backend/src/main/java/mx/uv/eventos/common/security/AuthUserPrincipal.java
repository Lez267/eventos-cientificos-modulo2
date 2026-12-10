package mx.uv.eventos.common.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class AuthUserPrincipal implements UserDetails {

    private final Integer idUsuario;
    private final String correo;
    private final String nombreCompleto;
    private final String idSesion;
    private final Set<String> roles;
    private final Collection<? extends GrantedAuthority> authorities;

    public AuthUserPrincipal(Integer idUsuario, String correo, String nombreCompleto, String idSesion, Set<String> roles) {
        this.idUsuario = idUsuario;
        this.correo = correo;
        this.nombreCompleto = nombreCompleto;
        this.idSesion = idSesion;
        this.roles = roles;
        this.authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.toUpperCase()))
                .collect(Collectors.toUnmodifiableSet());
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getIdSesion() {
        return idSesion;
    }

    public Set<String> getRoles() {
        return roles;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return correo;
    }
}
