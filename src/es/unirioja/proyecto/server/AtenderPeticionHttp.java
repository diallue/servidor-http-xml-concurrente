package es.unirioja.proyecto.server;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.net.Socket;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import es.unirioja.proyecto.processing.MotorProcesamientoXml;

public class AtenderPeticionHttp implements Runnable {

    private final Socket socket;
    private final File homeDir;

    public AtenderPeticionHttp(Socket socket, File homeDir) {
        this.socket = socket;
        this.homeDir = homeDir;
    }

    @Override
    public void run() {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), StandardCharsets.UTF_8));
            OutputStream os = this.socket.getOutputStream();

            String lineaPeticion = br.readLine();
            if (lineaPeticion == null || lineaPeticion.isEmpty()) {
                return;
            }
            System.out.println("[HTTP] " + lineaPeticion);

            String rangeHeader = null;
            String lineaCabecera = br.readLine();
            while (lineaCabecera != null && !lineaCabecera.isEmpty()) {
                if (lineaCabecera.regionMatches(true, 0, "Range:", 0, 6)) {
                    rangeHeader = lineaCabecera.substring(6).trim();
                }
                lineaCabecera = br.readLine();
            }

            if (esPeticionAuditoria(lineaPeticion)) {
                atenderPeticionAuditoria(lineaPeticion, os);
                return;
            }

            boolean esGet = lineaPeticion.startsWith("GET ");
            boolean esHead = lineaPeticion.startsWith("HEAD ");

            if (!esGet && !esHead) {
                String htmlError = makeHTMLErrorText(501, "Not Implemented");
                byte[] errorBytes = htmlError.getBytes(StandardCharsets.UTF_8);
                sendMIMEHeading(os, 501, "text/html; charset=UTF-8", errorBytes.length);
                os.write(errorBytes);
                os.flush();
                return;
            }

            File fichero = buscaFichero(lineaPeticion);
            if (!fichero.exists() || !fichero.isFile()) {
                String htmlError = makeHTMLErrorText(404, "File Not Found");
                byte[] errorBytes = htmlError.getBytes(StandardCharsets.UTF_8);
                sendMIMEHeading(os, 404, "text/html; charset=UTF-8", errorBytes.length);
                if (esGet) {
                    os.write(errorBytes);
                }
                os.flush();
                return;
            }

            String mimeType = obtenerMimeType(fichero.getName());
            long tamTotal = fichero.length();

            if (esHead) {
                sendMIMEHeading(os, 200, mimeType, tamTotal);
                return;
            }

            if (rangeHeader == null || !rangeHeader.startsWith("bytes=")) {
                sendMIMEHeading(os, 200, mimeType, tamTotal);
                try (FileInputStream fis = new FileInputStream(fichero)) {
                    byte[] buffer = new byte[8192];
                    int leidos = fis.read(buffer);
                    while (leidos != -1) {
                        os.write(buffer, 0, leidos);
                        leidos = fis.read(buffer);
                    }
                }
                os.flush();
            } else {
                String valoresRango = rangeHeader.substring("bytes=".length()).trim();
                int guionIdx = valoresRango.indexOf('-');
                long byteInicial = Long.parseLong(valoresRango.substring(0, guionIdx));
                long byteFinal = Long.parseLong(valoresRango.substring(guionIdx + 1));

                int cantidadBytes = (int) (byteFinal - byteInicial + 1);
                byte[] trozo = new byte[cantidadBytes];

                try (RandomAccessFile raf = new RandomAccessFile(fichero, "r")) {
                    raf.seek(byteInicial);
                    raf.readFully(trozo);
                }

                sendPartialMIMEHeading(os, mimeType, byteInicial, byteFinal, tamTotal, cantidadBytes);
                os.write(trozo);
                os.flush();
                this.socket.shutdownOutput();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean esPeticionAuditoria(String lineaPeticion) {
        return lineaPeticion.startsWith("GET /auditar") || lineaPeticion.startsWith("GET auditar");
    }

    private void atenderPeticionAuditoria(String lineaPeticion, OutputStream os) throws IOException {
        String modo = "DOM";
        if (lineaPeticion.toUpperCase().contains("MODO=JAXB")) {
            modo = "JAXB";
        } else if (lineaPeticion.toUpperCase().contains("MODO=SECUENCIAL")) {
            modo = "SECUENCIAL";
        }

        MotorProcesamientoXml motor = new MotorProcesamientoXml(homeDir);
        String xmlResultado = motor.ejecutarAuditoria(modo);

        byte[] bytesRespuesta = xmlResultado.getBytes(StandardCharsets.UTF_8);
        sendMIMEHeading(os, 200, "application/xml; charset=UTF-8", bytesRespuesta.length);
        os.write(bytesRespuesta);
        os.flush();
    }

    private File buscaFichero(String m) {
        String fileName = "";
        if (m.startsWith("GET ")) {
            fileName = m.substring(4, m.indexOf(" ", 5));
            if (fileName.equals("/")) {
                fileName += "index.html";
            }
        }
        if (m.startsWith("HEAD ")) {
            fileName = m.substring(5, m.indexOf(" ", 6));
            if (fileName.equals("/")) {
                fileName += "index.html";
            }
        }
        return new File(homeDir, fileName);
    }

    private String obtenerMimeType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        if (lower.endsWith(".xml")) {
            return "application/xml; charset=UTF-8";
        }
        if (lower.endsWith(".html") || lower.endsWith(".htm")) {
            return "text/html; charset=UTF-8";
        }
        String mime = URLConnection.guessContentTypeFromName(fileName);
        return (mime != null) ? mime : "application/octet-stream";
    }

    private void sendMIMEHeading(OutputStream os, int code, String cType, long fSize) {
        PrintStream dos = new PrintStream(os);
        dos.print("HTTP/1.1 " + code + " ");
        if (code == 200) {
            dos.print("OK\r\n");
        } else if (code == 404) {
            dos.print("File Not Found\r\n");
        } else if (code == 501) {
            dos.print("Not Implemented\r\n");
        }
        dos.print("Date: " + new Date() + "\r\n");
        dos.print("Server: XML-Grid-Server/1.0\r\n");
        dos.print("Connection: close\r\n");
        dos.print("Content-Length: " + fSize + "\r\n");
        dos.print("Content-Type: " + cType + "\r\n");
        dos.print("\r\n");
        dos.flush();
    }

    private void sendPartialMIMEHeading(OutputStream os, String cType, long byteInicial, long byteFinal, long tamTotal, long fSize) {
        PrintStream dos = new PrintStream(os);
        dos.print("HTTP/1.1 206 Partial Content\r\n");
        dos.print("Date: " + new Date() + "\r\n");
        dos.print("Server: XML-Grid-Server/1.0\r\n");
        dos.print("Connection: close\r\n");
        dos.print("Content-Range: bytes " + byteInicial + "-" + byteFinal + "/" + tamTotal + "\r\n");
        dos.print("Content-Length: " + fSize + "\r\n");
        dos.print("Content-Type: " + cType + "\r\n");
        dos.print("\r\n");
        dos.flush();
    }

    private String makeHTMLErrorText(int code, String txt) {
        StringBuilder msg = new StringBuilder("<HTML>\r\n");
        msg.append(" <HEAD><TITLE>").append(txt).append("</TITLE></HEAD>\r\n");
        msg.append(" <BODY><H1>HTTP Error ").append(code).append(": ").append(txt).append("</H1></BODY>\r\n");
        msg.append("</HTML>\r\n");
        return msg.toString();
    }
}