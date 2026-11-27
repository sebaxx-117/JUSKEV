package Juskev.repository;

import Juskev.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PedidoRepository extends MongoRepository<Pedido, Long> {

    List<Pedido> findByUsuarioIdOrderByFechaPedidoDesc(Long usuarioId);

    List<Pedido> findByEstadoOrderByFechaPedidoDesc(Pedido.EstadoPedido estado);

    List<Pedido> findAllByOrderByFechaPedidoDesc();

    long countByEstado(Pedido.EstadoPedido estado);

    // Los totales de ventas se calculan con agregaciones ($match + $group + $sum)
    // en PedidoService, usando MongoTemplate.
}
