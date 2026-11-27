package Juskev.service;

import Juskev.model.Producto;
import Juskev.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ImagenStorageService storageService;
    private final MongoTemplate mongoTemplate;

    public List<Producto> obtenerProductosActivos() {
        return productoRepository.findByActivoTrueAndStockGreaterThan(0);
    }

    public List<Producto> obtenerTodosParaAdmin() {
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id).orElse(null);
    }

    public List<Producto> obtenerParaCarrusel() {
        return productoRepository.findByEnCarruselTrueAndActivoTrue();
    }

    public List<Producto> obtenerEnOferta() {
        return productoRepository.findByEnOfertaTrueAndActivoTrueAndStockGreaterThan(0);
    }

    /**
     * Búsqueda del catálogo con filtros opcionales (nombre, categoría, rango de precio, talla).
     * Se arma una consulta dinámica: cada filtro que llega se agrega como condición.
     * Siempre se muestran solo productos activos y con stock.
     */
    public List<Producto> buscarConFiltros(String nombre, String categoriaStr,
            BigDecimal precioMin, BigDecimal precioMax, String talla) {

        List<Criteria> condiciones = new ArrayList<>();
        condiciones.add(Criteria.where("activo").is(true));
        condiciones.add(Criteria.where("stock").gt(0));

        // Nombre: contiene el texto, sin distinguir mayúsculas (equivale a LIKE '%texto%')
        if (nombre != null && !nombre.isBlank()) {
            condiciones.add(Criteria.where("nombre")
                .regex(Pattern.compile(Pattern.quote(nombre.trim()), Pattern.CASE_INSENSITIVE)));
        }

        // Categoría: se guarda como texto del enum (ropa, accesorios, calzado, pantalones)
        if (categoriaStr != null && !categoriaStr.isBlank()) {
            condiciones.add(Criteria.where("categoria").is(categoriaStr.trim()));
        }

        // Rango de precio
        if (precioMin != null || precioMax != null) {
            Criteria precio = Criteria.where("precio");
            if (precioMin != null) precio = precio.gte(precioMin);
            if (precioMax != null) precio = precio.lte(precioMax);
            condiciones.add(precio);
        }

        // Talla: las tallas se guardan como "S,M,L"; se busca la talla completa entre comas
        if (talla != null && !talla.isBlank()) {
            String patron = "(^|,)\\s*" + Pattern.quote(talla.trim()) + "\\s*(,|$)";
            condiciones.add(Criteria.where("tallas")
                .regex(Pattern.compile(patron, Pattern.CASE_INSENSITIVE)));
        }

        Query query = new Query(new Criteria().andOperator(condiciones.toArray(new Criteria[0])))
            .with(Sort.by(Sort.Direction.DESC, "fechaCreacion"));

        return mongoTemplate.find(query, Producto.class);
    }

    public Producto guardar(Producto producto, MultipartFile imagen,
                             List<MultipartFile> imagenesNuevas) throws IOException {

        // ── Imagen principal ──
        if (imagen != null && !imagen.isEmpty()) {
            producto.setImagenUrl(storageService.subirImagen(imagen));
        } else if (producto.getId() != null && (producto.getImagenUrl() == null || producto.getImagenUrl().isBlank())) {
            Producto existing = productoRepository.findById(producto.getId()).orElse(null);
            if (existing != null) producto.setImagenUrl(existing.getImagenUrl());
        }

        // ── Imágenes extra ──
        if (imagenesNuevas != null) {
            List<String> urls = new java.util.ArrayList<>();
            if (producto.getImagenesExtra() != null && !producto.getImagenesExtra().isBlank()) {
                java.util.Arrays.stream(producto.getImagenesExtra().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).forEach(urls::add);
            }
            for (MultipartFile f : imagenesNuevas) {
                if (f != null && !f.isEmpty()) urls.add(storageService.subirImagen(f));
            }
            if (!urls.isEmpty()) producto.setImagenesExtra(String.join(",", urls));
        }

        if (producto.getDescuento() != null && producto.getDescuento() > 0) {
            producto.setPrecioOriginal(producto.getPrecio());
            producto.setEnOferta(true);
            if (producto.getBadge() == null || producto.getBadge().isBlank()) producto.setBadge("Sale");
        }

        return productoRepository.save(producto);
    }

    public Producto guardar(Producto producto, MultipartFile imagen) throws IOException {
        return guardar(producto, imagen, null);
    }

    public void eliminar(Long id) {
        productoRepository.findById(id).ifPresent(p -> {
            p.setActivo(false);
            productoRepository.save(p);
        });
    }

    public void actualizarStock(Long id, int nuevoStock) {
        productoRepository.findById(id).ifPresent(p -> {
            p.setStock(Math.max(0, nuevoStock));
            productoRepository.save(p);
        });
    }

    public List<Producto> obtenerConStockBajo() {
        return productoRepository.findProductosConStockBajo();
    }

    public List<Producto> obtenerSinStock() {
        return productoRepository.findProductosSinStock();
    }

    public long totalProductosActivos() {
        return productoRepository.countByActivoTrueAndStockGreaterThan(0);
    }
}
