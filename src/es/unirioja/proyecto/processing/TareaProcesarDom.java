package es.unirioja.proyecto.processing;

import java.io.File;
import java.util.concurrent.Callable;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class TareaProcesarDom implements Callable<Double> {

    private final File ficheroXml;

    public TareaProcesarDom(File ficheroXml) {
        this.ficheroXml = ficheroXml;
    }

    @Override
    public Double call() {
        double sumaPedido = 0.0;
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(ficheroXml);

            NodeList lineas = doc.getElementsByTagName("linea");
            for (int i = 0; i < lineas.getLength(); i++) {
                Element linea = (Element) lineas.item(i);

                int cantidad = 1;
                NodeList nodosCantidad = linea.getElementsByTagName("cantidad");
                if (nodosCantidad.getLength() > 0) {
                    String cantTexto = nodosCantidad.item(0).getTextContent().trim();
                    if (!cantTexto.isEmpty()) {
                        cantidad = Integer.parseInt(cantTexto);
                    }
                }

                NodeList nodosPrecio = linea.getElementsByTagName("precio");
                if (nodosPrecio.getLength() > 0) {
                    String precioTexto = nodosPrecio.item(0).getTextContent().trim().replace(',', '.');
                    double precio = Double.parseDouble(precioTexto);
                    sumaPedido += (cantidad * precio);
                }
            }
        } catch (Exception e) {
            System.err.println("Error procesando con DOM el fichero " + ficheroXml.getName() + ": " + e.getMessage());
        }
        return sumaPedido;
    }
}