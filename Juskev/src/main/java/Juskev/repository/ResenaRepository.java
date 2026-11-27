package Juskev.repository;

import Juskev.model.Resena;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ResenaRepository extends MongoRepository<Resena, Long> {
    List<Resena> findByProductoIdOrderByFechaResenaDesc(Long productoId);
}
