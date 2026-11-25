package es.unirioja.proyecto.processing;

import java.io.File;
import java.util.concurrent.Callable;

public class TareaProcesarJaxb implements Callable<Double> {

    private final File ficheroXml;

    public TareaProcesarJaxb(File ficheroXml) {
        this.ficheroXml = ficheroXml;
    }

    @Override
    public Double call() {
        // NOTA PARA INTEGRACIÓN CON ALUMNO B:
        // Cuando el Alumno B suba las clases JAXB (Pedido, LineaPedido y JaxbUtil),
        // se sustituye esta llamada por: return JaxbUtil.calcularTotalPedido(ficheroXml);
        return new TareaProcesarDom(ficheroXml).call();
    }
}