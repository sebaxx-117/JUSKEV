package Juskev.repository;

import Juskev.model.Producto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ProductoRepository extends MongoRepository<Producto, Long> {

    List<Producto> findByActivoTrueAndStockGreaterThan(int stock);

    List<Producto> findByCategoriaAndActivoTrueAndStockGreaterThan(
        Producto.Categoria categoria, int stock);

    List<Producto> findByEnCarruselTrueAndActivoTrue();

    List<Producto> findByEnOfertaTrueAndActivoTrueAndStockGreaterThan(int stock);

    long countByActivoTrueAndStockGreaterThan(int stock);

    // Productos activos con poco stock (entre 1 y 5 unidades)
    @Query("{ 'activo': true, 'stock': { $gt: 0, $lte: 5 } }")
    List<Producto> findProductosConStockBajo();

    // Productos activos agotados
    @Query("{ 'activo': true, 'stock': 0 }")
    List<Producto> findProductosSinStock();

    // La búsqueda con filtros (nombre, categoría, precio, talla) está en
    // ProductoService.buscarConFiltros, porque se arma dinámicamente con MongoTemplate.
}
