package es.unirioja.proyecto.benchmark;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import es.unirioja.proyecto.benchmark.ExportadorCsv.RegistroResultado;
import es.unirioja.proyecto.model.JaxbUtil;
import es.unirioja.proyecto.model.Pedido;
import es.unirioja.proyecto.processing.TareaProcesarDom;
import es.unirioja.proyecto.processing.TareaProcesarJaxb;

public class SuiteEstresMain {

	private static final String BASE_URL = "http://localhost:8080/auditar?modo=";
	private static final File DIRECTORIO_XML = new File("resources/public_html");
	private static final File DIRECTORIO_RESULTADOS = new File("resultados");
	private static final int REPETICIONES_LOCAL = 5;

	public static void main(String[] args) {
		Scanner s = new Scanner(System.in);
		System.out.println("1. Prueba de estrés HTTP contra el servidor");
		System.out.println("2. Comparativa local de parseo");
		System.out.println("3. Ejecutar ambas pruebas");
		int n = Integer.parseInt(s.nextLine());

		switch (n) {
		case 1:
			ejecutarPruebasHttp();
			break;
		case 2:
			ejecutarComparativaLocal();
			break;
		case 3:
			ejecutarPruebasHttp();
			System.out.println();
			ejecutarComparativaLocal();
			break;
		}

		s.close();
	}

	public static List<RegistroResultado> ejecutarPruebasHttp() {
		System.out.println("\nPrueba de estrés HTTP");
		int[] oleadas = { 1, 5, 10 };
		String[] modos = { "DOM", "JAXB", "SECUENCIAL" };
		List<RegistroResultado> resultados = new ArrayList<RegistroResultado>();

		for (String modo : modos) {
			for (int numClientes : oleadas) {
				RegistroResultado r = ejecutarOleadaHttp(modo, numClientes);
				resultados.add(r);
			}
		}

		ExportadorCsv.exportar(new File(DIRECTORIO_RESULTADOS, "estres_http.csv"), resultados);
		return resultados;
	}

