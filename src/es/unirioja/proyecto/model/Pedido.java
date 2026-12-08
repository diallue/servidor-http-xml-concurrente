package es.unirioja.proyecto.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlRootElement(name = "pedido")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = { "cabecera", "lineas" })
public class Pedido implements Serializable {

	private static final long serialVersionUID = 1L;

	@XmlAccessorType(XmlAccessType.FIELD)
	@XmlType(propOrder = { "cliente", "fechaPedido", "fechaRequerida" })
	public static class Cabecera implements Serializable {

		private static final long serialVersionUID = 1L;

		@XmlElement(name = "cliente")
		private Cliente cliente;

		@XmlElement(name = "fechaPedido")
		private String fechaPedido;

		@XmlElement(name = "fechaRequerida")
		private String fechaRequerida;

		public Cabecera() {
		}

		public Cabecera(Cliente cliente, String fechaPedido, String fechaRequerida) {
			this.cliente = cliente;
			this.fechaPedido = fechaPedido;
			this.fechaRequerida = fechaRequerida;
		}

		public Cliente getCliente() {
			return cliente;
		}

		public void setCliente(Cliente cliente) {
			this.cliente = cliente;
		}

		public String getFechaPedido() {
			return fechaPedido;
		}

		public void setFechaPedido(String fechaPedido) {
			this.fechaPedido = fechaPedido;
		}

		public String getFechaRequerida() {
			return fechaRequerida;
		}

		public void setFechaRequerida(String fechaRequerida) {
			this.fechaRequerida = fechaRequerida;
		}

		@Override
		public String toString() {
			return cliente + " | Fecha: " + fechaPedido;
		}

	}

	@XmlElement(name = "cabecera")
	private Cabecera cabecera;

	@XmlElementWrapper(name = "lineas")
	@XmlElement(name = "linea")
	private List<LineaPedido> lineas = new ArrayList<LineaPedido>();

	public Pedido() {
	}

	public Pedido(Cabecera cabecera) {
		this.cabecera = cabecera;
		this.lineas = new ArrayList<LineaPedido>();
	}

	public Cabecera getCabecera() {
		return cabecera;
	}

	public void setCabecera(Cabecera cabecera) {
		this.cabecera = cabecera;
	}

	public List<LineaPedido> getLineas() {
		return lineas;
	}

	public void setLineas(List<LineaPedido> lineas) {
		this.lineas = lineas;
	}

	public void addLinea(LineaPedido linea) {
		lineas.add(linea);
	}

	public double calcularTotal() {
		double total = 0.0;
		if (lineas != null) {
			for (LineaPedido l : lineas) {
				total += l.calcularSubtotal();
			}
		}
		return total;
	}

	@Override
	public String toString() {
		return "Pedido [" + cabecera + ", lineas=" + lineas.size() + "]";
	}

}
