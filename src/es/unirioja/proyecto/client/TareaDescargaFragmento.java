package es.unirioja.proyecto.client;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.concurrent.CountDownLatch;

public class TareaDescargaFragmento implements Runnable {

	private String url;
	private File ficheroDestino;
	private CountDownLatch latch;
	private long byteInicial;
	private long byteFinal;

	public TareaDescargaFragmento(String url, File ficheroDestino, CountDownLatch latch, long byteInicial, long byteFinal) {
		this.url = url;
		this.ficheroDestino = ficheroDestino;
		this.latch = latch;
		this.byteInicial = byteInicial;
		this.byteFinal = byteFinal;
	}

	@Override
	public void run() {
		HttpURLConnection con = null;
		try {
			URL u = URI.create(url).toURL();
			con = (HttpURLConnection) u.openConnection();
			con.setRequestMethod("GET");
			con.setRequestProperty("Range", "bytes=" + byteInicial + "-" + byteFinal);

			int codigo = con.getResponseCode();
			System.out.println("Tramo [" + byteInicial + "-" + byteFinal + "] -> HTTP " + codigo);

			try (DataInputStream dis = new DataInputStream(con.getInputStream());
					RandomAccessFile raf = new RandomAccessFile(ficheroDestino, "rw")) {
				raf.seek(byteInicial);

				byte[] buffer = new byte[2048];
				long tamano = byteFinal - byteInicial + 1;
				long bloques = tamano / 2048;
				int resto = (int) (tamano % 2048);

				for (int i = 0; i < bloques; i++) {
					dis.readFully(buffer, 0, 2048);
					raf.write(buffer, 0, 2048);
				}
				if (resto > 0) {
					dis.readFully(buffer, 0, resto);
					raf.write(buffer, 0, resto);
				}
			}
		} catch (IOException ex) {
			ex.printStackTrace();
		} finally {
			if (con != null) {
				con.disconnect();
			}
			latch.countDown();
		}
	}

}