	private static RegistroResultado ejecutarOleadaHttp(String modo, int numClientes) {
		String url = BASE_URL + modo;
		CyclicBarrier barrera = new CyclicBarrier(numClientes);
		ExecutorService pool = Executors.newFixedThreadPool(numClientes);
		List<Future<Long>> futuros = new ArrayList<Future<Long>>();

		for (int i = 0; i < numClientes; i++) {
			HiloSimuladorCliente hilo = new HiloSimuladorCliente(url, barrera);
			futuros.add(pool.submit(hilo));
		}

		long min = Long.MAX_VALUE;
		long max = 0;
		long suma = 0;
		int exitos = 0;

		for (Future<Long> f : futuros) {
			try {
				long t = f.get();
				if (t >= 0) {
					if (t < min) {
						min = t;
					}
					if (t > max) {
						max = t;
					}
					suma += t;
					exitos++;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		pool.shutdown();

		if (exitos == 0) {
			min = 0;
		}
		double media = (exitos > 0) ? ((double) suma / exitos) : 0.0;

		System.out.printf(Locale.US, "HTTP %-10s | %2d clientes | OK: %2d/%2d | min: %4d ms | max: %4d ms | media: %6.2f ms%n",
				modo, numClientes, exitos, numClientes, min, max, media);

		return new RegistroResultado("HTTP_" + modo, numClientes, exitos, min, max, media);
	}

	public static List<RegistroResultado> ejecutarComparativaLocal() {
		System.out.println("\nComparativa local: DOM vs JAXB vs Binario");
		List<File> ficherosXml = listarXml(DIRECTORIO_XML);
		if (ficherosXml.isEmpty()) {
			System.out.println("No hay ficheros XML en " + DIRECTORIO_XML.getPath());
			return new ArrayList<RegistroResultado>();
		}
		if (ficherosXml.size() <= 1) {
			System.out.println("Aviso: solo hay " + ficherosXml.size() + " XML en " + DIRECTORIO_XML.getPath()
					+ ". Ejecuta GeneradorPedidosXml para obtener tiempos más representativos.");
		}

		File carpetaBin = new File(DIRECTORIO_RESULTADOS, "binarios");
		if (!carpetaBin.exists()) {
			carpetaBin.mkdirs();
		}

		List<File> ficherosBin = generarBinarios(ficherosXml, carpetaBin);
		int nucleos = Runtime.getRuntime().availableProcessors();
		System.out.println("Ficheros analizados: " + ficherosXml.size() + " | Núcleos disponibles: " + nucleos);

		medirLoteLocal("DOM", ficherosXml, 1);

		List<RegistroResultado> resultados = new ArrayList<RegistroResultado>();
		resultados.add(medirEstrategiaLocal("DOM_SECUENCIAL", "DOM", ficherosXml, 1));
		resultados.add(medirEstrategiaLocal("DOM_MULTINUCLEO", "DOM", ficherosXml, nucleos));
		resultados.add(medirEstrategiaLocal("JAXB_SECUENCIAL", "JAXB", ficherosXml, 1));
		resultados.add(medirEstrategiaLocal("JAXB_MULTINUCLEO", "JAXB", ficherosXml, nucleos));
		resultados.add(medirEstrategiaLocal("BINARIO_SECUENCIAL", "BINARIO", ficherosBin, 1));
		resultados.add(medirEstrategiaLocal("BINARIO_MULTINUCLEO", "BINARIO", ficherosBin, nucleos));

		ExportadorCsv.exportar(new File(DIRECTORIO_RESULTADOS, "comparativa_parseo.csv"), resultados);
		return resultados;
	}

	private static List<File> listarXml(File directorio) {
		List<File> lista = new ArrayList<File>();
		File[] todos = directorio.listFiles();
		if (todos != null) {
			for (File f : todos) {
				if (f.isFile() && f.getName().toLowerCase().endsWith(".xml")) {
					lista.add(f);
				}
			}
		}
		return lista;
	}

	private static List<File> generarBinarios(List<File> ficherosXml, File carpetaBin) {
		List<File> ficherosBin = new ArrayList<File>();
		for (File xml : ficherosXml) {
			try {
				Pedido p = JaxbUtil.leerXml(xml);
				String nombreBin = xml.getName().replace(".xml", ".bin");
				File bin = new File(carpetaBin, nombreBin);
				JaxbUtil.guardarBinario(p, bin);
				ficherosBin.add(bin);
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
		return ficherosBin;
	}

	private static RegistroResultado medirEstrategiaLocal(String nombrePrueba, String tipo, List<File> ficheros, int numHilos) {
		long min = Long.MAX_VALUE;
		long max = 0;
		long suma = 0;

		for (int r = 0; r < REPETICIONES_LOCAL; r++) {
			long t = medirLoteLocal(tipo, ficheros, numHilos);
			if (t < min) {
				min = t;
			}
			if (t > max) {
				max = t;
			}
			suma += t;
		}

		double media = (double) suma / REPETICIONES_LOCAL;
		System.out.printf(Locale.US, "%-20s | %2d hilos | %d reps | min: %4d ms | max: %4d ms | media: %6.2f ms%n",
				nombrePrueba, numHilos, REPETICIONES_LOCAL, min, max, media);

		return new RegistroResultado(nombrePrueba, numHilos, REPETICIONES_LOCAL, min, max, media);
	}

	private static long medirLoteLocal(String tipo, List<File> ficheros, int numHilos) {
		long inicio = System.currentTimeMillis();
		ExecutorService pool = Executors.newFixedThreadPool(numHilos);
		List<Callable<Double>> tareas = new ArrayList<Callable<Double>>();

		for (final File f : ficheros) {
			if (tipo.equals("DOM")) {
				tareas.add(new TareaProcesarDom(f));
			} else if (tipo.equals("JAXB")) {
				tareas.add(new TareaProcesarJaxb(f));
			} else {
				tareas.add(new Callable<Double>() {
					@Override
					public Double call() {
						return JaxbUtil.calcularTotalBinario(f);
					}
				});
			}
		}

		try {
			List<Future<Double>> resultados = pool.invokeAll(tareas);
			for (Future<Double> fut : resultados) {
				fut.get();
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			pool.shutdown();
		}

		return System.currentTimeMillis() - inicio;
	}

}
