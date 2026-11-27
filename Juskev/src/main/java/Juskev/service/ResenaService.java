package Juskev.service;

import Juskev.model.Resena;
import Juskev.repository.ProductoRepository;
import Juskev.repository.ResenaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final ProductoRepository productoRepository;

    public List<Resena> obtenerPorProducto(Long productoId) {
        // Verifica que el producto exista (lanza error si no)
        productoRepository.findById(productoId).orElseThrow();
        return resenaRepository.findByProductoIdOrderByFechaResenaDesc(productoId);
    }

    /** Promedio de estrellas del producto (null si todavía no tiene reseñas). */
    public Double promedioEstrellas(Long productoId) {
        return obtenerPorProducto(productoId).stream()
            .mapToInt(Resena::getEstrellas)
            .average()
            .stream().boxed().findFirst().orElse(null);
    }

    public Resena guardar(Long productoId, String nombreAutor,
                          Integer estrellas, String comentario) {
        productoRepository.findById(productoId).orElseThrow();
        Resena r = new Resena();
        r.setProductoId(productoId);
        r.setNombreAutor(nombreAutor);
        r.setEstrellas(estrellas);
        r.setComentario(comentario);
        r.setFechaResena(LocalDateTime.now());
        return resenaRepository.save(r);
    }
}
