package es.unirioja.proyecto.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import es.unirioja.proyecto.benchmark.ExportadorCsv.RegistroResultado;
import es.unirioja.proyecto.benchmark.SuiteEstresMain;
import es.unirioja.proyecto.model.Cliente;
import es.unirioja.proyecto.model.JaxbUtil;
import es.unirioja.proyecto.model.LineaPedido;
import es.unirioja.proyecto.model.LineaPedido.Precio;
import es.unirioja.proyecto.model.Pedido;
import es.unirioja.proyecto.model.Pedido.Cabecera;
import es.unirioja.proyecto.model.ValidadorUtf8;

public class VentanaCliente extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final String SERVIDOR_BASE = "http://localhost:8080";

	private static final Color BG_CANVAS = new Color(0xF4, 0xF3, 0xEF);
	private static final Color BG_SURFACE = new Color(0xFF, 0xFF, 0xFF);
	private static final Color BG_SUBTLE = new Color(0xEC, 0xEA, 0xE3);
	private static final Color BG_CONSOLE = new Color(0x14, 0x18, 0x1F);

	private static final Color INK_PRIMARY = new Color(0x14, 0x18, 0x1F);
	private static final Color INK_SECONDARY = new Color(0x52, 0x5B, 0x6B);
	private static final Color INK_CONSOLE = new Color(0xE2, 0xE8, 0xF0);

	private static final Color ACCENT_PRIMARY = new Color(0xB4, 0x3E, 0x22);
	private static final Color ACCENT_PRIMARY_HOVER = new Color(0x8E, 0x2F, 0x18);
	private static final Color ACCENT_SECONDARY = new Color(0x1E, 0x5A, 0x46);
	private static final Color ACCENT_SECONDARY_HOVER = new Color(0x16, 0x45, 0x35);
	private static final Color BORDER_HAIRLINE = new Color(0xD8, 0xD6, 0xCE);

	private static final Font FONT_SANS = new Font("Segoe UI", Font.PLAIN, 13);
	private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
	private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 17);
	private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
	private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

	private JLabel lblEstado;

	private DefaultListModel<String> modeloListaPedidos;
	private JList<String> listaPedidos;
	private JLabel lblFicheroDetalle;
	private JLabel lblClienteDetalle;
	private JLabel lblFechaPedidoDetalle;
	private JLabel lblFechaRequeridaDetalle;
	private JLabel lblTotalDetalle;
	private DefaultTableModel modeloTablaLineas;
	private JTable tablaLineas;

	private DefaultTableModel modeloTablaSeleccionFactura;
	private JTable tablaSeleccionFactura;
	private JLabel lblSeleccionadosFactura;
	private JButton btnSeleccionarTodos;
	private JButton btnLimpiarSeleccion;
	private JTextField txtCarpetaExport;
	private JButton btnExaminarCarpeta;
	private JButton btnGenerarFactura;
	private JButton btnGuardarXmlLocal;
	private JButton btnAbrirFactura;
	private JLabel lblFacturaPedidos;
	private JLabel lblFacturaBase;
	private JLabel lblFacturaIva;
	private JLabel lblFacturaTotal;
	private JLabel lblFacturaArchivo;
	private File ultimaFactura;

	private JButton btnActualizar;
	private JButton btnNuevo;
	private JButton btnEliminar;
	private JButton btnEstresHttp;
	private JButton btnComparativaLocal;
	private JButton btnAmbasPruebas;
	private JButton btnCargarCsv;
	private JButton btnLimpiar;

	private DefaultTableModel modeloTablaBenchmark;
	private JTable tablaBenchmark;
	private PanelGraficaBenchmark panelGrafica;
	private JLabel lblResumenBenchmark;

	private JTextArea areaConsola;

	public VentanaCliente() {
		super("XML-Grid Client");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(980, 680);
		setMinimumSize(new Dimension(820, 560));
		setLocationRelativeTo(null);
		getContentPane().setBackground(BG_CANVAS);
		setLayout(new BorderLayout(0, 0));

		add(crearBarraSuperior(), BorderLayout.NORTH);

		JTabbedPane pestanas = new JTabbedPane();
		pestanas.setFont(FONT_BOLD);
		pestanas.setBackground(BG_CANVAS);
		pestanas.setForeground(INK_PRIMARY);
		pestanas.addTab("Gestión de pedidos", crearPanelPedidos());
		pestanas.addTab("Facturas y descargas", crearPanelFactura());
		pestanas.addTab("Benchmark", crearPanelBenchmark());

		JPanel panelSuperior = new JPanel(new BorderLayout());
		panelSuperior.setBackground(BG_CANVAS);
		panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 16, 6, 16));
		panelSuperior.add(pestanas, BorderLayout.CENTER);

		JPanel panelConsola = crearPanelConsola();

		JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelSuperior, panelConsola);
		split.setResizeWeight(0.68);
		split.setDividerSize(6);
		split.setBorder(null);
		split.setBackground(BG_CANVAS);
		add(split, BorderLayout.CENTER);

		redirigirSalida();
		cargarListaPedidos(null);
		cargarResultadosDesdeCsv(false);
	}

	private JPanel crearBarraSuperior() {
		JPanel barra = new JPanel(new BorderLayout());
		barra.setBackground(BG_SURFACE);
		barra.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE),
				BorderFactory.createEmptyBorder(12, 18, 12, 18)));

		JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		izquierda.setOpaque(false);
		JLabel titulo = new JLabel("XML-Grid Client");
		titulo.setFont(FONT_TITLE);
		titulo.setForeground(INK_PRIMARY);

		JLabel protocolo = new JLabel("  HTTP/1.1 · localhost:8080  ");
		protocolo.setFont(FONT_MONO);
		protocolo.setForeground(INK_SECONDARY);
		protocolo.setOpaque(true);
		protocolo.setBackground(BG_SUBTLE);
		protocolo.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

		izquierda.add(titulo);
		izquierda.add(protocolo);

		lblEstado = new JLabel("● Listo");
		lblEstado.setFont(new Font("Consolas", Font.BOLD, 12));
		lblEstado.setForeground(ACCENT_SECONDARY);

		barra.add(izquierda, BorderLayout.WEST);
		barra.add(lblEstado, BorderLayout.EAST);
		return barra;
	}

	private JPanel crearPanelPedidos() {
		JPanel contenedor = new JPanel(new BorderLayout(12, 12));
		contenedor.setBackground(BG_CANVAS);
		contenedor.setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

		JPanel tarjetaLista = crearTarjeta();
		tarjetaLista.setPreferredSize(new Dimension(320, 0));
		tarjetaLista.setLayout(new BorderLayout(8, 10));

		JLabel tituloLista = new JLabel("Pedidos en servidor");
		tituloLista.setFont(FONT_SUBTITLE);
		tituloLista.setForeground(INK_PRIMARY);
		tituloLista.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));

		JPanel cabeceraLista = new JPanel(new BorderLayout(0, 8));
		cabeceraLista.setOpaque(false);
		cabeceraLista.add(tituloLista, BorderLayout.NORTH);

		JPanel botoneraLista = new JPanel(new GridLayout(1, 3, 6, 0));
		botoneraLista.setOpaque(false);
		btnActualizar = crearBoton("Actualizar", ACCENT_SECONDARY, ACCENT_SECONDARY_HOVER, Color.WHITE);
		btnNuevo = crearBoton("Nuevo", ACCENT_PRIMARY, ACCENT_PRIMARY_HOVER, Color.WHITE);
		btnEliminar = crearBoton("Eliminar", BG_SUBTLE, BORDER_HAIRLINE, ACCENT_PRIMARY);
		btnActualizar.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
		btnNuevo.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
		btnEliminar.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));

		btnActualizar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				cargarListaPedidos(null);
			}
		});
		btnNuevo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				mostrarDialogoNuevoPedido();
			}
		});
		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				eliminarPedidoSeleccionado();
			}
		});

		botoneraLista.add(btnActualizar);
		botoneraLista.add(btnNuevo);
		botoneraLista.add(btnEliminar);
		cabeceraLista.add(botoneraLista, BorderLayout.CENTER);
		tarjetaLista.add(cabeceraLista, BorderLayout.NORTH);

		modeloListaPedidos = new DefaultListModel<String>();
		listaPedidos = new JList<String>(modeloListaPedidos);
		listaPedidos.setFont(FONT_MONO);
		listaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listaPedidos.setBackground(BG_SURFACE);
		listaPedidos.setForeground(INK_PRIMARY);
		listaPedidos.setSelectionBackground(BG_SUBTLE);
		listaPedidos.setSelectionForeground(ACCENT_PRIMARY);
		listaPedidos.setFixedCellHeight(24);
		listaPedidos.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					String seleccionado = listaPedidos.getSelectedValue();
					if (seleccionado != null) {
						if (modeloTablaSeleccionFactura != null && obtenerPedidosSeleccionadosFactura().isEmpty()) {
							marcarPedidoFactura(seleccionado, true);
						}
						cargarDetallePedido(seleccionado);
					}
				}
			}
		});

		JScrollPane scrollLista = new JScrollPane(listaPedidos);
		scrollLista.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		tarjetaLista.add(scrollLista, BorderLayout.CENTER);

		JPanel tarjetaDetalle = crearTarjeta();
		tarjetaDetalle.setLayout(new BorderLayout(8, 12));

		JPanel panelDatos = new JPanel(new GridLayout(2, 3, 10, 8));
		panelDatos.setOpaque(false);
		lblFicheroDetalle = crearKpiLabel("Fichero", "—", INK_PRIMARY);
		lblClienteDetalle = crearKpiLabel("Cliente", "—", INK_PRIMARY);
		lblTotalDetalle = crearKpiLabel("Importe total", "—", ACCENT_SECONDARY);
		lblFechaPedidoDetalle = crearKpiLabel("Fecha pedido", "—", INK_SECONDARY);
		lblFechaRequeridaDetalle = crearKpiLabel("Fecha requerida", "—", INK_SECONDARY);
		JLabel lblVacio = new JLabel("");

		panelDatos.add(lblFicheroDetalle);
		panelDatos.add(lblClienteDetalle);
		panelDatos.add(lblTotalDetalle);
		panelDatos.add(lblFechaPedidoDetalle);
		panelDatos.add(lblFechaRequeridaDetalle);
		panelDatos.add(lblVacio);

		tarjetaDetalle.add(panelDatos, BorderLayout.NORTH);

		String[] columnas = { "Artículo", "Cantidad", "Precio", "Moneda", "Subtotal" };
		modeloTablaLineas = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaLineas = new JTable(modeloTablaLineas);
		estilizarTabla(tablaLineas);

		JScrollPane scrollTabla = new JScrollPane(tablaLineas);
		scrollTabla.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		scrollTabla.getViewport().setBackground(BG_SURFACE);
		tarjetaDetalle.add(scrollTabla, BorderLayout.CENTER);

		contenedor.add(tarjetaLista, BorderLayout.WEST);
		contenedor.add(tarjetaDetalle, BorderLayout.CENTER);
		return contenedor;
	}

	private JPanel crearPanelFactura() {
		JPanel contenedor = new JPanel(new BorderLayout(12, 12));
		contenedor.setBackground(BG_CANVAS);
		contenedor.setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

		JPanel tarjetaSeleccion = crearTarjeta();
		tarjetaSeleccion.setPreferredSize(new Dimension(320, 0));
		tarjetaSeleccion.setLayout(new BorderLayout(8, 10));

		JLabel tituloSeleccion = new JLabel("Seleccionar pedidos");
		tituloSeleccion.setFont(FONT_SUBTITLE);
		tituloSeleccion.setForeground(INK_PRIMARY);
		tituloSeleccion.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));

		JPanel cabeceraSel = new JPanel(new BorderLayout(0, 8));
		cabeceraSel.setOpaque(false);
		cabeceraSel.add(tituloSeleccion, BorderLayout.NORTH);

		JPanel barraSel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		barraSel.setOpaque(false);
		btnSeleccionarTodos = crearBoton("Todos", ACCENT_SECONDARY, ACCENT_SECONDARY_HOVER, Color.WHITE);
		btnLimpiarSeleccion = crearBoton("Ninguno", BG_SUBTLE, BORDER_HAIRLINE, INK_PRIMARY);
		lblSeleccionadosFactura = new JLabel("0 sel.");
		lblSeleccionadosFactura.setFont(FONT_MONO);
		lblSeleccionadosFactura.setForeground(INK_SECONDARY);

		btnSeleccionarTodos.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				marcarTodosPedidosFactura(true);
			}
		});
		btnLimpiarSeleccion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				marcarTodosPedidosFactura(false);
			}
		});

		barraSel.add(btnSeleccionarTodos);
		barraSel.add(btnLimpiarSeleccion);
		barraSel.add(lblSeleccionadosFactura);
		cabeceraSel.add(barraSel, BorderLayout.CENTER);
		tarjetaSeleccion.add(cabeceraSel, BorderLayout.NORTH);

		String[] colsSel = { "", "Pedido" };
		modeloTablaSeleccionFactura = new DefaultTableModel(colsSel, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				if (columnIndex == 0) {
					return Boolean.class;
				}
				return String.class;
			}

			@Override
			public boolean isCellEditable(int row, int column) {
				return column == 0;
			}
		};
		modeloTablaSeleccionFactura.addTableModelListener(new TableModelListener() {
			@Override
			public void tableChanged(TableModelEvent e) {
				actualizarContadorSeleccionFactura();
			}
		});

		tablaSeleccionFactura = new JTable(modeloTablaSeleccionFactura);
		estilizarTabla(tablaSeleccionFactura);
		tablaSeleccionFactura.getColumnModel().getColumn(0).setMinWidth(34);
		tablaSeleccionFactura.getColumnModel().getColumn(0).setMaxWidth(38);
		tablaSeleccionFactura.getColumnModel().getColumn(0).setPreferredWidth(36);

		JScrollPane scrollListaFac = new JScrollPane(tablaSeleccionFactura);
		scrollListaFac.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		scrollListaFac.getViewport().setBackground(BG_SURFACE);
		tarjetaSeleccion.add(scrollListaFac, BorderLayout.CENTER);

		JPanel panelDerecho = new JPanel(new BorderLayout(0, 12));
		panelDerecho.setBackground(BG_CANVAS);

		JPanel tarjetaConfig = crearTarjeta();
		tarjetaConfig.setLayout(new BorderLayout(12, 12));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setOpaque(false);
		cabecera.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));

		JLabel titulo = new JLabel("Exportación y facturación concurrente");
		titulo.setFont(FONT_SUBTITLE);
		titulo.setForeground(INK_PRIMARY);
		cabecera.add(titulo, BorderLayout.WEST);

		int nucleos = Runtime.getRuntime().availableProcessors();
		JLabel badgeHilos = new JLabel("  Hilos automáticos: " + nucleos + " núcleos  ");
		badgeHilos.setFont(FONT_MONO);
		badgeHilos.setForeground(ACCENT_SECONDARY);
		badgeHilos.setOpaque(true);
		badgeHilos.setBackground(BG_SUBTLE);
		badgeHilos.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
		cabecera.add(badgeHilos, BorderLayout.EAST);
		tarjetaConfig.add(cabecera, BorderLayout.NORTH);

		JPanel formulario = new JPanel(new GridBagLayout());
		formulario.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 6, 6, 6);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		txtCarpetaExport = crearCampoTexto(new File("descargas").getAbsolutePath());
		btnExaminarCarpeta = crearBoton("Examinar...", BG_SUBTLE, BORDER_HAIRLINE, INK_PRIMARY);
		btnExaminarCarpeta.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				seleccionarCarpetaDestino();
			}
		});

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.2;
		formulario.add(crearEtiquetaCampo("Carpeta destino:"), gbc);
		gbc.gridx = 1;
		gbc.weightx = 0.7;
		formulario.add(txtCarpetaExport, gbc);
		gbc.gridx = 2;
		gbc.weightx = 0.1;
		formulario.add(btnExaminarCarpeta, gbc);

		tarjetaConfig.add(formulario, BorderLayout.CENTER);

		JPanel botonera = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		botonera.setOpaque(false);
		btnAbrirFactura = crearBoton("Abrir factura", BG_SUBTLE, BORDER_HAIRLINE, INK_PRIMARY);
		btnAbrirFactura.setEnabled(false);
		btnAbrirFactura.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				abrirUltimaFactura();
			}
		});

		btnGuardarXmlLocal = crearBoton("Guardar XML en local", ACCENT_SECONDARY, ACCENT_SECONDARY_HOVER, Color.WHITE);
		btnGuardarXmlLocal.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				lanzarGuardarXmlLocal();
			}
		});

		btnGenerarFactura = crearBoton("Generar factura", ACCENT_PRIMARY, ACCENT_PRIMARY_HOVER, Color.WHITE);
		btnGenerarFactura.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				lanzarGenerarFactura();
			}
		});

		botonera.add(btnAbrirFactura);
		botonera.add(btnGuardarXmlLocal);
		botonera.add(btnGenerarFactura);
		tarjetaConfig.add(botonera, BorderLayout.SOUTH);
		panelDerecho.add(tarjetaConfig, BorderLayout.NORTH);

		JPanel tarjetaResumen = crearTarjeta();
		tarjetaResumen.setLayout(new BorderLayout(10, 12));

		JLabel tituloResumen = new JLabel("Resumen de la operación");
		tituloResumen.setFont(FONT_SUBTITLE);
		tituloResumen.setForeground(INK_PRIMARY);
		tituloResumen.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));
		tarjetaResumen.add(tituloResumen, BorderLayout.NORTH);

		JPanel gridKpis = new JPanel(new GridLayout(1, 4, 10, 8));
		gridKpis.setOpaque(false);
		lblFacturaPedidos = crearKpiLabel("Pedidos", "—", INK_PRIMARY);
		lblFacturaBase = crearKpiLabel("Base imponible", "—", INK_SECONDARY);
		lblFacturaIva = crearKpiLabel("IVA 21%", "—", INK_SECONDARY);
		lblFacturaTotal = crearKpiLabel("Total factura", "—", ACCENT_SECONDARY);

		gridKpis.add(lblFacturaPedidos);
		gridKpis.add(lblFacturaBase);
		gridKpis.add(lblFacturaIva);
		gridKpis.add(lblFacturaTotal);
		tarjetaResumen.add(gridKpis, BorderLayout.CENTER);

		lblFacturaArchivo = new JLabel("Selecciona uno o varios pedidos de la lista izquierda y elige generar factura o guardar los XML.");
		lblFacturaArchivo.setFont(FONT_SANS);
		lblFacturaArchivo.setForeground(INK_SECONDARY);
		tarjetaResumen.add(lblFacturaArchivo, BorderLayout.SOUTH);

		panelDerecho.add(tarjetaResumen, BorderLayout.CENTER);

		contenedor.add(tarjetaSeleccion, BorderLayout.WEST);
		contenedor.add(panelDerecho, BorderLayout.CENTER);
		return contenedor;
	}

	private JPanel crearPanelBenchmark() {
		JPanel contenedor = new JPanel(new BorderLayout(0, 12));
		contenedor.setBackground(BG_CANVAS);
		contenedor.setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

		JPanel tarjetaControl = crearTarjeta();
		tarjetaControl.setLayout(new BorderLayout(8, 8));

		JPanel cabeceraControl = new JPanel(new BorderLayout());
		cabeceraControl.setOpaque(false);
		JLabel titulo = new JLabel("Suite de pruebas y comparativa visual");
		titulo.setFont(FONT_SUBTITLE);
		titulo.setForeground(INK_PRIMARY);
		cabeceraControl.add(titulo, BorderLayout.WEST);

		JLabel descripcion = new JLabel("Ejecuta las pruebas o carga los últimos CSV para comparar tiempos.");
		descripcion.setFont(FONT_SANS);
		descripcion.setForeground(INK_SECONDARY);
		cabeceraControl.add(descripcion, BorderLayout.EAST);
		cabeceraControl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));
		tarjetaControl.add(cabeceraControl, BorderLayout.NORTH);

		JPanel botonera = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		botonera.setOpaque(false);

		btnAmbasPruebas = crearBoton("Ejecutar ambas pruebas", ACCENT_PRIMARY, ACCENT_PRIMARY_HOVER, Color.WHITE);
		btnEstresHttp = crearBoton("Prueba de estrés HTTP", ACCENT_SECONDARY, ACCENT_SECONDARY_HOVER, Color.WHITE);
		btnComparativaLocal = crearBoton("Comparativa local", ACCENT_SECONDARY, ACCENT_SECONDARY_HOVER, Color.WHITE);
		btnCargarCsv = crearBoton("Cargar últimos CSV", BG_SUBTLE, BORDER_HAIRLINE, INK_PRIMARY);

		btnEstresHttp.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				lanzarEstresHttp();
			}
		});

		btnComparativaLocal.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				lanzarComparativaLocal();
			}
		});

		btnAmbasPruebas.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				lanzarAmbasPruebas();
			}
		});

		btnCargarCsv.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				cargarResultadosDesdeCsv(true);
			}
		});

		botonera.add(btnAmbasPruebas);
		botonera.add(btnEstresHttp);
		botonera.add(btnComparativaLocal);
		botonera.add(btnCargarCsv);
		tarjetaControl.add(botonera, BorderLayout.CENTER);
		contenedor.add(tarjetaControl, BorderLayout.NORTH);

		JPanel panelResultados = new JPanel(new GridLayout(1, 2, 12, 0));
		panelResultados.setBackground(BG_CANVAS);

		JPanel tarjetaGrafica = crearTarjeta();
		tarjetaGrafica.setLayout(new BorderLayout(8, 8));

		JPanel cabeceraGrafica = new JPanel(new BorderLayout());
		cabeceraGrafica.setOpaque(false);
		cabeceraGrafica.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));

		JLabel tituloGrafica = new JLabel("Comparativa de tiempo medio");
		tituloGrafica.setFont(FONT_SUBTITLE);
		tituloGrafica.setForeground(INK_PRIMARY);
		cabeceraGrafica.add(tituloGrafica, BorderLayout.WEST);

		JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		leyenda.setOpaque(false);
		leyenda.add(crearItemLeyenda("DOM", ACCENT_SECONDARY));
		leyenda.add(crearItemLeyenda("JAXB", ACCENT_PRIMARY));
		leyenda.add(crearItemLeyenda("Secuencial / Binario", INK_SECONDARY));
		cabeceraGrafica.add(leyenda, BorderLayout.EAST);

		tarjetaGrafica.add(cabeceraGrafica, BorderLayout.NORTH);

		panelGrafica = new PanelGraficaBenchmark();
		JScrollPane scrollGrafica = new JScrollPane(panelGrafica);
		scrollGrafica.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		scrollGrafica.getViewport().setBackground(BG_SURFACE);
		tarjetaGrafica.add(scrollGrafica, BorderLayout.CENTER);

		JPanel tarjetaTabla = crearTarjeta();
		tarjetaTabla.setLayout(new BorderLayout(8, 8));

		JLabel tituloTabla = new JLabel("Tabla de métricas");
		tituloTabla.setFont(FONT_SUBTITLE);
		tituloTabla.setForeground(INK_PRIMARY);
		tituloTabla.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE));
		tarjetaTabla.add(tituloTabla, BorderLayout.NORTH);

		String[] columnas = { "Prueba", "Hilos", "Muestras", "Mín ms", "Máx ms", "Media ms" };
		modeloTablaBenchmark = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaBenchmark = new JTable(modeloTablaBenchmark);
		estilizarTabla(tablaBenchmark);

		JScrollPane scrollTabla = new JScrollPane(tablaBenchmark);
		scrollTabla.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		scrollTabla.getViewport().setBackground(BG_SURFACE);
		tarjetaTabla.add(scrollTabla, BorderLayout.CENTER);

		lblResumenBenchmark = new JLabel("Sin datos cargados todavía.");
		lblResumenBenchmark.setFont(FONT_BOLD);
		lblResumenBenchmark.setForeground(ACCENT_SECONDARY);
		tarjetaTabla.add(lblResumenBenchmark, BorderLayout.SOUTH);

		panelResultados.add(tarjetaGrafica);
		panelResultados.add(tarjetaTabla);
		contenedor.add(panelResultados, BorderLayout.CENTER);

		return contenedor;
	}

	private JPanel crearPanelConsola() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(BG_CANVAS);
		panel.setBorder(BorderFactory.createEmptyBorder(6, 16, 14, 16));

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setBackground(BG_CONSOLE);
		cabecera.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, INK_SECONDARY),
				BorderFactory.createEmptyBorder(6, 12, 6, 12)));

		JLabel titulo = new JLabel("Consola de salida");
		titulo.setFont(new Font("Consolas", Font.BOLD, 12));
		titulo.setForeground(INK_CONSOLE);

		btnLimpiar = crearBoton("Limpiar", INK_SECONDARY, ACCENT_PRIMARY, Color.WHITE);
		btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 11));
		btnLimpiar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
		btnLimpiar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				areaConsola.setText("");
			}
		});

		cabecera.add(titulo, BorderLayout.WEST);
		cabecera.add(btnLimpiar, BorderLayout.EAST);

		areaConsola = new JTextArea();
		areaConsola.setEditable(false);
		areaConsola.setBackground(BG_CONSOLE);
		areaConsola.setForeground(INK_CONSOLE);
		areaConsola.setCaretColor(INK_CONSOLE);
		areaConsola.setFont(FONT_MONO);
		areaConsola.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

		JScrollPane scroll = new JScrollPane(areaConsola);
		scroll.setBorder(BorderFactory.createLineBorder(BG_CONSOLE));

		JPanel caja = new JPanel(new BorderLayout());
		caja.add(cabecera, BorderLayout.NORTH);
		caja.add(scroll, BorderLayout.CENTER);
		panel.add(caja, BorderLayout.CENTER);
		return panel;
	}

	private void cargarListaPedidos(final String seleccionarNombre) {
		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				cargarListaPedidosSincrono(seleccionarNombre);
			}
		});
	}

	private void cargarListaPedidosSincrono(final String seleccionarNombre) {
		HttpURLConnection con = null;
		try {
			URL u = URI.create(SERVIDOR_BASE + "/pedidos").toURL();
			con = (HttpURLConnection) u.openConnection();
			con.setRequestMethod("GET");
			con.setConnectTimeout(3000);

			int codigo = con.getResponseCode();
			if (codigo != 200) {
				System.out.println("Error al listar pedidos: HTTP " + codigo);
				return;
			}

			final List<String> nombres = new ArrayList<String>();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
				String linea = br.readLine();
				while (linea != null) {
					if (!linea.trim().isEmpty()) {
						nombres.add(linea.trim());
					}
					linea = br.readLine();
				}
			}

			SwingUtilities.invokeLater(new Runnable() {
				@Override
				public void run() {
					modeloListaPedidos.clear();
					modeloTablaSeleccionFactura.setRowCount(0);
					for (String nombre : nombres) {
						modeloListaPedidos.addElement(nombre);
						modeloTablaSeleccionFactura.addRow(new Object[] { Boolean.FALSE, nombre });
					}
					actualizarContadorSeleccionFactura();
					if (seleccionarNombre != null && modeloListaPedidos.contains(seleccionarNombre)) {
						listaPedidos.setSelectedValue(seleccionarNombre, true);
					} else if (!modeloListaPedidos.isEmpty()) {
						listaPedidos.setSelectedIndex(0);
					} else {
						limpiarDetallePedido();
					}
				}
			});
			System.out.println("Pedidos cargados desde el servidor: " + nombres.size());
		} catch (IOException ex) {
			System.out.println("Servidor no disponible en " + SERVIDOR_BASE + ". Arranca ServidorMain y pulsa Actualizar.");
		} finally {
			if (con != null) {
				con.disconnect();
			}
		}
	}

	private void cargarDetallePedido(final String nombreFichero) {
		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				HttpURLConnection con = null;
				File temporal = null;
				try {
					URL u = URI.create(SERVIDOR_BASE + "/" + nombreFichero).toURL();
					con = (HttpURLConnection) u.openConnection();
					con.setRequestMethod("GET");

					if (con.getResponseCode() != 200) {
						System.out.println("No se pudo abrir " + nombreFichero);
						return;
					}

					temporal = File.createTempFile("pedido_ver_", ".xml");
					try (InputStream is = con.getInputStream();
							FileOutputStream fos = new FileOutputStream(temporal)) {
						byte[] buff = new byte[2048];
						int leidos = is.read(buff);
						while (leidos != -1) {
							fos.write(buff, 0, leidos);
							leidos = is.read(buff);
						}
					}

					final Pedido pedido = JaxbUtil.leerXml(temporal);
					SwingUtilities.invokeLater(new Runnable() {
						@Override
						public void run() {
							mostrarPedidoEnDetalle(nombreFichero, pedido);
						}
					});
				} catch (Exception ex) {
					ex.printStackTrace();
				} finally {
					if (con != null) {
						con.disconnect();
					}
					if (temporal != null && temporal.exists()) {
						temporal.delete();
					}
				}
			}
		});
	}

	private void mostrarPedidoEnDetalle(String nombreFichero, Pedido pedido) {
		lblFicheroDetalle.setText(formatearKpi("Fichero", nombreFichero));
		if (pedido == null) {
			limpiarDetallePedido();
			return;
		}

		Cabecera cab = pedido.getCabecera();
		if (cab != null) {
			String cli = (cab.getCliente() != null) ? cab.getCliente().toString() : "—";
			String fPed = (cab.getFechaPedido() != null) ? cab.getFechaPedido() : "—";
			String fReq = (cab.getFechaRequerida() != null) ? cab.getFechaRequerida() : "—";
			lblClienteDetalle.setText(formatearKpi("Cliente", cli));
			lblFechaPedidoDetalle.setText(formatearKpi("Fecha pedido", fPed));
			lblFechaRequeridaDetalle.setText(formatearKpi("Fecha requerida", fReq));
		}

		lblTotalDetalle.setText(formatearKpi("Importe total", String.format(Locale.US, "%.2f EUR", pedido.calcularTotal())));

		modeloTablaLineas.setRowCount(0);
		if (pedido.getLineas() != null) {
			for (LineaPedido l : pedido.getLineas()) {
				String moneda = (l.getPrecio() != null) ? l.getPrecio().getMoneda() : "EUR";
				double valor = (l.getPrecio() != null) ? l.getPrecio().getValor() : 0.0;
				modeloTablaLineas.addRow(new Object[] {
						l.getCodigoArticulo(),
						l.getCantidad(),
						String.format(Locale.US, "%.2f", valor),
						moneda,
						String.format(Locale.US, "%.2f", l.calcularSubtotal())
				});
			}
		}
	}

	private void limpiarDetallePedido() {
		lblFicheroDetalle.setText(formatearKpi("Fichero", "—"));
		lblClienteDetalle.setText(formatearKpi("Cliente", "—"));
		lblFechaPedidoDetalle.setText(formatearKpi("Fecha pedido", "—"));
		lblFechaRequeridaDetalle.setText(formatearKpi("Fecha requerida", "—"));
		lblTotalDetalle.setText(formatearKpi("Importe total", "—"));
		modeloTablaLineas.setRowCount(0);
	}

	private void mostrarDialogoNuevoPedido() {
		final JDialog dialogo = new JDialog(this, "Nuevo pedido", true);
		dialogo.setSize(680, 520);
		dialogo.setLocationRelativeTo(this);
		dialogo.getContentPane().setBackground(BG_CANVAS);
		dialogo.setLayout(new BorderLayout(10, 10));

		final List<LineaPedido> lineasTemporales = new ArrayList<LineaPedido>();

		JPanel tarjetaCabecera = crearTarjeta();
		tarjetaCabecera.setLayout(new GridLayout(4, 2, 8, 8));

		final JTextField txtCodCli = crearCampoTexto("CLI-9001");
		final JTextField txtNomCli = crearCampoTexto("Distribuciones Rioja Norte S.L.");
		final JTextField txtFechaPed = crearCampoTexto("08-12-2026");
		final JTextField txtFechaReq = crearCampoTexto("15-12-2026");

		tarjetaCabecera.add(crearEtiquetaCampo("Código de cliente:"));
		tarjetaCabecera.add(txtCodCli);
		tarjetaCabecera.add(crearEtiquetaCampo("Nombre de cliente:"));
		tarjetaCabecera.add(txtNomCli);
		tarjetaCabecera.add(crearEtiquetaCampo("Fecha del pedido:"));
		tarjetaCabecera.add(txtFechaPed);
		tarjetaCabecera.add(crearEtiquetaCampo("Fecha requerida:"));
		tarjetaCabecera.add(txtFechaReq);

		JPanel panelCabWrapper = new JPanel(new BorderLayout());
		panelCabWrapper.setBackground(BG_CANVAS);
		panelCabWrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
		panelCabWrapper.add(tarjetaCabecera, BorderLayout.CENTER);
		dialogo.add(panelCabWrapper, BorderLayout.NORTH);

		JPanel tarjetaLineas = crearTarjeta();
		tarjetaLineas.setLayout(new BorderLayout(8, 8));

		JPanel filaNuevaLinea = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
		filaNuevaLinea.setOpaque(false);
		final JTextField txtArt = crearCampoTexto("SRV-RACK-2U");
		txtArt.setPreferredSize(new Dimension(140, 28));
		final JTextField txtCant = crearCampoTexto("2");
		txtCant.setPreferredSize(new Dimension(50, 28));
		final JTextField txtPrec = crearCampoTexto("1250.00");
		txtPrec.setPreferredSize(new Dimension(80, 28));
		final JComboBox<String> cmbMoneda = new JComboBox<String>(new String[] { "EUR", "USA" });
		cmbMoneda.setFont(FONT_SANS);

		JButton btnAddLinea = crearBoton("Añadir línea", ACCENT_SECONDARY, ACCENT_SECONDARY_HOVER, Color.WHITE);
		JButton btnQuitarLinea = crearBoton("Quitar línea", BG_SUBTLE, BORDER_HAIRLINE, INK_PRIMARY);

		filaNuevaLinea.add(crearEtiquetaCampo("Artículo:"));
		filaNuevaLinea.add(txtArt);
		filaNuevaLinea.add(crearEtiquetaCampo("Uds:"));
		filaNuevaLinea.add(txtCant);
		filaNuevaLinea.add(crearEtiquetaCampo("Precio:"));
		filaNuevaLinea.add(txtPrec);
		filaNuevaLinea.add(cmbMoneda);
		filaNuevaLinea.add(btnAddLinea);
		filaNuevaLinea.add(btnQuitarLinea);

		String[] cols = { "Artículo", "Cantidad", "Precio", "Moneda", "Subtotal" };
		final DefaultTableModel modeloTemp = new DefaultTableModel(cols, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		final JTable tablaTemp = new JTable(modeloTemp);
		estilizarTabla(tablaTemp);

		final JLabel lblTotalTemp = new JLabel("Total pedido: 0.00 EUR");
		lblTotalTemp.setFont(FONT_SUBTITLE);
		lblTotalTemp.setForeground(ACCENT_SECONDARY);

		btnAddLinea.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String art = txtArt.getText().trim();
				if (art.isEmpty()) {
					JOptionPane.showMessageDialog(dialogo, "Indica un código de artículo");
					return;
				}
				try {
					int cant = Integer.parseInt(txtCant.getText().trim());
					double prec = Double.parseDouble(txtPrec.getText().trim().replace(',', '.'));
					if (cant <= 0 || prec < 0) {
						JOptionPane.showMessageDialog(dialogo, "Cantidad o precio no válidos");
						return;
					}
					String mon = (String) cmbMoneda.getSelectedItem();
					LineaPedido lp = new LineaPedido(art, cant, new Precio(mon, prec));
					lineasTemporales.add(lp);
					modeloTemp.addRow(new Object[] {
							art,
							cant,
							String.format(Locale.US, "%.2f", prec),
							mon,
							String.format(Locale.US, "%.2f", lp.calcularSubtotal())
					});
					lblTotalTemp.setText(String.format(Locale.US, "Total pedido: %.2f EUR", calcularTotalLista(lineasTemporales)));
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(dialogo, "Revisa los valores numéricos de cantidad y precio");
				}
			}
		});

		btnQuitarLinea.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int fila = tablaTemp.getSelectedRow();
				if (fila >= 0) {
					lineasTemporales.remove(fila);
					modeloTemp.removeRow(fila);
					lblTotalTemp.setText(String.format(Locale.US, "Total pedido: %.2f EUR", calcularTotalLista(lineasTemporales)));
				}
			}
		});

		tarjetaLineas.add(filaNuevaLinea, BorderLayout.NORTH);
		JScrollPane scrollTemp = new JScrollPane(tablaTemp);
		scrollTemp.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		scrollTemp.getViewport().setBackground(BG_SURFACE);
		tarjetaLineas.add(scrollTemp, BorderLayout.CENTER);
		tarjetaLineas.add(lblTotalTemp, BorderLayout.SOUTH);

		JPanel panelLineasWrapper = new JPanel(new BorderLayout());
		panelLineasWrapper.setBackground(BG_CANVAS);
		panelLineasWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
		panelLineasWrapper.add(tarjetaLineas, BorderLayout.CENTER);
		dialogo.add(panelLineasWrapper, BorderLayout.CENTER);

		JPanel panelPie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		panelPie.setBackground(BG_CANVAS);
		JButton btnCancelar = crearBoton("Cancelar", BG_SUBTLE, BORDER_HAIRLINE, INK_PRIMARY);
		JButton btnEnviar = crearBoton("Enviar pedido al servidor", ACCENT_PRIMARY, ACCENT_PRIMARY_HOVER, Color.WHITE);

		btnCancelar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dialogo.dispose();
			}
		});

		btnEnviar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String cod = txtCodCli.getText().trim();
				String nom = txtNomCli.getText().trim();
				String fPed = txtFechaPed.getText().trim();
				String fReq = txtFechaReq.getText().trim();

				if (cod.isEmpty() || nom.isEmpty() || fPed.isEmpty()) {
					JOptionPane.showMessageDialog(dialogo, "Rellena código, nombre de cliente y fecha del pedido");
					return;
				}
				if (lineasTemporales.isEmpty()) {
					JOptionPane.showMessageDialog(dialogo, "Añade al menos una línea al pedido");
					return;
				}

				Cabecera cab = new Cabecera(new Cliente(cod, nom), fPed, fReq.isEmpty() ? null : fReq);
				Pedido nuevo = new Pedido(cab);
				for (LineaPedido lp : lineasTemporales) {
					nuevo.addLinea(lp);
				}

				dialogo.dispose();
				enviarPedidoAlServidor(nuevo);
			}
		});

		panelPie.add(btnCancelar);
		panelPie.add(btnEnviar);
		dialogo.add(panelPie, BorderLayout.SOUTH);
		dialogo.setVisible(true);
	}

	private double calcularTotalLista(List<LineaPedido> lineas) {
		double total = 0.0;
		for (LineaPedido l : lineas) {
			total += l.calcularSubtotal();
		}
		return total;
	}

	private void enviarPedidoAlServidor(final Pedido pedido) {
		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				HttpURLConnection con = null;
				File temporal = null;
				try {
					temporal = File.createTempFile("pedido_nuevo_", ".xml");
					JaxbUtil.escribirXml(pedido, temporal);

					boolean valido = ValidadorUtf8.esUtf8Valido(temporal);
					System.out.println("Pedido serializado con JAXB | Validación UTF-8: " + valido);
					if (!valido) {
						return;
					}

					byte[] datos = new byte[(int) temporal.length()];
					try (FileInputStream fis = new FileInputStream(temporal)) {
						int pos = 0;
						while (pos < datos.length) {
							int r = fis.read(datos, pos, datos.length - pos);
							if (r == -1) {
								break;
							}
							pos += r;
						}
					}

					URL u = URI.create(SERVIDOR_BASE + "/pedidos").toURL();
					con = (HttpURLConnection) u.openConnection();
					con.setRequestMethod("POST");
					con.setDoOutput(true);
					con.setRequestProperty("Content-Type", "application/xml; charset=UTF-8");
					con.setRequestProperty("Content-Length", String.valueOf(datos.length));

					try (OutputStream os = con.getOutputStream()) {
						os.write(datos);
						os.flush();
					}

					int codigo = con.getResponseCode();
					if (codigo == 201 || codigo == 200) {
						String creado = "";
						try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
							creado = br.readLine();
						}
						System.out.println("Pedido creado en servidor: " + creado);
						cargarListaPedidosSincrono(creado);
					} else {
						System.out.println("Error al crear pedido: HTTP " + codigo);
					}
				} catch (Exception ex) {
					ex.printStackTrace();
				} finally {
					if (con != null) {
						con.disconnect();
					}
					if (temporal != null && temporal.exists()) {
						temporal.delete();
					}
				}
			}
		});
	}

	private void eliminarPedidoSeleccionado() {
		final String seleccionado = listaPedidos.getSelectedValue();
		if (seleccionado == null) {
			JOptionPane.showMessageDialog(this, "Selecciona un pedido de la lista");
			return;
		}

		int confirmacion = JOptionPane.showConfirmDialog(this,
				"¿Seguro que quieres eliminar " + seleccionado + " del servidor?",
				"Confirmar eliminación",
				JOptionPane.YES_NO_OPTION);
		if (confirmacion != JOptionPane.YES_OPTION) {
			return;
		}

		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				HttpURLConnection con = null;
				try {
					URL u = URI.create(SERVIDOR_BASE + "/" + seleccionado).toURL();
					con = (HttpURLConnection) u.openConnection();
					con.setRequestMethod("DELETE");

					int codigo = con.getResponseCode();
					if (codigo == 200) {
						System.out.println("Pedido eliminado del servidor: " + seleccionado);
						cargarListaPedidosSincrono(null);
					} else {
						System.out.println("No se pudo eliminar " + seleccionado + ": HTTP " + codigo);
					}
				} catch (IOException ex) {
					ex.printStackTrace();
				} finally {
					if (con != null) {
						con.disconnect();
					}
				}
			}
		});
	}

	private void marcarTodosPedidosFactura(boolean marcado) {
		for (int i = 0; i < modeloTablaSeleccionFactura.getRowCount(); i++) {
			modeloTablaSeleccionFactura.setValueAt(marcado, i, 0);
		}
		actualizarContadorSeleccionFactura();
	}

	private void marcarPedidoFactura(String nombre, boolean marcado) {
		for (int i = 0; i < modeloTablaSeleccionFactura.getRowCount(); i++) {
			String item = (String) modeloTablaSeleccionFactura.getValueAt(i, 1);
			if (nombre.equals(item)) {
				modeloTablaSeleccionFactura.setValueAt(marcado, i, 0);
				break;
			}
		}
		actualizarContadorSeleccionFactura();
	}

	private List<String> obtenerPedidosSeleccionadosFactura() {
		List<String> seleccionados = new ArrayList<String>();
		for (int i = 0; i < modeloTablaSeleccionFactura.getRowCount(); i++) {
			Boolean marcado = (Boolean) modeloTablaSeleccionFactura.getValueAt(i, 0);
			if (Boolean.TRUE.equals(marcado)) {
				seleccionados.add((String) modeloTablaSeleccionFactura.getValueAt(i, 1));
			}
		}
		return seleccionados;
	}

	private void actualizarContadorSeleccionFactura() {
		int n = obtenerPedidosSeleccionadosFactura().size();
		lblSeleccionadosFactura.setText(n + " sel.");
	}

	private void seleccionarCarpetaDestino() {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Seleccionar carpeta destino");
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		chooser.setAcceptAllFileFilterUsed(false);

		File actual = new File(txtCarpetaExport.getText().trim());
		if (actual.exists() && actual.isDirectory()) {
			chooser.setCurrentDirectory(actual);
		}

		int opcion = chooser.showSaveDialog(this);
		if (opcion == JFileChooser.APPROVE_OPTION) {
			txtCarpetaExport.setText(chooser.getSelectedFile().getAbsolutePath());
		}
	}

	private File[] descargarLoteEnParalelo(final List<String> nombresXml, final String carpetaDestino, int nucleos) {
		final File[] descargados = new File[nombresXml.size()];
		if (nombresXml.size() == 1) {
			String url = SERVIDOR_BASE + "/" + nombresXml.get(0);
			descargados[0] = ClienteDescargadorConcurrente.descargar(url, carpetaDestino, nucleos);
			return descargados;
		}

		int hilosPool = Math.min(nucleos, nombresXml.size());
		final int tramosPorFichero = Math.max(1, nucleos / hilosPool);
		ExecutorService pool = Executors.newFixedThreadPool(hilosPool);
		final CountDownLatch latch = new CountDownLatch(nombresXml.size());

		for (int i = 0; i < nombresXml.size(); i++) {
			final int indice = i;
			final String nombre = nombresXml.get(i);
			pool.execute(new Runnable() {
				@Override
				public void run() {
					try {
						String url = SERVIDOR_BASE + "/" + nombre;
						descargados[indice] = ClienteDescargadorConcurrente.descargar(url, carpetaDestino, tramosPorFichero);
					} finally {
						latch.countDown();
					}
				}
			});
		}

		try {
			latch.await();
		} catch (InterruptedException ex) {
			ex.printStackTrace();
		} finally {
			pool.shutdown();
		}
		return descargados;
	}

	private void lanzarGuardarXmlLocal() {
		final List<String> seleccionados = obtenerPedidosSeleccionadosFactura();
		final String rutaCarpeta = txtCarpetaExport.getText().trim();

		if (seleccionados.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecciona al menos un pedido de la lista");
			return;
		}
		if (rutaCarpeta.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Indica la carpeta destino");
			return;
		}

		final File carpeta = new File(rutaCarpeta);
		if (!carpeta.exists()) {
			carpeta.mkdirs();
		}
		final int numHilos = Runtime.getRuntime().availableProcessors();

		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				long tInicio = System.currentTimeMillis();
				File[] descargados = descargarLoteEnParalelo(seleccionados, carpeta.getAbsolutePath(), numHilos);
				int validos = 0;
				double baseTotal = 0.0;

				for (File f : descargados) {
					if (f != null && f.exists()) {
						if (ValidadorUtf8.esUtf8Valido(f)) {
							validos++;
						}
						baseTotal += JaxbUtil.calcularTotalPedido(f);
					}
				}

				long duracion = System.currentTimeMillis() - tInicio;
				mostrarResumenGuardadoEnUi(seleccionados.size(), validos, baseTotal, carpeta, duracion, numHilos);
			}
		});
	}

	private void lanzarGenerarFactura() {
		final List<String> seleccionados = obtenerPedidosSeleccionadosFactura();
		final String rutaCarpeta = txtCarpetaExport.getText().trim();

		if (seleccionados.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecciona al menos un pedido de la lista");
			return;
		}
		if (rutaCarpeta.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Indica la carpeta destino");
			return;
		}

		final File carpetaSalida = new File(rutaCarpeta);
		if (!carpetaSalida.exists()) {
			carpetaSalida.mkdirs();
		}

		String nombreFactura;
		if (seleccionados.size() == 1) {
			String base = seleccionados.get(0);
			int punto = base.lastIndexOf('.');
			if (punto > 0) {
				base = base.substring(0, punto);
			}
			nombreFactura = "factura_" + base + ".html";
		} else {
			nombreFactura = "factura_lote_" + System.currentTimeMillis() + ".html";
		}

		final File destinoHtml = new File(carpetaSalida, nombreFactura);
		final File carpetaTemporal = new File(carpetaSalida, ".tmp_xml");
		final int numHilos = Runtime.getRuntime().availableProcessors();

		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				long tInicio = System.currentTimeMillis();
				File[] descargados = descargarLoteEnParalelo(seleccionados, carpetaTemporal.getAbsolutePath(), numHilos);
				List<Pedido> pedidos = new ArrayList<Pedido>();
				List<String> nombresLeidos = new ArrayList<String>();
				double baseTotal = 0.0;

				try {
					for (int i = 0; i < descargados.length; i++) {
						File xml = descargados[i];
						if (xml != null && xml.exists()) {
							Pedido p = JaxbUtil.leerXml(xml);
							if (p != null) {
								pedidos.add(p);
								nombresLeidos.add(seleccionados.get(i));
								baseTotal += p.calcularTotal();
							}
							xml.delete();
						}
					}
					carpetaTemporal.delete();

					if (pedidos.isEmpty()) {
						System.out.println("No se ha podido procesar ningún pedido seleccionado.");
						return;
					}

					escribirFacturaHtml(pedidos, nombresLeidos, destinoHtml);
					long duracion = System.currentTimeMillis() - tInicio;
					double iva = baseTotal * 0.21;
					double total = baseTotal + iva;
					mostrarResumenFacturaEnUi(pedidos.size(), baseTotal, iva, total, destinoHtml, duracion, numHilos);
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		});
	}

	private void mostrarResumenGuardadoEnUi(final int totalPedidos, final int validosUtf8, final double baseTotal,
			final File carpeta, final long duracionMs, final int numHilos) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				double iva = baseTotal * 0.21;
				double total = baseTotal + iva;
				lblFacturaPedidos.setText(formatearKpi("Pedidos", totalPedidos + " XML"));
				lblFacturaBase.setText(formatearKpi("Base imponible", String.format(Locale.US, "%.2f EUR", baseTotal)));
				lblFacturaIva.setText(formatearKpi("IVA 21%", String.format(Locale.US, "%.2f EUR", iva)));
				lblFacturaTotal.setText(formatearKpi("Total lote", String.format(Locale.US, "%.2f EUR", total)));
				lblFacturaArchivo.setText("Guardados " + validosUtf8 + "/" + totalPedidos
						+ " XML válidos en " + carpeta.getAbsolutePath()
						+ " usando " + numHilos + " hilos en " + duracionMs + " ms.");
			}
		});
	}

	private void mostrarResumenFacturaEnUi(final int numPedidos, final double base, final double iva,
			final double total, final File destino, final long duracionMs, final int numHilos) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				ultimaFactura = destino;
				lblFacturaPedidos.setText(formatearKpi("Pedidos", String.valueOf(numPedidos)));
				lblFacturaBase.setText(formatearKpi("Base imponible", String.format(Locale.US, "%.2f EUR", base)));
				lblFacturaIva.setText(formatearKpi("IVA 21%", String.format(Locale.US, "%.2f EUR", iva)));
				lblFacturaTotal.setText(formatearKpi("Total factura", String.format(Locale.US, "%.2f EUR", total)));
				lblFacturaArchivo.setText("Factura guardada en " + destino.getAbsolutePath()
						+ " usando " + numHilos + " hilos en " + duracionMs + " ms.");
				btnAbrirFactura.setEnabled(true);
			}
		});
	}

	private void escribirFacturaHtml(List<Pedido> pedidos, List<String> nombresXml, File destino) throws IOException {
		File carpeta = destino.getParentFile();
		if (carpeta != null && !carpeta.exists()) {
			carpeta.mkdirs();
		}

		double base = 0.0;
		for (Pedido p : pedidos) {
			base += p.calcularTotal();
		}
		double iva = base * 0.21;
		double total = base + iva;

		try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
			bw.write("<!DOCTYPE html>\r\n");
			bw.write("<html lang=\"es\">\r\n");
			bw.write("<head>\r\n");
			bw.write("<meta charset=\"UTF-8\">\r\n");
			bw.write("<title>Factura comercial</title>\r\n");
			bw.write("<style>\r\n");
			bw.write("body{font-family:'Segoe UI',sans-serif;background:#F4F3EF;color:#14181F;margin:0;padding:32px;}\r\n");
			bw.write(".card{max-width:860px;margin:0 auto;background:#FFFFFF;border:1px solid #D8D6CE;border-top:4px solid #B43E22;border-radius:8px;padding:28px;}\r\n");
			bw.write(".head{display:flex;justify-content:space-between;align-items:flex-start;border-bottom:1px solid #D8D6CE;padding-bottom:16px;margin-bottom:20px;}\r\n");
			bw.write("h1{margin:0 0 6px;font-size:22px;} .meta{color:#525B6B;font-size:13px;}\r\n");
			bw.write("table{width:100%;border-collapse:collapse;font-size:13px;margin-bottom:20px;}\r\n");
			bw.write("th,td{padding:10px;border-bottom:1px solid #D8D6CE;text-align:left;}\r\n");
			bw.write("th{background:#ECEAE3;color:#525B6B;} td.num,th.num{text-align:right;font-family:Consolas,monospace;}\r\n");
			bw.write(".totales{width:280px;margin-left:auto;border-top:2px solid #14181F;padding-top:10px;}\r\n");
			bw.write(".fila{display:flex;justify-content:space-between;padding:4px 0;}\r\n");
			bw.write(".total{font-size:17px;font-weight:700;color:#1E5A46;border-top:1px solid #D8D6CE;margin-top:6px;padding-top:8px;}\r\n");
			bw.write("</style>\r\n");
			bw.write("</head>\r\n");
			bw.write("<body>\r\n");
			bw.write("<div class=\"card\">\r\n");

			if (pedidos.size() == 1) {
				Pedido pedido = pedidos.get(0);
				String nombreXml = nombresXml.get(0);
				String cliente = "—";
				String fechaPedido = "—";
				String fechaRequerida = "—";
				if (pedido.getCabecera() != null) {
					if (pedido.getCabecera().getCliente() != null) {
						cliente = pedido.getCabecera().getCliente().toString();
					}
					if (pedido.getCabecera().getFechaPedido() != null) {
						fechaPedido = pedido.getCabecera().getFechaPedido();
					}
					if (pedido.getCabecera().getFechaRequerida() != null) {
						fechaRequerida = pedido.getCabecera().getFechaRequerida();
					}
				}

				bw.write("<div class=\"head\">\r\n");
				bw.write("<div><h1>Factura comercial</h1><div class=\"meta\">Origen: " + escaparHtml(nombreXml) + "</div></div>\r\n");
				bw.write("<div class=\"meta\"><b>Cliente:</b> " + escaparHtml(cliente) + "<br><b>Emitido:</b> "
						+ escaparHtml(fechaPedido) + "<br><b>Entrega:</b> " + escaparHtml(fechaRequerida) + "</div>\r\n");
				bw.write("</div>\r\n");
				bw.write("<table><thead><tr><th>Artículo</th><th class=\"num\">Cantidad</th><th class=\"num\">Precio</th><th>Moneda</th><th class=\"num\">Subtotal</th></tr></thead><tbody>\r\n");

				if (pedido.getLineas() != null) {
					for (LineaPedido l : pedido.getLineas()) {
						String moneda = (l.getPrecio() != null) ? l.getPrecio().getMoneda() : "EUR";
						double valor = (l.getPrecio() != null) ? l.getPrecio().getValor() : 0.0;
						bw.write("<tr><td>" + escaparHtml(l.getCodigoArticulo()) + "</td><td class=\"num\">"
								+ l.getCantidad() + "</td><td class=\"num\">"
								+ String.format(Locale.US, "%.2f", valor) + "</td><td>"
								+ escaparHtml(moneda) + "</td><td class=\"num\">"
								+ String.format(Locale.US, "%.2f", l.calcularSubtotal()) + "</td></tr>\r\n");
					}
				}
			} else {
				bw.write("<div class=\"head\">\r\n");
				bw.write("<div><h1>Factura consolidada de lote</h1><div class=\"meta\">Pedidos incluidos: " + pedidos.size() + "</div></div>\r\n");
				bw.write("<div class=\"meta\"><b>Generado en paralelo:</b> " + Runtime.getRuntime().availableProcessors() + " hilos</div>\r\n");
				bw.write("</div>\r\n");
				bw.write("<table><thead><tr><th>Fichero</th><th>Cliente</th><th>Fecha</th><th class=\"num\">Líneas</th><th class=\"num\">Importe EUR</th></tr></thead><tbody>\r\n");

				for (int i = 0; i < pedidos.size(); i++) {
					Pedido p = pedidos.get(i);
					String cli = (p.getCabecera() != null && p.getCabecera().getCliente() != null)
							? p.getCabecera().getCliente().toString()
							: "—";
					String fec = (p.getCabecera() != null && p.getCabecera().getFechaPedido() != null)
							? p.getCabecera().getFechaPedido()
							: "—";
					int numLineas = (p.getLineas() != null) ? p.getLineas().size() : 0;
					bw.write("<tr><td>" + escaparHtml(nombresXml.get(i)) + "</td><td>"
							+ escaparHtml(cli) + "</td><td>"
							+ escaparHtml(fec) + "</td><td class=\"num\">"
							+ numLineas + "</td><td class=\"num\">"
							+ String.format(Locale.US, "%.2f", p.calcularTotal()) + "</td></tr>\r\n");
				}
			}

			bw.write("</tbody></table>\r\n");
			bw.write("<div class=\"totales\">\r\n");
			bw.write("<div class=\"fila\"><span>Base imponible</span><span>" + String.format(Locale.US, "%.2f EUR", base) + "</span></div>\r\n");
			bw.write("<div class=\"fila\"><span>IVA 21%</span><span>" + String.format(Locale.US, "%.2f EUR", iva) + "</span></div>\r\n");
			bw.write("<div class=\"fila total\"><span>Total factura</span><span>" + String.format(Locale.US, "%.2f EUR", total) + "</span></div>\r\n");
			bw.write("</div></div></body></html>\r\n");
			bw.flush();
		}
		System.out.println("Factura generada correctamente en: " + destino.getAbsolutePath());
	}

	private String escaparHtml(String texto) {
		if (texto == null) {
			return "";
		}
		return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	private void abrirUltimaFactura() {
		if (ultimaFactura == null || !ultimaFactura.exists()) {
			JOptionPane.showMessageDialog(this, "Genera primero una factura");
			return;
		}
		try {
			if (Desktop.isDesktopSupported()) {
				Desktop.getDesktop().browse(ultimaFactura.toURI());
			} else {
				JOptionPane.showMessageDialog(this, "Factura guardada en: " + ultimaFactura.getAbsolutePath());
			}
		} catch (IOException ex) {
			ex.printStackTrace();
		}
	}

	private void ejecutarEnSegundoPlano(final Runnable tarea) {
		cambiarEstadoBotones(false);
		Thread hilo = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					tarea.run();
				} finally {
					SwingUtilities.invokeLater(new Runnable() {
						@Override
						public void run() {
							cambiarEstadoBotones(true);
						}
					});
				}
			}
		});
		hilo.start();
	}

	private void cambiarEstadoBotones(boolean activo) {
		btnActualizar.setEnabled(activo);
		btnNuevo.setEnabled(activo);
		btnEliminar.setEnabled(activo);
		btnSeleccionarTodos.setEnabled(activo);
		btnLimpiarSeleccion.setEnabled(activo);
		btnExaminarCarpeta.setEnabled(activo);
		btnGuardarXmlLocal.setEnabled(activo);
		btnGenerarFactura.setEnabled(activo);
		btnAbrirFactura.setEnabled(activo && ultimaFactura != null && ultimaFactura.exists());
		btnEstresHttp.setEnabled(activo);
		btnComparativaLocal.setEnabled(activo);
		btnAmbasPruebas.setEnabled(activo);
		btnCargarCsv.setEnabled(activo);
		lblEstado.setText(activo ? "● Listo" : "● Trabajando...");
		lblEstado.setForeground(activo ? ACCENT_SECONDARY : ACCENT_PRIMARY);
	}

	private void redirigirSalida() {
		OutputStream os = new OutputStream() {
			@Override
			public void write(int b) {
				write(new byte[] { (byte) b }, 0, 1);
			}

			@Override
			public void write(byte[] b, int off, int len) {
				final String texto = new String(b, off, len, StandardCharsets.UTF_8);
				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						areaConsola.append(texto);
						areaConsola.setCaretPosition(areaConsola.getDocument().getLength());
					}
				});
			}
		};
		PrintStream ps = new PrintStream(os, true, StandardCharsets.UTF_8);
		System.setOut(ps);
		System.setErr(ps);
	}

	private JLabel crearItemLeyenda(String texto, Color color) {
		JLabel lbl = new JLabel("■ " + texto);
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lbl.setForeground(color);
		return lbl;
	}

	private void lanzarEstresHttp() {
		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				List<RegistroResultado> resultados = SuiteEstresMain.ejecutarPruebasHttp();
				mostrarResultadosBenchmarkEnUi(resultados);
			}
		});
	}

	private void lanzarComparativaLocal() {
		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				List<RegistroResultado> resultados = SuiteEstresMain.ejecutarComparativaLocal();
				mostrarResultadosBenchmarkEnUi(resultados);
			}
		});
	}

	private void lanzarAmbasPruebas() {
		ejecutarEnSegundoPlano(new Runnable() {
			@Override
			public void run() {
				List<RegistroResultado> http = SuiteEstresMain.ejecutarPruebasHttp();
				mostrarResultadosBenchmarkEnUi(http);
				System.out.println();
				List<RegistroResultado> local = SuiteEstresMain.ejecutarComparativaLocal();
				List<RegistroResultado> todos = new ArrayList<RegistroResultado>(http);
				todos.addAll(local);
				mostrarResultadosBenchmarkEnUi(todos);
			}
		});
	}

	private void mostrarResultadosBenchmarkEnUi(final List<RegistroResultado> resultados) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				actualizarComparativaBenchmark(resultados);
			}
		});
	}

	private void actualizarComparativaBenchmark(List<RegistroResultado> resultados) {
		modeloTablaBenchmark.setRowCount(0);
		if (resultados == null || resultados.isEmpty()) {
			panelGrafica.setResultados(new ArrayList<RegistroResultado>());
			lblResumenBenchmark.setText("Sin datos cargados todavía.");
			return;
		}

		RegistroResultado mejor = null;
		for (RegistroResultado r : resultados) {
			modeloTablaBenchmark.addRow(new Object[] {
					r.getPrueba(),
					r.getHilos(),
					r.getMuestras(),
					r.getMinMs(),
					r.getMaxMs(),
					String.format(Locale.US, "%.2f", r.getMediaMs())
			});
			if (r.getMuestras() > 0 && (mejor == null || r.getMediaMs() < mejor.getMediaMs())) {
				mejor = r;
			}
		}

		panelGrafica.setResultados(resultados);
		if (mejor != null) {
			lblResumenBenchmark.setText(String.format(Locale.US, "Más rápido: %s con %.2f ms de media",
					mejor.getPrueba(), mejor.getMediaMs()));
		}
	}

	private void cargarResultadosDesdeCsv(boolean avisarSiVacio) {
		List<RegistroResultado> todos = new ArrayList<RegistroResultado>();
		leerCsvSiExiste(new File("resultados/estres_http.csv"), todos);
		leerCsvSiExiste(new File("resultados/comparativa_parseo.csv"), todos);

		if (todos.isEmpty()) {
			if (avisarSiVacio) {
				JOptionPane.showMessageDialog(this, "No se encontraron ficheros CSV en la carpeta resultados");
			}
			return;
		}
		actualizarComparativaBenchmark(todos);
	}

	private void leerCsvSiExiste(File fichero, List<RegistroResultado> destino) {
		if (!fichero.exists() || !fichero.isFile()) {
			return;
		}
		try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(fichero), StandardCharsets.UTF_8))) {
			br.readLine();
			String linea = br.readLine();
			while (linea != null) {
				if (!linea.trim().isEmpty()) {
					String[] partes = linea.split(",");
					if (partes.length == 6) {
						String prueba = partes[0].trim();
						int hilos = Integer.parseInt(partes[1].trim());
						int muestras = Integer.parseInt(partes[2].trim());
						long min = Long.parseLong(partes[3].trim());
						long max = Long.parseLong(partes[4].trim());
						double media = Double.parseDouble(partes[5].trim());
						destino.add(new RegistroResultado(prueba, hilos, muestras, min, max, media));
					}
				}
				linea = br.readLine();
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private class PanelGraficaBenchmark extends JPanel {

		private static final long serialVersionUID = 1L;
		private List<RegistroResultado> datos = new ArrayList<RegistroResultado>();

		public PanelGraficaBenchmark() {
			setBackground(BG_SURFACE);
			setPreferredSize(new Dimension(380, 220));
		}

		public void setResultados(List<RegistroResultado> nuevos) {
			this.datos = new ArrayList<RegistroResultado>(nuevos);
			int alto = Math.max(200, 20 + this.datos.size() * 32);
			setPreferredSize(new Dimension(380, alto));
			revalidate();
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

			if (datos.isEmpty()) {
				g2.setFont(FONT_SANS);
				g2.setColor(INK_SECONDARY);
				String msg = "Ejecuta una prueba o carga los CSV para ver la comparativa";
				int anchoMsg = g2.getFontMetrics().stringWidth(msg);
				g2.drawString(msg, Math.max(12, (getWidth() - anchoMsg) / 2), getHeight() / 2);
				g2.dispose();
				return;
			}

			double maxMedia = 1.0;
			for (RegistroResultado r : datos) {
				if (r.getMediaMs() > maxMedia) {
					maxMedia = r.getMediaMs();
				}
			}

			int margenIzq = 12;
			int anchoEtiqueta = 138;
			int anchoValor = 74;
			int altoFila = 32;
			int y = 14;
			int anchoPista = Math.max(60, getWidth() - margenIzq - anchoEtiqueta - anchoValor - 16);

			for (RegistroResultado r : datos) {
				String etiqueta = formatearEtiquetaGrafica(r);
				g2.setFont(FONT_MONO);
				g2.setColor(INK_PRIMARY);
				g2.drawString(etiqueta, margenIzq, y + 15);

				int xBarra = margenIzq + anchoEtiqueta;
				g2.setColor(BG_SUBTLE);
				g2.fillRoundRect(xBarra, y + 3, anchoPista, 14, 6, 6);

				int anchoRelleno = (r.getMediaMs() <= 0) ? 0
						: Math.max(6, (int) Math.round((r.getMediaMs() / maxMedia) * anchoPista));
				g2.setColor(colorPorPrueba(r.getPrueba()));
				g2.fillRoundRect(xBarra, y + 3, anchoRelleno, 14, 6, 6);

				String valorTxt = String.format(Locale.US, "%.2f ms", r.getMediaMs());
				g2.setColor(INK_SECONDARY);
				g2.drawString(valorTxt, xBarra + anchoPista + 10, y + 15);

				y += altoFila;
			}

			g2.dispose();
		}

		private String formatearEtiquetaGrafica(RegistroResultado r) {
			String p = r.getPrueba();
			if (p.startsWith("HTTP_")) {
				return p.replace("HTTP_", "HTTP ") + " x" + r.getHilos();
			}
			if (p.endsWith("_SECUENCIAL")) {
				return p.replace("_SECUENCIAL", " 1 hilo");
			}
			if (p.endsWith("_MULTINUCLEO")) {
				return p.replace("_MULTINUCLEO", " " + r.getHilos() + "h");
			}
			return p;
		}

		private Color colorPorPrueba(String prueba) {
			if (prueba.contains("JAXB")) {
				return ACCENT_PRIMARY;
			}
			if (prueba.contains("DOM")) {
				return ACCENT_SECONDARY;
			}
			return INK_SECONDARY;
		}

	}

	private JPanel crearTarjeta() {
		JPanel tarjeta = new JPanel();
		tarjeta.setBackground(BG_SURFACE);
		Border linea = BorderFactory.createLineBorder(BORDER_HAIRLINE);
		Border margen = BorderFactory.createEmptyBorder(14, 16, 14, 16);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(linea, margen));
		return tarjeta;
	}

	private JTextField crearCampoTexto(String valorInicial) {
		JTextField campo = new JTextField(valorInicial);
		campo.setFont(FONT_SANS);
		campo.setForeground(INK_PRIMARY);
		campo.setBackground(BG_SURFACE);
		campo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_HAIRLINE),
				BorderFactory.createEmptyBorder(5, 8, 5, 8)));
		return campo;
	}

	private JLabel crearEtiquetaCampo(String texto) {
		JLabel lbl = new JLabel(texto);
		lbl.setFont(FONT_BOLD);
		lbl.setForeground(INK_SECONDARY);
		return lbl;
	}

	private JLabel crearKpiLabel(String titulo, String valor, Color colorValor) {
		JLabel lbl = new JLabel(formatearKpi(titulo, valor));
		lbl.setOpaque(true);
		lbl.setBackground(BG_CANVAS);
		lbl.setForeground(colorValor);
		lbl.setFont(FONT_SANS);
		lbl.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_HAIRLINE),
				BorderFactory.createEmptyBorder(6, 10, 6, 10)));
		return lbl;
	}

	private String formatearKpi(String titulo, String valor) {
		return "<html><span style='color:#525B6B;font-size:10px;'>" + titulo + "</span><br><b>" + valor + "</b></html>";
	}

	private void estilizarTabla(JTable tabla) {
		tabla.setFont(FONT_MONO);
		tabla.setForeground(INK_PRIMARY);
		tabla.setBackground(BG_SURFACE);
		tabla.setGridColor(BORDER_HAIRLINE);
		tabla.setRowHeight(26);
		tabla.setShowVerticalLines(false);
		tabla.setSelectionBackground(BG_SUBTLE);
		tabla.setSelectionForeground(INK_PRIMARY);

		JTableHeader header = tabla.getTableHeader();
		header.setFont(FONT_BOLD);
		header.setBackground(BG_CANVAS);
		header.setForeground(INK_SECONDARY);
		header.setReorderingAllowed(false);
	}

	private JButton crearBoton(String texto, final Color normal, final Color hover, Color textoColor) {
		final JButton boton = new JButton(texto) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(getBackground());
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
				g2.dispose();
				super.paintComponent(g);
			}
		};
		boton.setFont(FONT_BOLD);
		boton.setForeground(textoColor);
		boton.setBackground(normal);
		boton.setFocusPainted(false);
		boton.setBorderPainted(false);
		boton.setContentAreaFilled(false);
		boton.setOpaque(false);
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		boton.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (boton.isEnabled()) {
					boton.setBackground(hover);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				boton.setBackground(normal);
			}
		});
		return boton;
	}

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				VentanaCliente ventana = new VentanaCliente();
				ventana.setVisible(true);
			}
		});
	}

}
