package es.unirioja.proyecto.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

public class JaxbUtil {

	private static JAXBContext contexto;

	private static synchronized JAXBContext getContexto() throws JAXBException {
		if (contexto == null) {
			contexto = JAXBContext.newInstance(Pedido.class);
		}
		return contexto;
	}

	public static Pedido leerXml(File fichero) throws JAXBException {
		Unmarshaller u = getContexto().createUnmarshaller();
		return (Pedido) u.unmarshal(fichero);
	}

	public static void escribirXml(Pedido pedido, File fichero) throws JAXBException {
		Marshaller m = getContexto().createMarshaller();
		m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
		m.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
		m.marshal(pedido, fichero);
	}

	public static double calcularTotalPedido(File fichero) {
		try {
			Pedido p = leerXml(fichero);
			if (p == null) {
				return 0.0;
			}
			return p.calcularTotal();
		} catch (JAXBException ex) {
			ex.printStackTrace();
			return 0.0;
		}
	}

	public static void guardarBinario(Pedido pedido, File fichero) throws IOException {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
			oos.writeObject(pedido);
			oos.flush();
		}
	}

	public static Pedido leerBinario(File fichero) throws IOException, ClassNotFoundException {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
			return (Pedido) ois.readObject();
		}
	}

	public static double calcularTotalBinario(File fichero) {
		try {
			Pedido p = leerBinario(fichero);
			if (p == null) {
				return 0.0;
			}
			return p.calcularTotal();
		} catch (IOException | ClassNotFoundException ex) {
			ex.printStackTrace();
			return 0.0;
		}
	}

}
