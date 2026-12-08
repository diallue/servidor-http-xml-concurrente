package es.unirioja.proyecto.processing;

import java.io.File;
import java.util.concurrent.Callable;

import es.unirioja.proyecto.model.JaxbUtil;

public class TareaProcesarJaxb implements Callable<Double> {

    private final File ficheroXml;

    public TareaProcesarJaxb(File ficheroXml) {
        this.ficheroXml = ficheroXml;
    }

    @Override
    public Double call() {
        return JaxbUtil.calcularTotalPedido(ficheroXml);
    }
}