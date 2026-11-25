package es.unirioja.proyecto.server;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.Timer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorMain {

    public static final int PUERTO = 8080;
    public static final File HOMEDIR = new File("resources/public_html");

    public static void main(String[] args) {
        if (!HOMEDIR.exists()) {
            HOMEDIR.mkdirs();
        }

        Scanner sc = new Scanner(System.in);
        System.out.println("=== SERVIDOR HTTP/1.1 Y MOTOR MULTINÚCLEO XML ===");
        System.out.println("1. Iniciar en Modo Multihilo (Pool de Hilos - Concurrente)");
        System.out.println("2. Iniciar en Modo Secuencial (Un solo hilo - Para comparativa)");
        System.out.print("Selecciona modo de ejecución (1 o 2): ");
        String opcion = sc.nextLine().trim();
        boolean modoConcurrente = !opcion.equals("2");

        Timer timerMonitor = new Timer(true);
        DemonioMonitorDirectorio tareaMonitor = new DemonioMonitorDirectorio(HOMEDIR);
        timerMonitor.scheduleAtFixedRate(tareaMonitor, 0, 10000);

        ExecutorService pool = Executors.newCachedThreadPool();
        
        try (ServerSocket server = new ServerSocket(PUERTO)) {
            System.out.println("\n[SERVIDOR ACTIVO] Escuchando en http://localhost:" + PUERTO);
            System.out.println("[MODO] " + (modoConcurrente ? "CONCURRENTE (CachedThreadPool)" : "SECUENCIAL"));
            System.out.println("[DIRECTORIO RAÍZ] " + HOMEDIR.getAbsolutePath());
            System.out.println("Rutas disponibles:");
            System.out.println(" - http://localhost:" + PUERTO + "/index.html");
            System.out.println(" - http://localhost:" + PUERTO + "/datos_ejemplo.xml");
            System.out.println(" - http://localhost:" + PUERTO + "/auditar?modo=DOM");
            System.out.println(" - http://localhost:" + PUERTO + "/auditar?modo=SECUENCIAL");
            System.out.println("------------------------------------------------------------------");

            while (true) {
                try {
                    Socket socket = server.accept();
                    if (modoConcurrente) {
                        pool.execute(new AtenderPeticionHttp(socket, HOMEDIR));
                    } else {
                        new AtenderPeticionHttp(socket, HOMEDIR).run();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            pool.shutdown();
            sc.close();
        }
    }


}