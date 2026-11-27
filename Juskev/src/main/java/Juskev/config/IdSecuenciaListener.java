package Juskev.config;

import Juskev.model.Pedido;
import Juskev.model.Producto;
import Juskev.model.Resena;
import Juskev.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

/**
 * Se ejecuta justo ANTES de guardar un documento en MongoDB.
 * Si el documento es nuevo (id == null), le asigna el siguiente número de su secuencia.
 * Así mantenemos ids numéricos (1, 2, 3...) como en la versión con PostgreSQL,
 * y el front (HTML/JavaScript) no necesita cambios.
 */
@Component
@RequiredArgsConstructor
public class IdSecuenciaListener extends AbstractMongoEventListener<Object> {

    private final SecuenciaService secuencias;

    @Override
    public void onBeforeConvert(BeforeConvertEvent<Object> event) {
        Object doc = event.getSource();

        if (doc instanceof Usuario u && u.getId() == null) {
            u.setId(secuencias.siguiente("usuarios"));
        } else if (doc instanceof Producto p && p.getId() == null) {
            p.setId(secuencias.siguiente("productos"));
        } else if (doc instanceof Pedido p && p.getId() == null) {
            p.setId(secuencias.siguiente("pedidos"));
        } else if (doc instanceof Resena r && r.getId() == null) {
            r.setId(secuencias.siguiente("resenas"));
        }
    }
}
