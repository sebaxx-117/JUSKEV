package Juskev.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Colección "resenas": una reseña (estrellas + comentario) de un producto.
 * Se guarda aparte del producto y lo referencia por productoId, porque
 * un producto puede tener muchas reseñas y el documento crecería sin límite.
 */
@Document(collection = "resenas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Resena {

    @Id
    private Long id;

    // Referencia al producto (equivale a la llave foránea de SQL)
    @Indexed
    private Long productoId;

    private Long usuarioId;

    private String nombreAutor;

    private Integer estrellas; // 1-5

    private String comentario;

    @Builder.Default
    private LocalDateTime fechaResena = LocalDateTime.now();
}
