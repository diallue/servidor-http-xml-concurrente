package es.unirioja.proyecto.server;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.net.Socket;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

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
            BufferedInputStream bis = new BufferedInputStream(this.socket.getInputStream());
            OutputStream os = this.socket.getOutputStream();

            String lineaPeticion = leerLinea(bis);
            if (lineaPeticion == null || lineaPeticion.isEmpty()) {
                return;
            }
            System.out.println("[HTTP] " + lineaPeticion);

            String rangeHeader = null;
            int contentLength = -1;
            String lineaCabecera = leerLinea(bis);
            while (lineaCabecera != null && !lineaCabecera.isEmpty()) {
                if (lineaCabecera.regionMatches(true, 0, "Range:", 0, 6)) {
                    rangeHeader = lineaCabecera.substring(6).trim();
                } else if (lineaCabecera.regionMatches(true, 0, "Content-Length:", 0, 15)) {
                    contentLength = Integer.parseInt(lineaCabecera.substring(15).trim());
                }
                lineaCabecera = leerLinea(bis);
            }

            if (esPeticionAuditoria(lineaPeticion)) {
                atenderPeticionAuditoria(lineaPeticion, os);
                return;
            }

            if (lineaPeticion.startsWith("GET /pedidos ")) {
                atenderListarPedidos(os);
                return;
            }

            if (lineaPeticion.startsWith("POST /pedidos ")) {
                atenderCrearPedido(bis, contentLength, os);
                return;
            }

            if (lineaPeticion.startsWith("DELETE ")) {
                atenderEliminarPedido(lineaPeticion, os);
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
        } finally {
            try {
                if (this.socket != null && !this.socket.isClosed()) {
                    this.socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String leerLinea(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b = is.read();
        if (b == -1) {
            return null;
        }
        while (b != -1 && b != '\n') {
            if (b != '\r') {
                baos.write(b);
            }
            b = is.read();
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    private void atenderListarPedidos(OutputStream os) throws IOException {
        List<String> nombres = new ArrayList<String>();
        File[] archivos = homeDir.listFiles();
        if (archivos != null) {
            for (File f : archivos) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".xml")) {
                    nombres.add(f.getName());
                }
            }
        }
        Collections.sort(nombres);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nombres.size(); i++) {
            sb.append(nombres.get(i));
            if (i < nombres.size() - 1) {
                sb.append("\n");
            }
        }

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        sendMIMEHeading(os, 200, "text/plain; charset=UTF-8", bytes.length);
        os.write(bytes);
        os.flush();
    }

    private void atenderCrearPedido(InputStream is, int contentLength, OutputStream os) throws IOException {
        if (contentLength <= 0) {
            String htmlError = makeHTMLErrorText(400, "Bad Request");
            byte[] errorBytes = htmlError.getBytes(StandardCharsets.UTF_8);
            sendMIMEHeading(os, 400, "text/html; charset=UTF-8", errorBytes.length);
            os.write(errorBytes);
            os.flush();
            return;
        }

        byte[] cuerpo = new byte[contentLength];
        DataInputStream dis = new DataInputStream(is);
        dis.readFully(cuerpo);

        String xmlTexto = new String(cuerpo, StandardCharsets.UTF_8);
        if (!xmlTexto.contains("xml-stylesheet")) {
            int finCabeceraXml = xmlTexto.indexOf("?>");
            if (finCabeceraXml != -1) {
                xmlTexto = xmlTexto.substring(0, finCabeceraXml + 2)
                        + "\n<?xml-stylesheet type=\"text/css\" href=\"estilo.css\"?>"
                        + xmlTexto.substring(finCabeceraXml + 2);
            }
        }

        String nombreFichero = "pedido_" + System.currentTimeMillis() + ".xml";
        File destino = new File(homeDir, nombreFichero);
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            fos.write(xmlTexto.getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }

        byte[] respuesta = nombreFichero.getBytes(StandardCharsets.UTF_8);
        sendMIMEHeading(os, 201, "text/plain; charset=UTF-8", respuesta.length);
        os.write(respuesta);
        os.flush();
    }

    private void atenderEliminarPedido(String lineaPeticion, OutputStream os) throws IOException {
        int finRuta = lineaPeticion.indexOf(" ", 8);
        String ruta = (finRuta != -1) ? lineaPeticion.substring(7, finRuta) : lineaPeticion.substring(7);
        if (ruta.startsWith("/")) {
            ruta = ruta.substring(1);
        }

        if (ruta.isEmpty() || ruta.contains("..") || ruta.contains("/") || ruta.contains("\\")
                || !ruta.toLowerCase().endsWith(".xml")) {
            String htmlError = makeHTMLErrorText(400, "Bad Request");
            byte[] errorBytes = htmlError.getBytes(StandardCharsets.UTF_8);
            sendMIMEHeading(os, 400, "text/html; charset=UTF-8", errorBytes.length);
            os.write(errorBytes);
            os.flush();
            return;
        }

        File fichero = new File(homeDir, ruta);
        if (!fichero.exists() || !fichero.isFile()) {
            String htmlError = makeHTMLErrorText(404, "File Not Found");
            byte[] errorBytes = htmlError.getBytes(StandardCharsets.UTF_8);
            sendMIMEHeading(os, 404, "text/html; charset=UTF-8", errorBytes.length);
            os.write(errorBytes);
            os.flush();
            return;
        }

        fichero.delete();
        byte[] ok = "OK".getBytes(StandardCharsets.UTF_8);
        sendMIMEHeading(os, 200, "text/plain; charset=UTF-8", ok.length);
        os.write(ok);
        os.flush();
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
        } else if (code == 201) {
            dos.print("Created\r\n");
        } else if (code == 400) {
            dos.print("Bad Request\r\n");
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
