package es.unirioja.proyecto.model;

import java.io.Serializable;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlValue;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = { "codigoArticulo", "cantidad", "precio" })
public class LineaPedido implements Serializable {

	private static final long serialVersionUID = 1L;

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class Precio implements Serializable {

		private static final long serialVersionUID = 1L;

		@XmlAttribute(name = "moneda")
		private String moneda = "EUR";

		@XmlValue
		private double valor;

		public Precio() {
		}

		public Precio(String moneda, double valor) {
			this.moneda = moneda;
			this.valor = valor;
		}

		public String getMoneda() {
			return moneda;
		}

		public void setMoneda(String moneda) {
			this.moneda = moneda;
		}

		public double getValor() {
			return valor;
		}

		public void setValor(double valor) {
			this.valor = valor;
		}

		@Override
		public String toString() {
			return valor + " " + moneda;
		}

	}

	@XmlElement(name = "codigoArticulo")
	private String codigoArticulo;

	@XmlElement(name = "cantidad")
	private int cantidad = 1;

	@XmlElement(name = "precio")
	private Precio precio;

	public LineaPedido() {
	}

	public LineaPedido(String codigoArticulo, int cantidad, Precio precio) {
		this.codigoArticulo = codigoArticulo;
		this.cantidad = cantidad;
		this.precio = precio;
	}

	public String getCodigoArticulo() {
		return codigoArticulo;
	}

	public void setCodigoArticulo(String codigoArticulo) {
		this.codigoArticulo = codigoArticulo;
	}

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}

	public Precio getPrecio() {
		return precio;
	}

	public void setPrecio(Precio precio) {
		this.precio = precio;
	}

	public double calcularSubtotal() {
		if (precio == null) {
			return 0.0;
		}
		return cantidad * precio.getValor();
	}

	@Override
	public String toString() {
		return codigoArticulo + " x" + cantidad + " (" + precio + ")";
	}

}
