package es.unirioja.proyecto.benchmark;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;

public class HiloSimuladorCliente implements Callable<Long> {

	private String url;
	private CyclicBarrier barrera;

	public HiloSimuladorCliente(String url, CyclicBarrier barrera) {
		this.url = url;
		this.barrera = barrera;
	}

	@Override
	public Long call() {
		HttpURLConnection con = null;
		try {
			barrera.await();

			long inicio = System.currentTimeMillis();

			URL u = URI.create(url).toURL();
			con = (HttpURLConnection) u.openConnection();
			con.setRequestMethod("GET");
			con.setConnectTimeout(10000);
			con.setReadTimeout(30000);

			int codigo = con.getResponseCode();
			if (codigo != 200) {
				return -1L;
			}

			try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"))) {
				while (br.readLine() != null) {
				}
			}

			return System.currentTimeMillis() - inicio;
		} catch (InterruptedException | BrokenBarrierException | IOException ex) {
			ex.printStackTrace();
			return -1L;
		} finally {
			if (con != null) {
				con.disconnect();
			}
		}
	}

}
