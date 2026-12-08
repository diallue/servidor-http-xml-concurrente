package es.unirioja.proyecto.benchmark;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.List;
import java.util.Locale;

public class ExportadorCsv {

	public static class RegistroResultado {

		private String prueba;
		private int hilos;
		private int muestras;
		private long minMs;
		private long maxMs;
		private double mediaMs;

		public RegistroResultado(String prueba, int hilos, int muestras, long minMs, long maxMs, double mediaMs) {
			this.prueba = prueba;
			this.hilos = hilos;
			this.muestras = muestras;
			this.minMs = minMs;
			this.maxMs = maxMs;
			this.mediaMs = mediaMs;
		}

		public String getPrueba() {
			return prueba;
		}

		public int getHilos() {
			return hilos;
		}

		public int getMuestras() {
			return muestras;
		}

		public long getMinMs() {
			return minMs;
		}

		public long getMaxMs() {
			return maxMs;
		}

		public double getMediaMs() {
			return mediaMs;
		}

	}

	public static void exportar(File fichero, List<RegistroResultado> resultados) {
		File carpeta = fichero.getParentFile();
		if (carpeta != null && !carpeta.exists()) {
			carpeta.mkdirs();
		}

		try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fichero), "UTF-8"))) {
			bw.write("prueba,hilos,muestras,min_ms,max_ms,media_ms\r\n");

			for (RegistroResultado r : resultados) {
				String linea = String.format(Locale.US, "%s,%d,%d,%d,%d,%.2f\r\n",
						r.getPrueba(),
						r.getHilos(),
						r.getMuestras(),
						r.getMinMs(),
						r.getMaxMs(),
						r.getMediaMs());
				bw.write(linea);
			}

			bw.flush();
			System.out.println("CSV exportado correctamente en: " + fichero.getPath());
		} catch (IOException ex) {
			ex.printStackTrace();
		}
	}

}
