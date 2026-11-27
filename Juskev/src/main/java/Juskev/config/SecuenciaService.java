package Juskev.config;

import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

/**
 * Entrega el siguiente número de una secuencia (1, 2, 3, ...).
 *
 * Usa findAndModify con $inc, que en MongoDB es una operación ATÓMICA:
 * aunque dos usuarios pidan un id al mismo tiempo, nunca reciben el mismo número.
 * Si el contador no existe todavía, upsert lo crea.
 */
@Service
@RequiredArgsConstructor
public class SecuenciaService {

    private final MongoOperations mongo;

    public long siguiente(String nombre) {
        Contador c = mongo.findAndModify(
            Query.query(Criteria.where("_id").is(nombre)),
            new Update().inc("valor", 1),
            FindAndModifyOptions.options().returnNew(true).upsert(true),
            Contador.class);
        return c.getValor();
    }
}
