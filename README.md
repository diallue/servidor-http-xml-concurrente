# Sistema distribuido de gestión de pedidos XML y análisis de rendimiento concurrente

Autores: Gabriel Codrin Nazar Buciu y Diego Allue Vicente.

En este trabajo hemos hecho una aplicación cliente-servidor para gestionar y auditar pedidos guardados en ficheros XML, utilizando lo visto en la asignatura, es decir, el JDK junto con los JARs de JAXB.

## Requisitos y dependencias

El proyecto está preparado para importarse directamente en Eclipse como proyecto Java existente. Como estamos usando Java 22 y JAXB se quitó del JDK a partir de Java 11, en la carpeta `lib/` se incluyen los JARs oficiales de JAXB 2.3.9 para poder usar `javax.xml.bind` sin otras librerías externas.

## Cómo ejecutar el proyecto en Eclipse

Todas las ejecuciones hay que lanzarlas desde el propio proyecto para que encuentren la carpeta `resources/public_html`.

1. Opcional: ejecutar `es.unirioja.proyecto.processing.GeneradorPedidosXml` una vez si se quieren generar 50 pedidos XML de prueba dentro de `resources/public_html`.
2. Arrancar el servidor ejecutando `es.unirioja.proyecto.server.ServidorMain` y elegir en la consola el modo 1 (multihilo) o el modo 2 (secuencial).
3. Arrancar el cliente ejecutando `es.unirioja.proyecto.client.VentanaCliente`. También se puede abrir la consola web del servidor en `http://localhost:8080/index.html` o ver un pedido con CSS en `http://localhost:8080/datos_ejemplo.xml`.

## Uso básico

En la ventana del cliente hay tres pestañas:

1. Gestión de pedidos: muestra los ficheros XML que hay en el servidor, deja ver sus líneas y el importe total al pinchar en cualquiera, crear un pedido nuevo y subirlo al servidor con el botón Nuevo, o borrar el seleccionado con Eliminar.
2. Facturas y descargas: permite marcar con casillas uno, varios o todos los pedidos, elegir una carpeta destino y usar todos los núcleos del procesador para guardar los XML en local o generar una factura en HTML que se puede abrir en el navegador.
3. Benchmark: lanza las pruebas de estrés HTTP contra el servidor y la comparativa local entre DOM, JAXB y serialización binaria, guarda los tiempos en CSV dentro de la carpeta `resultados/` y enseña la tabla y la gráfica en la propia ventana.
