package Juskev.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Colección "pedidos" (ventas online y ventas físicas).
 * Los detalles (productos comprados) van embebidos dentro del mismo documento.
 */
@Document(collection = "pedidos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Pedido {

    @Id
    private Long id;

    // Referencia al usuario que compró (null en ventas físicas)
    @Indexed
    private Long usuarioId;

    // Para ventas físicas el usuario puede ser nulo, se guarda solo el nombre
    private String nombreCliente;

    @Indexed
    @Builder.Default
    private LocalDateTime fechaPedido = LocalDateTime.now();

    @Indexed
    @Builder.Default
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @Builder.Default
    private TipoVenta tipoVenta = TipoVenta.ONLINE;

    private String nombreVendedor; // para ventas físicas

    private BigDecimal total;

    private String notas;

    // Productos del pedido (documentos embebidos)
    @Builder.Default
    private List<DetallePedido> detalles = new ArrayList<>();

    public enum EstadoPedido {
        PENDIENTE, EN_PROCESO, COMPLETADO, CANCELADO
    }

    public enum TipoVenta {
        ONLINE, FISICA
    }
}
