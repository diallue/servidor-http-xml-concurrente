package es.unirioja.proyecto.processing;

import java.io.File;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class MotorProcesamientoXml {

    private final File directorioDatos;

    public MotorProcesamientoXml(File directorioDatos) {
        this.directorioDatos = directorioDatos;
    }

    public String ejecutarAuditoria(String modo) {
        long tInicio = System.currentTimeMillis();

        File[] todos = directorioDatos.listFiles();
        List<File> archivosXml = new ArrayList<File>();
        if (todos != null) {
            for (File f : todos) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".xml")) {
                    archivosXml.add(f);
                }
            }
        }

        int numCores = "SECUENCIAL".equalsIgnoreCase(modo) ? 1 : Runtime.getRuntime().availableProcessors();
        ExecutorService pool = Executors.newFixedThreadPool(numCores);
        List<Callable<Double>> tareas = new ArrayList<Callable<Double>>();

        for (File archivo : archivosXml) {
            if ("JAXB".equalsIgnoreCase(modo)) {
                tareas.add(new TareaProcesarJaxb(archivo));
            } else {
                tareas.add(new TareaProcesarDom(archivo));
            }
        }

        double importeTotal = 0.0;
        int ficherosProcesados = 0;

        try {
            List<Future<Double>> resultados = pool.invokeAll(tareas);
            for (Future<Double> fut : resultados) {
                importeTotal += fut.get();
                ficherosProcesados++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.shutdown();
        }

        long tTotal = System.currentTimeMillis() - tInicio;
        return construirXmlInformeDom(modo, numCores, ficherosProcesados, importeTotal, tTotal);
    }

    private String construirXmlInformeDom(String modo, int nucleos, int ficheros, double total, long tiempoMs) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.newDocument();

            Element raiz = doc.createElement("informeAuditoria");
            raiz.setAttribute("modo", modo);
            raiz.setAttribute("nucleosUsados", String.valueOf(nucleos));

            Element elemFicheros = doc.createElement("ficherosProcesados");
            elemFicheros.setTextContent(String.valueOf(ficheros));
            raiz.appendChild(elemFicheros);

            Element elemImporte = doc.createElement("importeTotalFacturado");
            elemImporte.setAttribute("moneda", "EUR");
            elemImporte.setTextContent(String.format("%.2f", total));
            raiz.appendChild(elemImporte);

            Element elemTiempo = doc.createElement("tiempoEjecucionMs");
            elemTiempo.setTextContent(String.valueOf(tiempoMs));
            raiz.appendChild(elemTiempo);

            doc.appendChild(raiz);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

            StringWriter sw = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(sw));
            return sw.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><error>Fallo al generar informe</error>";
        }
    }
}