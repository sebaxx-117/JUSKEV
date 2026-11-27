package Juskev.service;

import Juskev.model.DetallePedido;
import Juskev.model.Pedido;
import Juskev.model.Producto;
import Juskev.model.Usuario;
import Juskev.repository.PedidoRepository;
import Juskev.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final MongoTemplate mongoTemplate;

    // ─────────────────────────────────────────────────────────────
    //  CREAR PEDIDOS
    // ─────────────────────────────────────────────────────────────

    /** Pedido online (cliente). Queda en estado PENDIENTE. */
    public Pedido crearPedido(Usuario usuario, List<Map<String, Object>> items, String notas) {
        Pedido pedido = Pedido.builder()
            .usuarioId(usuario.getId())
            .nombreCliente(usuario.getNombre())
            .estado(Pedido.EstadoPedido.PENDIENTE)
            .tipoVenta(Pedido.TipoVenta.ONLINE)
            .fechaPedido(LocalDateTime.now())
            .notas(notas)
            .build();
        return guardarPedidoConDetalles(pedido, items);
    }

    /** Venta física registrada por el admin. Queda en estado COMPLETADO. */
    public Pedido registrarVentaFisica(String nombreCliente, String nombreVendedor,
            List<Map<String, Object>> items) {

        Pedido pedido = Pedido.builder()
            .nombreCliente(nombreCliente)
            .nombreVendedor(nombreVendedor)
            .estado(Pedido.EstadoPedido.COMPLETADO)
            .tipoVenta(Pedido.TipoVenta.FISICA)
            .fechaPedido(LocalDateTime.now())
            .build();
        return guardarPedidoConDetalles(pedido, items);
    }

    /**
     * Lógica común de una venta:
     *  1. Por cada ítem: busca el producto y valida que haya stock.
     *  2. Calcula el precio final (con descuento) y arma el detalle.
     *  3. Descuenta el stock de forma atómica.
     *  4. Suma el total y guarda el pedido (con sus detalles embebidos) en una sola operación.
     *
     * Si algo falla a mitad de camino, se devuelve el stock que ya se había descontado.
     */
    private Pedido guardarPedidoConDetalles(Pedido pedido, List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El pedido no tiene productos.");
        }

        List<DetallePedido> detalles = new ArrayList<>();
        // Productos cuyo stock ya se descontó (para poder devolverlo si algo falla)
        List<DetallePedido> descontados = new ArrayList<>();

        try {
            BigDecimal total = BigDecimal.ZERO;

            for (Map<String, Object> item : items) {
                Long productoId = Long.valueOf(item.get("productoId").toString());
                int cantidad    = Integer.parseInt(item.get("cantidad").toString());
                String talla    = item.get("talla") != null ? item.get("talla").toString() : null;
                String color    = item.get("color") != null ? item.get("color").toString() : null;

                if (cantidad <= 0) {
                    throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
                }

                Producto producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

                BigDecimal precioUnitario = producto.getPrecioFinal();
                if (precioUnitario == null) {
                    throw new IllegalStateException("Precio inválido para: " + producto.getNombre());
                }

                // Descuento atómico: solo resta si todavía hay stock suficiente.
                // Evita que dos compras al mismo tiempo dejen el stock en negativo.
                long modificados = mongoTemplate.updateFirst(
                    Query.query(Criteria.where("id").is(productoId).and("stock").gte(cantidad)),
                    new Update().inc("stock", -cantidad),
                    Producto.class).getModifiedCount();

                if (modificados == 0) {
                    throw new IllegalStateException("Stock insuficiente para: " + producto.getNombre());
                }

                DetallePedido detalle = DetallePedido.builder()
                    .productoId(producto.getId())
                    .nombreProducto(producto.getNombre())
                    .imagenUrl(producto.getImagenUrl())
                    .cantidad(cantidad)
                    .precioOriginal(producto.getPrecio())
                    .descuento(producto.getDescuento() != null ? producto.getDescuento() : 0)
                    .precioUnitario(precioUnitario)
                    .talla(talla)
                    .color(color)
                    .build();

                detalles.add(detalle);
                descontados.add(detalle);
                total = total.add(detalle.getSubtotal());
            }

            pedido.setDetalles(detalles);
            pedido.setTotal(total);
            return pedidoRepository.save(pedido);

        } catch (RuntimeException e) {
            // Compensación: devolver el stock de los productos ya descontados
            for (DetallePedido d : descontados) {
                mongoTemplate.updateFirst(
                    Query.query(Criteria.where("id").is(d.getProductoId())),
                    new Update().inc("stock", d.getCantidad()),
                    Producto.class);
            }
            throw e;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  CONSULTAS
    // ─────────────────────────────────────────────────────────────

    public List<Pedido> obtenerPorUsuario(Usuario usuario) {
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuario.getId());
    }

    public List<Pedido> obtenerPendientes() {
        return pedidoRepository.findByEstadoOrderByFechaPedidoDesc(Pedido.EstadoPedido.PENDIENTE);
    }

    public List<Pedido> obtenerCompletados() {
        return pedidoRepository.findByEstadoOrderByFechaPedidoDesc(Pedido.EstadoPedido.COMPLETADO);
    }

    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    public Pedido obtenerPorId(Long id) {
        return pedidoRepository.findById(id).orElse(null);
    }

    public void actualizarEstado(Long pedidoId, Pedido.EstadoPedido nuevoEstado) {
        pedidoRepository.findById(pedidoId).ifPresent(p -> {
            p.setEstado(nuevoEstado);
            pedidoRepository.save(p);
        });
    }

    public long totalPedidosPendientes() {
        return pedidoRepository.countByEstado(Pedido.EstadoPedido.PENDIENTE);
    }

    // ─────────────────────────────────────────────────────────────
    //  TOTALES DE VENTAS (agregaciones de MongoDB)
    // ─────────────────────────────────────────────────────────────

    /** Suma del total de todos los pedidos COMPLETADOS. */
    public BigDecimal totalVentas() {
        return sumarTotalCompletados(null);
    }

    /** Suma del total de los pedidos COMPLETADOS desde el día 1 del mes actual. */
    public BigDecimal ventasDelMes() {
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1)
            .withHour(0).withMinute(0).withSecond(0).withNano(0);
        return sumarTotalCompletados(inicioMes);
    }

    /**
     * Pipeline:  $match (estado = COMPLETADO [y fecha >= desde])  →  $group (suma de "total").
     * Equivale al SQL:  SELECT SUM(total) FROM pedidos WHERE estado = 'COMPLETADO' ...
     */
    private BigDecimal sumarTotalCompletados(LocalDateTime desde) {
        Criteria filtro = Criteria.where("estado").is(Pedido.EstadoPedido.COMPLETADO.name());
        if (desde != null) {
            filtro = filtro.and("fechaPedido")
                .gte(Date.from(desde.atZone(ZoneId.systemDefault()).toInstant()));
        }

        Aggregation agg = Aggregation.newAggregation(
            Aggregation.match(filtro),
            Aggregation.group().sum("total").as("suma")
        );

        AggregationResults<Document> resultado =
            mongoTemplate.aggregate(agg, Pedido.class, Document.class);

        Document doc = resultado.getUniqueMappedResult();
        if (doc == null) return BigDecimal.ZERO;

        Object suma = doc.get("suma");
        if (suma instanceof Decimal128 d) return d.bigDecimalValue();
        if (suma instanceof Number n)     return new BigDecimal(n.toString());
        return BigDecimal.ZERO;
    }
}
