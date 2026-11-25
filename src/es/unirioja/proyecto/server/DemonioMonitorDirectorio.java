package es.unirioja.proyecto.server;

import java.io.File;
import java.util.Date;
import java.util.TimerTask;

public class DemonioMonitorDirectorio extends TimerTask {

    private final File directorio;
    private long ultimaModificacion;
    private int ultimoConteoXml;

    public DemonioMonitorDirectorio(File directorio) {
        this.directorio = directorio;
        this.ultimaModificacion = 0L;
        this.ultimoConteoXml = -1;
    }

    @Override
    public void run() {
        if (!directorio.exists() || !directorio.isDirectory()) {
            return;
        }

        long fechaActual = directorio.lastModified();
        File[] archivos = directorio.listFiles();
        int conteoXml = 0;

        if (archivos != null) {
            for (File f : archivos) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".xml")) {
                    conteoXml++;
                }
            }
        }

        if (fechaActual != ultimaModificacion || conteoXml != ultimoConteoXml) {
            ultimaModificacion = fechaActual;
            ultimoConteoXml = conteoXml;

            System.out.println("\n[MONITOR DIRECTORIO - " + new Date(fechaActual) + "]");
            System.out.println("Ficheros XML detectados para procesamiento: " + conteoXml);

            if (archivos != null) {
                for (File f : archivos) {
                    String tipo = f.isDirectory() ? "<DIR>" : (f.length() + " bytes");
                    System.out.printf("   %-25s %-15s %s%n", f.getName(), tipo, new Date(f.lastModified()));
                }
            }

            System.out.println("Espacio libre en disco: " + directorio.getFreeSpace() + " bytes");
            System.out.println("------------------------------------------------------------------");
        }
    }

}