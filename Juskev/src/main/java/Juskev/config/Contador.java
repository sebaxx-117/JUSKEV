package Juskev.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Colección "contadores": guarda el último id usado por cada colección.
 * Ejemplo de documento: { _id: "productos", valor: 12 }
 *
 * MongoDB no tiene autoincremento como SQL, así que se simula con este contador.
 */
@Document(collection = "contadores")
@Getter @Setter @NoArgsConstructor
public class Contador {

    @Id
    private String id;   // nombre de la colección (productos, pedidos, ...)

    private long valor;  // último número entregado
}
