package Juskev.model;

import lombok.*;

import java.math.BigDecimal;

/**
 * Línea de un pedido (producto + cantidad).
 *
 * Ya NO es una colección aparte: va EMBEBIDA dentro del documento del pedido
 * (lista "detalles"). Así un pedido se guarda y se lee completo en una sola operación.
 *
 * Se copian aquí el nombre, la imagen y los precios del producto en el momento de la compra,
 * para que la factura no cambie si después se edita o se elimina el producto.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetallePedido {

    private Long productoId;
    private String nombreProducto;
    private String imagenUrl;

    private Integer cantidad;

    // Precio base del producto (antes de descuento)
    private BigDecimal precioOriginal;

    // Porcentaje de descuento que tenía el producto al comprar (0-100)
    private Integer descuento;

    // Precio unitario final (ya con descuento aplicado)
    private BigDecimal precioUnitario;

    private String talla;
    private String color;

    /** Subtotal de la línea = precio unitario final × cantidad */
    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    /** Subtotal sin descuento = precio original × cantidad */
    public BigDecimal getSubtotalSinDescuento() {
        BigDecimal base = precioOriginal != null ? precioOriginal : precioUnitario;
        return base.multiply(BigDecimal.valueOf(cantidad));
    }

    /** Valor del descuento de la línea = subtotal sin descuento − subtotal */
    public BigDecimal getValorDescuento() {
        return getSubtotalSinDescuento().subtract(getSubtotal());
    }
}
