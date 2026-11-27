# JUSKEV Store — versión MongoDB (local)

## Cómo correrlo
1. Ten MongoDB Community Server corriendo en tu computador (puerto 27017).
2. Abre esta carpeta (`Juskev`, la que tiene el `pom.xml`) en VS Code.
3. En la terminal de VS Code:
       .\mvnw.cmd spring-boot:run
4. Abre http://localhost:8080
5. Admin: /auth/login  →  admin@juskev.com / Admin2026#   (se crea solo al primer arranque)

No hace falta ninguna variable de entorno. Si no existe, la base `juskev` se crea sola.

## Qué cambió respecto a la versión PostgreSQL
- Base de datos: PostgreSQL (Supabase) -> MongoDB local, base `juskev`.
- Colecciones: usuarios, productos, pedidos, resenas, contadores.
- DetallePedido ya no es tabla: va embebido dentro de cada pedido (lista "detalles"),
  con el nombre, imagen y precios del producto copiados al momento de la compra.
- Los ids siguen siendo numéricos (1, 2, 3...). Se generan con la colección `contadores`
  (ver config/SecuenciaService y config/IdSecuenciaListener). Por eso el HTML/JS casi no cambió.
- Stock: se descuenta con una actualización atómica ($inc con condición stock >= cantidad).
- Totales de ventas del dashboard: agregaciones ($match + $group + $sum) en PedidoService.
- Filtros del catálogo: consulta dinámica con MongoTemplate en ProductoService.buscarConFiltros.
- Imágenes: se guardan en la carpeta local app.upload.dir (por defecto ~/juskev-uploads/productos)
  en vez de Supabase Storage.
- Correos: se guardan en minúsculas y sin espacios; el login los normaliza igual.
- Login fallido: ahora deja el motivo en la consola.
- La venta física ahora también valida el stock (antes dejaba el stock en 0 sin avisar).
