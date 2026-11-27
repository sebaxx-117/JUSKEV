package Juskev.service;


import Juskev.model.Usuario;
import Juskev.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Deja el correo en minúsculas y sin espacios, para que "Juan@Gmail.com " y
     * "juan@gmail.com" sean el mismo usuario (MongoDB distingue mayúsculas).
     */
    public static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public Usuario registrar(String nombre, String email, String password) {
        email = normalizarEmail(email);
        nombre = nombre == null ? "" : nombre.trim();
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        }
        Usuario usuario = Usuario.builder()
            .nombre(nombre)
            .email(email)
            .password(passwordEncoder.encode(password))
            .rol(Usuario.Rol.CLIENTE)
            .activo(true)
            .build();
        return usuarioRepository.save(usuario);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(normalizarEmail(email)).orElse(null);
    }

    public long totalClientes() {
        return usuarioRepository.findAll().stream()
            .filter(u -> u.getRol() == Usuario.Rol.CLIENTE)
            .count();
    }

    public java.util.List<Usuario> obtenerTodosLosClientes() {
        return usuarioRepository.findAll().stream()
            .filter(u -> u.getRol() == Usuario.Rol.CLIENTE)
            .toList();
    }
}