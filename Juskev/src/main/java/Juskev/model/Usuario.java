package Juskev.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Colección "usuarios" de MongoDB.
 * Guarda tanto a los clientes como al administrador (se diferencian por el rol).
 */
@Document(collection = "usuarios")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {

    // Id numérico autoincremental (lo asigna IdSecuenciaListener antes de guardar)
    @Id
    private Long id;

    private String nombre;

    // Índice único: no pueden existir dos usuarios con el mismo correo
    @Indexed(unique = true)
    private String email;

    // Contraseña ya encriptada con BCrypt (nunca se guarda en texto plano)
    private String password;

    @Builder.Default
    private Rol rol = Rol.CLIENTE;

    @Builder.Default
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    @Builder.Default
    private boolean activo = true;

    public enum Rol {
        CLIENTE, ADMIN
    }
}
