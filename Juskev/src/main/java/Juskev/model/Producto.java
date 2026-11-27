package Juskev.model;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Colección "productos" de MongoDB. */
@Document(collection = "productos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Producto {

    // Id numérico autoincremental (lo asigna IdSecuenciaListener antes de guardar)
    @Id
    private Long id;

    private String nombre;

    private String marca;

    private String descripcion;

    private BigDecimal precio;

    private BigDecimal precioOriginal; // precio antes del descuento

    // Descuento en porcentaje (0-100). Si es 0, no hay descuento.
    @Builder.Default
    private Integer descuento = 0;

    @Builder.Default
    private Integer stock = 0;

    @Indexed
    private Categoria categoria;

    // Tallas disponibles separadas por coma: "S,M,L,XL"
    private String tallas;

    // Colores en hex separados por coma: "#1a1a1a,#c9a84c"
    private String colores;

    private String imagenUrl;

    // Imágenes adicionales del producto (URLs separadas por coma)
    private String imagenesExtra;

    private String badge; // "Nuevo", "Sale", null

    @Builder.Default
    private boolean enOferta = false;

    // Rating calculado (0.0 - 5.0)
    @Builder.Default
    private Double rating = 0.0;

    @Builder.Default
    private Integer numResenas = 0;

    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Indexed
    @Builder.Default
    private boolean activo = true;

    // Indica si aparece en el carrusel del inicio
    @Builder.Default
    private boolean enCarrusel = false;

    private String carruselTag; // "Nueva Colección 2025", etc.

    private String carruselTitulo;

    private String carruselDescripcion;


    public enum Categoria {
        ropa, accesorios, calzado, pantalones
    }

    // Precio final (con descuento aplicado)
    public BigDecimal getPrecioFinal() {
        if (descuento != null && descuento > 0) {
            BigDecimal factor = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(descuento).divide(BigDecimal.valueOf(100))
            );
            return precio.multiply(factor).setScale(0, java.math.RoundingMode.HALF_UP);
        }
        return precio;
    }

    public boolean isSinStock() {
        return stock != null && stock <= 0;
    }

    /** Retorna lista de tallas disponibles (split por coma) */
    public java.util.List<String> getTallasLista() {
        if (tallas == null || tallas.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(tallas.split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .toList();
    }

    /** Retorna lista de colores en hex (split por coma) */
    public java.util.List<String> getColoresLista() {
        if (colores == null || colores.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(colores.split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .toList();
    }

    /** Retorna lista de URLs de imágenes extra (split por coma) */
    public java.util.List<String> getImagenesExtraLista() {
        if (imagenesExtra == null || imagenesExtra.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(imagenesExtra.split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .toList();
    }

    /** Todas las imágenes: principal + extras */
    public java.util.List<String> getTodasLasImagenes() {
        java.util.List<String> lista = new java.util.ArrayList<>();
        if (imagenUrl != null && !imagenUrl.isBlank()) lista.add(imagenUrl);
        lista.addAll(getImagenesExtraLista());
        return lista;
    }
}