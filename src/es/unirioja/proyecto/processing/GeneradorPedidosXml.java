package es.unirioja.proyecto.processing;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;

public class GeneradorPedidosXml {

    private static final File DIRECTORIO_DESTINO = new File("resources/public_html");
    private static final int NUM_FICHEROS = 50;
    private static final int LINEAS_POR_PEDIDO = 500;

    private static final String[] CLIENTES = {
        "Distribuciones Rioja Norte S.L.",
        "Logística Ebro Express S.A.",
        "Suministros Industriales Logroño",
        "Tecnología Ibérica Avanzada",
        "Comercial del Valle S.L."
    };

    private static final String[] ARTICULOS = {
        "SRV-RACK-2U", "SW-GIGABIT-24P", "SAI-ONLINE-1500VA",
        "CABLE-CAT6A-100M", "SSD-NVME-2TB", "ROUTER-VPN-PRO",
        "MONITOR-4K-27", "TECLADO-MEC-ES", "LIC-SO-SERVER"
    };

    public static void main(String[] args) {
        if (!DIRECTORIO_DESTINO.exists()) {
            DIRECTORIO_DESTINO.mkdirs();
        }

        Random random = new Random(42);
        double importeGlobalEsperado = 0.0;
        long inicio = System.currentTimeMillis();

        for (int i = 1; i <= NUM_FICHEROS; i++) {
            String nombreFichero = String.format("pedido_%03d.xml", i);
            File fichero = new File(DIRECTORIO_DESTINO, nombreFichero);

            try {
                importeGlobalEsperado += generarPedido(fichero, i, random);
            } catch (IOException e) {
                System.err.println("Error generando " + nombreFichero + ": " + e.getMessage());
            }
        }

        long duracion = System.currentTimeMillis() - inicio;
        System.out.println("Generados " + NUM_FICHEROS + " ficheros XML (" + LINEAS_POR_PEDIDO + " líneas/fichero) en " + duracion + " ms.");
        System.out.println("Carpeta: " + DIRECTORIO_DESTINO.getAbsolutePath());
        System.out.printf(Locale.US, "Importe total esperado (solo de estos %d pedidos): %.2f EUR%n", NUM_FICHEROS, importeGlobalEsperado);
    }

    private static double generarPedido(File fichero, int numeroPedido, Random random) throws IOException {
        double sumaPedido = 0.0;
        String cliente = CLIENTES[random.nextInt(CLIENTES.length)];
        String codigoCliente = String.format("CLI-%04d", numeroPedido);
        int dia = 1 + random.nextInt(20);

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fichero), StandardCharsets.UTF_8))) {

            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<?xml-stylesheet type=\"text/css\" href=\"estilo.css\"?>\n");
            bw.write("<pedido>\n");
            bw.write("    <cabecera>\n");
            bw.write("        <cliente codigo=\"" + codigoCliente + "\">" + cliente + "</cliente>\n");
            bw.write(String.format("        <fechaPedido>%02d-11-2026</fechaPedido>\n", dia));

            if (random.nextInt(4) != 0) {
                bw.write(String.format("        <fechaRequerida>%02d-11-2026</fechaRequerida>\n", dia + 5));
            }

            bw.write("    </cabecera>\n");
            bw.write("    <lineas>\n");

            for (int j = 0; j < LINEAS_POR_PEDIDO; j++) {
                String articulo = ARTICULOS[random.nextInt(ARTICULOS.length)];
                double precio = Math.round((15.0 + random.nextDouble() * 985.0) * 100.0) / 100.0;
                boolean omitirCantidad = (random.nextInt(5) == 0); 
                int cantidad = omitirCantidad ? 1 : (1 + random.nextInt(10));

                sumaPedido += (cantidad * precio);

                bw.write("        <linea>\n");
                bw.write("            <codigoArticulo>" + articulo + "</codigoArticulo>\n");
                if (!omitirCantidad) {
                    bw.write("            <cantidad>" + cantidad + "</cantidad>\n");
                }
                bw.write(String.format(Locale.US, "            <precio moneda=\"EUR\">%.2f</precio>\n", precio));
                bw.write("        </linea>\n");
            }

            bw.write("    </lineas>\n");
            bw.write("</pedido>\n");
        }

        return sumaPedido;
    }
}