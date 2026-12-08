package es.unirioja.proyecto.client;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.unirioja.proyecto.model.ValidadorUtf8;

public class ClienteDescargadorConcurrente {

	public static void main(String[] args) {
		String url = "http://localhost:8080/datos_ejemplo.xml";
		String carpetaDestino = "descargas";
		int numHilos = 4;

		if (args.length >= 1) {
			url = args[0];
		}
		if (args.length >= 2) {
			numHilos = Integer.parseInt(args[1]);
		}

		descargar(url, carpetaDestino, numHilos);
	}

	public static File descargar(String url, String carpetaDestino, int numHilos) {
		HttpURLConnection con = null;
		ExecutorService pool = null;

		try {
			long inicio = System.currentTimeMillis();

			URL u = URI.create(url).toURL();
			con = (HttpURLConnection) u.openConnection();
			con.setRequestMethod("HEAD");

			int codigo = con.getResponseCode();
			if (codigo != 200) {
				System.out.println("Error HTTP al consultar cabecera: " + codigo);
				return null;
			}

			long tamano = con.getContentLengthLong();
			con.disconnect();

			if (tamano <= 0) {
				System.out.println("No se ha podido obtener el tamaño del fichero.");
				return null;
			}

			if (numHilos > tamano) {
				numHilos = (int) tamano;
			}

			String pathUrl = u.getPath();
			String nombre = pathUrl.substring(pathUrl.lastIndexOf("/") + 1);
			if (nombre.isEmpty()) {
				nombre = "descarga.xml";
			}

			File carpeta = new File(carpetaDestino);
			if (!carpeta.exists()) {
				carpeta.mkdirs();
			}

			File ficheroDestino = new File(carpeta, nombre);
			try (RandomAccessFile raf = new RandomAccessFile(ficheroDestino, "rw")) {
				raf.setLength(tamano);
			}

			System.out.println("Descargando " + nombre + ", tamaño total: " + tamano + " bytes");

			long tamParte = tamano / numHilos;
			long resto = tamano % numHilos;

			CountDownLatch latch = new CountDownLatch(numHilos);
			pool = Executors.newFixedThreadPool(numHilos);

			for (int i = 0; i < numHilos; i++) {
				long byteInicial = tamParte * i;
				long byteFinal;
				if (i == numHilos - 1) {
					byteFinal = (tamParte * (i + 1)) + resto - 1;
				} else {
					byteFinal = (tamParte * (i + 1)) - 1;
				}
				TareaDescargaFragmento tarea = new TareaDescargaFragmento(url, ficheroDestino, latch, byteInicial, byteFinal);
				pool.execute(tarea);
			}

			latch.await();
			long tiempo = System.currentTimeMillis() - inicio;

			System.out.println("Descarga finalizada en " + tiempo + " ms -> " + ficheroDestino.getPath());
			System.out.println("Validación UTF-8: " + ValidadorUtf8.esUtf8Valido(ficheroDestino));

			return ficheroDestino;
		} catch (IOException | InterruptedException ex) {
			ex.printStackTrace();
			return null;
		} finally {
			if (con != null) {
				con.disconnect();
			}
			if (pool != null) {
				pool.shutdown();
			}
		}
	}

}
