package ventarepos;
//CODIGO ACTUAL
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Arrays;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JTextPane;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import javax.swing.text.StyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.print.PrinterJob;
import javax.print.PrintService;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.standard.Destination;
import java.io.File;
import java.awt.Desktop;





class Producto {
    String nombre, sabor, imagenRuta;   
    double preciogrande;
    double  preciomediano;
    double preciochico;
    int cantidadGrande;
int cantidadMediano;
int cantidadChico;
 
    
    
    
    public Producto(String nombre, String sabor, String imagenRuta, double preciogrande, double  preciomediano, double preciochico,int cantidadGrande, int cantidadMediano, int cantidadChico ) {
        this.nombre = nombre;
        this.sabor = sabor;
        this.imagenRuta = imagenRuta;
        this.preciogrande = preciogrande;
        this.preciomediano = preciomediano;
        this.preciochico = preciochico;
        this.cantidadGrande = cantidadGrande;
    this.cantidadMediano = cantidadMediano;
    this.cantidadChico = cantidadChico;

    }

    @Override
    public String toString() {
        return nombre  ;
    }
}

class ItemVenta {
    Producto producto;
    int cantidad;
    String tamaño;


    public ItemVenta(Producto producto, int cantidad, String tamaño) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.tamaño = tamaño;

    }

    public double getSubtotal() {
        switch (tamaño.toLowerCase()) {
            case "grande":
                return producto.preciogrande * cantidad;
            case "mediano":
                return producto.preciomediano * cantidad;
            case "chico":
                return producto.preciochico * cantidad;
            default:
                return 0;
        }
    }


   @Override
    public String toString() {
        return cantidad + " x " + producto.nombre + " (" + tamaño + ") = $" + String.format("%.2f", getSubtotal());
    }
}







class Usuario {
    String nombre;
    String contraseña;
    String rol;

    public Usuario(String nombre, String contraseña, String rol) {
        this.nombre = nombre;
        this.contraseña = contraseña;
        this.rol = rol;
    }

    @Override
    public String toString() {
        return nombre + "," + contraseña + "," + rol;
    }
}










public class Ventarepos extends JFrame {
private Producto[] productos;
private ArrayList<ItemVenta> carrito = new ArrayList<>();  
private ArrayList<ItemVenta> ventasDelDia = new ArrayList<>();
 private String usuario;
    private String rol;
    

    
    
    // Método para calcular el total del carrito
private double calcularTotal() {
    double total = 0;
    for (ItemVenta item : carrito) {
        total += item.getSubtotal();
    }
    return total;
}

    
    
    
    
    
    
    
    
    
    
    
    


//private JPanel centro; // ← esta es la parte blanca
    private JTextArea areaRecibo;
    private Runnable mostrarProductos;
    private Object[] totalDia;
    private JLabel logoLabelActual = null;
    private Object menuLateral;


private void guardarRutaLogo(String ruta) {
    try (FileWriter writer = new FileWriter("config_logo.txt")) {
        writer.write(ruta);
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private void cargarLogoGuardado(JPanel menuLateral) {
    File archivo = new File("config_logo.txt");
    if (archivo.exists()) {
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String ruta = reader.readLine();
            if (ruta != null && new File(ruta).exists()) {
                ImageIcon icono = new ImageIcon(ruta);
                Image imagenEscalada = icono.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                logoLabelActual = new JLabel(new ImageIcon(imagenEscalada));
                logoLabelActual.setAlignmentX(Component.CENTER_ALIGNMENT);
                menuLateral.add(logoLabelActual, 1);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

private String copiarImagen(File origen) throws IOException {
    File carpetaDestino = new File("imagenes");
    if (!carpetaDestino.exists()) carpetaDestino.mkdir();

    String nombreArchivo = origen.getName();
    File destino = new File(carpetaDestino, nombreArchivo);

    try (InputStream in = new FileInputStream(origen);
         OutputStream out = new FileOutputStream(destino)) {
        byte[] buffer = new byte[1024];
        int length;
        while ((length = in.read(buffer)) > 0) {
            out.write(buffer, 0, length);
        }
    }

    return "imagenes/" + nombreArchivo;
}




private void mostrarPedidosClientes() {
    JTextArea areaPedidos = new JTextArea();
    areaPedidos.setEditable(false);
    areaPedidos.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    try (BufferedReader reader = new BufferedReader(new FileReader("pedidos_clientes.txt"))) {
        String linea;
        while ((linea = reader.readLine()) != null) {
            areaPedidos.append(linea + "\n");
        }
    } catch (IOException e) {
        areaPedidos.setText("No hay pedidos guardados o ocurrió un error.");
    }

    JScrollPane scroll = new JScrollPane(areaPedidos);
    JDialog dialogo = new JDialog(this, "Pedidos de Clientes", true);
    dialogo.setSize(600, 400);
    dialogo.setLocationRelativeTo(this);
    dialogo.add(scroll);
    dialogo.setVisible(true);
}









private void agregarBotonConEspacio(JPanel panel, JButton boton, int espacio) {
    panel.add(boton);
    panel.add(Box.createVerticalStrut(espacio));
}




    // 👇 pon esto como atributo en tu clase Ventarepos
private float desplazamiento = 0f;

// Variables para animación
private int x = 20;
private int y = 20;
private int dx = 1; // velocidad en X
private int dy = 1; // velocidad en Y
// 👇 atributos en tu clase Ventarepos
private int cantidadChispas = 50; // cuántas chispas quieres
private int[] chipsX = new int[cantidadChispas];
private int[] chipsY = new int[cantidadChispas];
private int velocidad = 3;





    
    
    public Ventarepos(String usuario, String rol) {
        
        this.usuario = usuario;
        this.rol = rol;

 
         productos = cargarInventario();
    setTitle("🍰 EL PASTEL DE LA ABUELA");
    setSize(900, 960);  // Tamaño de la ventana (puedes ajustar estos valores)
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    // **Deshabilitar la capacidad de maximizar la ventana**
    setResizable(false);  // Esto evitará que la ventana se maximice
 setUndecorated(true);

    
    // Crear los elementos y configurar la ventana como en el código anterior
    Font fuenteMarca = new Font("Segoe Script", Font.PLAIN, 22);

    // 🎨 Colores temáticos
    Color fondoPrincipal = new Color(255, 248, 240); // crema pastel
    Color rosaSuave = new Color(255, 220, 230);      // rosa claro
    Color acentoFresa = new Color(255, 105, 180);    // fresa vibrante
    Color chocolate = new Color(120, 72, 48);        // marrón cálido


   

    
 
    
  // Primero define los estilos
Dimension tamañoBoton = new Dimension(220, 45);
Font fuenteBoton = new Font("Segoe UI Emoji", Font.PLAIN, 16);
Color colorFondoBoton = Color.WHITE;
Color colorTexto = new Color(80, 50, 30);




// Botón Inicio con la misma fuente
JButton btnInicio = new JButton("Inicio");
btnInicio.setPreferredSize(new Dimension(260, 45));
 // ✅ misma fuente que Guardar compra
btnInicio.setBackground(new Color(255, 230, 240)); // rosa pastel
btnInicio.setForeground(new Color(90, 50, 70));    // marrón suave
btnInicio.setFocusPainted(false);

btnInicio.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)),
    BorderFactory.createEmptyBorder(10, 20, 10, 20)
));



btnInicio.setAlignmentX(Component.CENTER_ALIGNMENT);
btnInicio.setCursor(new Cursor(Cursor.HAND_CURSOR));
btnInicio.setHorizontalTextPosition(SwingConstants.RIGHT);
btnInicio.setVerticalTextPosition(SwingConstants.CENTER);
btnInicio.setIconTextGap(12);

// Efecto hover
btnInicio.addMouseListener(new java.awt.event.MouseAdapter() {
    public void mouseEntered(java.awt.event.MouseEvent evt) {
        btnInicio.setBackground(new Color(255, 210, 230)); // más intenso al pasar
    }
    public void mouseExited(java.awt.event.MouseEvent evt) {
        btnInicio.setBackground(new Color(255, 230, 240)); // color original
    }
});

// Acción del botón
btnInicio.addActionListener(e -> {
    new BienvenidaFrame().setVisible(true); // abre la ventana de bienvenida
    dispose(); // cierra la ventana actual
});










        // 🎨 Encabezado principal con estilo pastel
// 👇 dentro de tu clase Ventarepos

// Panel superior personalizado para el encabezado
JPanel panelEncabezado = new JPanel() {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();

        // 🎨 Degradado pastel (rosa → crema)
        GradientPaint gradiente = new GradientPaint(
            0, 0, new Color(255, 204, 229),   // rosa pastel arriba
            0, height, new Color(255, 240, 245) // crema suave abajo
        );
        g2d.setPaint(gradiente);
        g2d.fillRect(0, 0, width, height);

        // Línea decorativa inferior
        g2d.setColor(new Color(220, 180, 200));
        g2d.fillRect(0, height - 5, width, 5);
    }
};
panelEncabezado.setLayout(new BorderLayout());
panelEncabezado.setPreferredSize(new Dimension(0, 100));

// JLabel del encabezado
JLabel encabezado = new JLabel("  EL PASTEL DE LA ABUELA  ");
encabezado.setFont(new Font("Comic Sans MS", Font.BOLD, 36));
encabezado.setHorizontalAlignment(SwingConstants.CENTER);
encabezado.setVerticalAlignment(SwingConstants.CENTER);
encabezado.setForeground(new Color(90, 50, 70)); // marrón chocolate

// Borde decorativo con sombra
encabezado.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createMatteBorder(0, 0, 4, 0, new Color(220, 180, 200)),
    BorderFactory.createEmptyBorder(10, 10, 10, 10)
));

// Añadir encabezado al panel superior
panelEncabezado.add(encabezado, BorderLayout.CENTER);
add(panelEncabezado, BorderLayout.NORTH);

// ⏱️ Animación dinámica del texto (cambio de color)
Timer animacion = new Timer(400, e -> {
    Color actual = encabezado.getForeground();
    if (actual.equals(new Color(90, 50, 70))) {
        encabezado.setForeground(new Color(255, 105, 180)); // fresa vibrante
    } else {
        encabezado.setForeground(new Color(90, 50, 70)); // marrón chocolate
    }
});
animacion.start();


      


// Inicializar posiciones aleatorias (constructor Ventarepos)
for (int i = 0; i < cantidadChispas; i++) {
    chipsX[i] = (int)(Math.random() * 900); // ancho de tu ventana
    chipsY[i] = (int)(Math.random() * 600); // alto del panel
}


// 🎨 Panel lateral con degradado animado

// Panel lateral con degradado y chispas
JPanel menuLateral = new JPanel() {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();

        // Fondo degradado pastel
        GradientPaint gradiente = new GradientPaint(
            0, 0, new Color(255, 220, 230),   // rosa fresa
            0, height, new Color(255, 248, 240) // crema pastel
        );
        g2d.setPaint(gradiente);
        g2d.fillRect(0, 0, width, height);

        // Franja inferior tipo chocolate 🍫
        g2d.setColor(new Color(120, 72, 48));
        g2d.fillRect(0, height - 40, width, 40);

        // Dibujar chispas de chocolate
        g2d.setColor(new Color(90, 50, 30)); // marrón oscuro
        for (int i = 0; i < cantidadChispas; i++) {
            g2d.fillOval(chipsX[i], chipsY[i], 12, 12); // círculos pequeños
        }
    }
};
menuLateral.setLayout(new BoxLayout(menuLateral, BoxLayout.Y_AXIS));
menuLateral.setPreferredSize(new Dimension(900, 600));
menuLateral.setOpaque(false);

// Timer para animar las chispas
Timer timer = new Timer(50, e -> {
    for (int i = 0; i < cantidadChispas; i++) {
        chipsY[i] += velocidad; // caen hacia abajo
        if (chipsY[i] > menuLateral.getHeight()) {
            chipsY[i] = -10; // reinicia arriba
            chipsX[i] = (int)(Math.random() * menuLateral.getWidth()); // nueva posición aleatoria
        }
    }
    menuLateral.repaint();
});
timer.start();





        
        
        
        
        
        JLabel tituloMenu = new JLabel(" MENÚ PRINCIPAL");
    // Tipografía decorativa estilo pastel
tituloMenu.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
    tituloMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
    tituloMenu.setForeground(chocolate);
    menuLateral.add(tituloMenu);
    menuLateral.add(Box.createVerticalStrut(20));
    menuLateral.add(Box.createVerticalStrut(10)); // espacio entre logo y título
menuLateral.add(tituloMenu);
menuLateral.add(Box.createVerticalStrut(20)); // espacio entre título y botones




//menu lateral intento 














JButton[] botones = {
    new JButton(" Generar Compra", new ImageIcon("bt.png")),
    new JButton(" Generar Ticket", new ImageIcon("BTINVE.png")),
    new JButton(" Guardar Ticket", new ImageIcon("BTN PRODUCTOS.png")),
    new JButton(" Stock", new ImageIcon("iconos/inventario.png")),
    new JButton("️ Imprimir Ticket", new ImageIcon("iconos/imprimir.png")),
   
};














    // 🎨 Estilo común para botones
Font fuenteBotonEstilo = new Font("Segoe UI Emoji", Font.PLAIN, 16);
Color fondoBotonEstilo = new Color(255, 230, 240);
Color textoBotonEstilo = new Color(90, 50, 70);


// Agrega botones según el rol
if (rol.equals("Cliente")) {
    // Solo botones permitidos para Cliente
    menuLateral.add(botones[0]); // Generar Ventas
    menuLateral.add(Box.createVerticalStrut(15));
    menuLateral.add(btnInicio);
    
    
    
    // Botón inicio (aplicando mismo estilo)
btnInicio.setPreferredSize(tamañoBoton);

btnInicio.setBackground(fondoBotonEstilo);
btnInicio.setForeground(textoBotonEstilo);
btnInicio.setCursor(new Cursor(Cursor.HAND_CURSOR));



    

    JButton btnGuardarCompra = new JButton(" Guardar compra");
btnGuardarCompra.setPreferredSize(new Dimension(260, 45)); // ya lo tienes
// o incluso 14f
btnGuardarCompra.setBackground(new Color(255, 230, 240)); // rosa pastel
btnGuardarCompra.setForeground(new Color(90, 50, 70));    // marrón suave
btnGuardarCompra.setFocusPainted(false);
//carrito.add(new ItemVenta(p, cantidad, tamaño, precio));


btnGuardarCompra.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)), // sombra inferior
        BorderFactory.createEmptyBorder(10, 20, 10, 20)
    ));




agregarBotonConEspacio(menuLateral, btnInicio, 9);
agregarBotonConEspacio(menuLateral, btnGuardarCompra, 10);







  btnGuardarCompra.setAlignmentX(Component.CENTER_ALIGNMENT);
    btnGuardarCompra.setCursor(new Cursor(Cursor.HAND_CURSOR));
   btnGuardarCompra.setHorizontalTextPosition(SwingConstants.RIGHT);
   btnGuardarCompra.setVerticalTextPosition(SwingConstants.CENTER);
   btnGuardarCompra.setIconTextGap(12);

    // Efecto hover
    btnGuardarCompra.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            btnGuardarCompra.setBackground(new Color(255, 210, 230)); // más intenso al pasar
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            btnGuardarCompra.setBackground(new Color(255, 230, 240)); // color original
        }

    });

    
    
    menuLateral.add(btnInicio);
menuLateral.add(Box.createVerticalStrut(14)); // ← espacio de 20px entre boton 
menuLateral.add(btnGuardarCompra);






btnGuardarCompra.setCursor(new Cursor(Cursor.HAND_CURSOR));
btnGuardarCompra.addActionListener(e -> {
        try {
            File archivo = new File("pedidos_clientes.txt");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
                for (ItemVenta item : carrito) {
                    writer.write(usuario + ": " + item.toString() + "\n");
                }
                writer.write("----\n");
            }
            JOptionPane.showMessageDialog(null, "Compra guardada exitosamente.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error al guardar la compra: " + ex.getMessage());
        }
    });
    menuLateral.add(btnGuardarCompra);

} else if (rol.equals("Vendedor") || rol.equals("Administrador")) {
    // Aquí sí se muestran todos los botones, incluyendo Inventario
    for (JButton boton : botones) {
        menuLateral.add(boton);
        menuLateral.add(Box.createVerticalStrut(15));
    }
    
    Box.createVerticalStrut(15);

    


    // Botón para ver pedidos
JButton btnVerPedidos = new JButton(" Ver compras del cliente reciente");
btnVerPedidos.setPreferredSize(new Dimension(260, 45)); // ya lo tienes
// o incluso 14f
btnVerPedidos.setBackground(new Color(255, 230, 240)); // rosa pastel
btnVerPedidos.setForeground(new Color(90, 50, 70));    // marrón suave
btnVerPedidos.setFocusPainted(false);

btnVerPedidos.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)), // sombra inferior
        BorderFactory.createEmptyBorder(10, 20, 10, 20)
    ));

 btnVerPedidos.setAlignmentX(Component.CENTER_ALIGNMENT);
   btnVerPedidos.setCursor(new Cursor(Cursor.HAND_CURSOR));
   btnVerPedidos.setHorizontalTextPosition(SwingConstants.RIGHT);
   btnVerPedidos.setVerticalTextPosition(SwingConstants.CENTER);
   btnVerPedidos.setIconTextGap(12);

    // Efecto hover
    btnVerPedidos.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
           btnVerPedidos.setBackground(new Color(255, 210, 230)); // más intenso al pasar
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            btnVerPedidos.setBackground(new Color(255, 230, 240)); // color original
        }

    });
    
    
    
    
    

btnVerPedidos.addActionListener(e -> mostrarPedidosClientes());


    
    menuLateral.add(Box.createVerticalStrut(10));
    menuLateral.add(btnVerPedidos);

    // Botón para guardar compra
JButton btnGuardarCompra = new JButton(" Guardar compra");
btnGuardarCompra.setPreferredSize(new Dimension(260, 45)); // igual que btnInicio

btnGuardarCompra.setBackground(new Color(255, 230, 240)); // rosa pastel
btnGuardarCompra.setForeground(new Color(90, 50, 70));    // marrón suave
btnGuardarCompra.setFocusPainted(false);

// Borde con sombra inferior y padding interno
btnGuardarCompra.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)),
    BorderFactory.createEmptyBorder(10, 20, 10, 20)
));

btnGuardarCompra.setAlignmentX(Component.CENTER_ALIGNMENT);
btnGuardarCompra.setCursor(new Cursor(Cursor.HAND_CURSOR));
btnGuardarCompra.setHorizontalTextPosition(SwingConstants.RIGHT);
btnGuardarCompra.setVerticalTextPosition(SwingConstants.CENTER);
btnGuardarCompra.setIconTextGap(12);

// Efecto hover
btnGuardarCompra.addMouseListener(new java.awt.event.MouseAdapter() {
    public void mouseEntered(java.awt.event.MouseEvent evt) {
        btnGuardarCompra.setBackground(new Color(255, 210, 230)); // más intenso al pasar
    }
    public void mouseExited(java.awt.event.MouseEvent evt) {
        btnGuardarCompra.setBackground(new Color(255, 230, 240)); // color original
    }
});



agregarBotonConEspacio(menuLateral, btnInicio, 14);
agregarBotonConEspacio(menuLateral, btnGuardarCompra, 14);


btnGuardarCompra.addActionListener(e -> {

        try {
            File archivo = new File("ticket_cliente.txt");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
                writer.write(areaRecibo.getText());
            }
            JOptionPane.showMessageDialog(null, "Compra guardada exitosamente en ticket_cliente.txt");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error al guardar la compra: " + ex.getMessage());
        }
    });

// Botón inicio (aplicando mismo estilo)
btnInicio.setPreferredSize(tamañoBoton);
btnInicio.setFont(fuenteBotonEstilo);
btnInicio.setBackground(fondoBotonEstilo);
btnInicio.setForeground(textoBotonEstilo);
btnInicio.setFocusPainted(false);
btnInicio.setCursor(new Cursor(Cursor.HAND_CURSOR));






    menuLateral.add(Box.createVerticalStrut(10));
    menuLateral.add(btnGuardarCompra);
    menuLateral.add(btnInicio);
}










cargarLogoGuardado(menuLateral);


menuLateral.setTransferHandler(new TransferHandler() {
    @Override
    public boolean canImport(TransferSupport support) {
        return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
    }

    @Override
    public boolean importData(TransferSupport support) {
        if (!canImport(support)) return false;

        try {
            Transferable t = support.getTransferable();
            java.util.List<File> archivos = (java.util.List<File>) t.getTransferData(DataFlavor.javaFileListFlavor);

            for (File archivo : archivos) {
                if (archivo.getName().toLowerCase().matches(".*\\.(png|jpg|jpeg|gif|bmp)$")) {
                    ImageIcon icono = new ImageIcon(archivo.getAbsolutePath());
                    Image imagenEscalada = icono.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                    ImageIcon iconoEscalado = new ImageIcon(imagenEscalada);

                    if (logoLabelActual != null) {
                        menuLateral.remove(logoLabelActual);
                    }

                    logoLabelActual = new JLabel(iconoEscalado);
                    logoLabelActual.setAlignmentX(Component.CENTER_ALIGNMENT);
                    menuLateral.add(logoLabelActual, 1);
                    menuLateral.add(Box.createVerticalStrut(0)); // ← espacio debajo del logo
                    menuLateral.revalidate();
                    menuLateral.repaint();

                    try {
    String rutaRelativa = copiarImagen(archivo);
    guardarRutaLogo(rutaRelativa);
} catch (IOException ex) {
    JOptionPane.showMessageDialog(menuLateral, "Error al copiar imagen: " + ex.getMessage());
}

                    break;
                }
            }
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }
});











for (JButton boton : botones) {
   // o incluso 14f
 // tipografía personalizada
   boton.setPreferredSize(new Dimension(260, 45)); // ya lo tienes
   boton.setMaximumSize(new Dimension(260, 50));   // evita que se encoja

    boton.setBackground(new Color(255, 230, 240)); // rosa pastel
    boton.setForeground(new Color(90, 50, 70));    // marrón suave
    boton.setFocusPainted(false);
    boton.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)), // sombra inferior
        BorderFactory.createEmptyBorder(10, 20, 10, 20)
    ));
    boton.setAlignmentX(Component.CENTER_ALIGNMENT);
    boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    boton.setHorizontalTextPosition(SwingConstants.RIGHT);
    boton.setVerticalTextPosition(SwingConstants.CENTER);
    boton.setIconTextGap(12);

    // Efecto hover
    boton.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            boton.setBackground(new Color(255, 210, 230)); // más intenso al pasar
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            boton.setBackground(new Color(255, 230, 240)); // color original
        }
    });

    
}



       
        add(menuLateral, BorderLayout.WEST);
        
        
        
        // Solo mostrar el botón si el rol es Vendedor o Administrador
if (rol.equals("Vendedor") || rol.equals("Administrador")) {
    JButton botonActualizar = new JButton( "Actualizar stock" );
    botonActualizar.setAlignmentX(Component.CENTER_ALIGNMENT); 
    menuLateral.add(botonActualizar);
    menuLateral.add(Box.createVerticalStrut(4)); 
    botonActualizar.setMaximumSize(new Dimension(240, 50));
    botonActualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // ✅ Aplicamos el mismo estilo que Guardar compra
    botonActualizar.setPreferredSize(new Dimension(260, 45)); 
     // misma fuente que Guardar compra
    botonActualizar.setBackground(new Color(255, 230, 240)); // rosa pastel
    botonActualizar.setForeground(new Color(90, 50, 70));    // marrón suave
    botonActualizar.setFocusPainted(false);

    // Borde con sombra inferior y padding interno
    botonActualizar.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)),
        BorderFactory.createEmptyBorder(10, 20, 10, 20)
    ));

    agregarBotonConEspacio(menuLateral, botonActualizar, 21);
    

    // Hover (manteniendo tu efecto)
    botonActualizar.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            botonActualizar.setBackground(new Color(255, 210, 230));
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            botonActualizar.setBackground(fondoBotonEstilo); // vuelve al estilo base
        }
    });

    botonActualizar.addActionListener(e2 -> {
        if (productos == null || productos.length == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos disponibles.");
            return;
        }


        // Panel personalizado con todos los campos en una sola ventana
       // Panel personalizado con diseño
JPanel panel = new JPanel(new GridLayout(3, 2, 12, 12));
panel.setBackground(new Color(255, 245, 250)); // Fondo pastel
panel.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(200, 150, 180), 2, true),
    BorderFactory.createEmptyBorder(15, 15, 15, 15)
));

// Fuente y color para etiquetas
Font fuenteEtiqueta = new Font("Segoe UI", Font.BOLD, 16);


// Combo de productos
JLabel lblProducto = new JLabel("Producto:");
lblProducto.setFont(fuenteEtiqueta);
lblProducto.setForeground(colorTexto);

JComboBox<String> comboProductos = new JComboBox<>();
for (Producto p : productos) {
    comboProductos.addItem(p.nombre);
}
comboProductos.setBackground(Color.WHITE);
comboProductos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
comboProductos.setBorder(BorderFactory.createLineBorder(new Color(200, 150, 180), 1, true));

// Combo de tamaños
JLabel lblTamaño = new JLabel("Tamaño:");
lblTamaño.setFont(fuenteEtiqueta);
lblTamaño.setForeground(colorTexto);

JComboBox<String> comboTamaño = new JComboBox<>(new String[]{"Grande", "Mediano", "Chico"});
comboTamaño.setBackground(Color.WHITE);
comboTamaño.setFont(new Font("Segoe UI", Font.PLAIN, 14));
comboTamaño.setBorder(BorderFactory.createLineBorder(new Color(200, 150, 180), 1, true));

// Campo de cantidad
JLabel lblCantidad = new JLabel("Cantidad:");
lblCantidad.setFont(fuenteEtiqueta);
lblCantidad.setForeground(colorTexto);

JTextField txtCantidad = new JTextField();
txtCantidad.setFont(new Font("Segoe UI", Font.PLAIN, 14));
txtCantidad.setBorder(BorderFactory.createLineBorder(new Color(200, 150, 180), 1, true));

// Agregar al panel
panel.add(lblProducto); panel.add(comboProductos);
panel.add(lblTamaño); panel.add(comboTamaño);
panel.add(lblCantidad); panel.add(txtCantidad);

// Mostrar en JOptionPane con título estilizado
int result = JOptionPane.showConfirmDialog(
    this,
    panel,
    "🍩 Actualizar Inventario",
    JOptionPane.OK_CANCEL_OPTION,
    JOptionPane.PLAIN_MESSAGE
);

        if (result == JOptionPane.OK_OPTION) {
            String productoSeleccionado = (String) comboProductos.getSelectedItem();
            String tamañoSeleccionado = (String) comboTamaño.getSelectedItem();
            String entrada = txtCantidad.getText().trim();

            if (entrada.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se ingresó ninguna cantidad.");
                return;
            }

            try {
                int cantidad = Integer.parseInt(entrada);
                if (cantidad > 0) {
                    for (Producto p : productos) {
                        if (p.nombre.equals(productoSeleccionado)) {
                            switch (tamañoSeleccionado.toLowerCase()) {
                                case "grande":
                                    p.cantidadGrande += cantidad;
                                    break;
                                case "mediano":
                                    p.cantidadMediano += cantidad;
                                    break;
                                case "chico":
                                    p.cantidadChico += cantidad;
                                    break;
                            }
                            guardarInventario();
                            JOptionPane.showMessageDialog(this, "Inventario actualizado correctamente.");
                            break;
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Cantidad inválida.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Entrada no válida.");
            }
        }
    });
}






//codigo para agragar ma sproductos en mi interfaz
JButton botonAgregarProducto = new JButton(" Agregar producto"); 
botonAgregarProducto.setFont(new Font("Segoe UI", Font.BOLD, 16)); // fuente más grande
botonAgregarProducto.setBackground(new Color(180, 120, 220));      // morado más vivo
botonAgregarProducto.setForeground(Color.WHITE);                   // texto blanco
botonAgregarProducto.setFocusPainted(false);                       // sin borde de foco
botonAgregarProducto.setCursor(new Cursor(Cursor.HAND_CURSOR));    // cursor tipo mano
botonAgregarProducto.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(150, 100, 200), 2, true), // borde redondeado
    BorderFactory.createEmptyBorder(10, 20, 10, 20)                    // padding interno
));

// 🔹 Efecto hover (cambia color al pasar el mouse)
botonAgregarProducto.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseEntered(java.awt.event.MouseEvent evt) {
        botonAgregarProducto.setBackground(new Color(160, 90, 200)); // más oscuro
    }
    @Override
    public void mouseExited(java.awt.event.MouseEvent evt) {
        botonAgregarProducto.setBackground(new Color(180, 120, 220)); // vuelve al original
    }
});


botonAgregarProducto.addActionListener(e -> {
    JTextField nombre = new JTextField();

    // Lista de sabores
    String[] sabores = {
        "Café", "Cajeta", "Capuchino", "Caramelo", "Carlos V", "Chocolate", "Chocolate Kinder",
        "Chocolate blanco", "Coco", "Durazno", "Elote", "Ferrero", "Fresa", "Flan", "Frutos rojos",
        "Gancito", "Hersey`S", "Limón", "Magnum", "Manzana", "Mazapan", "Milky way", "Moka",
        "Naranja", "Nutella", "O`reo", "Piña", "Platano", "Queso", "Tres Leches", "Trufas",
        "Uva", "Vainilla", "Vetvel", "Zanahoria", "Zarzamora"
    };

    // Ordenar alfabéticamente
    java.util.Arrays.sort(sabores);

    // Crear combo con sabores ordenados
    JComboBox<String> comboSabor = new JComboBox<>(sabores);


    JTextField precioGrande = new JTextField();
    JTextField cantidadGrande = new JTextField();
    JTextField precioMediano = new JTextField(); 
    JTextField cantidadMediano = new JTextField();
    JTextField precioChico = new JTextField();
    JTextField cantidadChico = new JTextField();

    JLabel imagenLabel = new JLabel("Arrastra aquí la imagen", SwingConstants.CENTER);
    imagenLabel.setBorder(BorderFactory.createDashedBorder(Color.GRAY));
    imagenLabel.setPreferredSize(new Dimension(200, 150));
    imagenLabel.setOpaque(true);
    imagenLabel.setBackground(new Color(255, 230, 240));
    imagenLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));

    final String[] imagenRuta = {""};
    imagenLabel.setTransferHandler(new TransferHandler() {
        public boolean canImport(TransferSupport support) {
            return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
        }
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) return false;
            try {
                Transferable t = support.getTransferable();
                java.util.List<File> files = (java.util.List<File>) t.getTransferData(DataFlavor.javaFileListFlavor);
                if (!files.isEmpty()) {
                    File file = files.get(0);
                    imagenRuta[0] = file.getAbsolutePath();
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                    Image img = icon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
                    imagenLabel.setIcon(new ImageIcon(img));
                    imagenLabel.setText("");
                    return true;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error al cargar imagen: " + ex.getMessage());
            }
            return false;
        }
    });

    // Panel principal
    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
    panel.setBackground(new Color(255, 245, 255)); // fondo pastel
    panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    Font fuente = new Font("Segoe UI", Font.PLAIN, 14);
    nombre.setFont(fuente);
    precioGrande.setFont(fuente);
    cantidadGrande.setFont(fuente);
    precioMediano.setFont(fuente);
    cantidadMediano.setFont(fuente);
    precioChico.setFont(fuente);
    cantidadChico.setFont(fuente);
    comboSabor.setFont(fuente);

    panel.add(new JLabel("Nombre:")); panel.add(nombre);
    panel.add(new JLabel("Sabor:")); panel.add(comboSabor);
    panel.add(new JLabel("Precio Grande:")); panel.add(precioGrande);
    panel.add(new JLabel("Cantidad a ingresar del Grande:")); panel.add(cantidadGrande);
    panel.add(new JLabel("Precio Mediano:")); panel.add(precioMediano);
    panel.add(new JLabel("Cantidad a ingresar del Mediano:")); panel.add(cantidadMediano);
    panel.add(new JLabel("Precio Chico:")); panel.add(precioChico);
    panel.add(new JLabel("Cantidad a ingresar del Chico:")); panel.add(cantidadChico);
    panel.add(new JLabel("Imagen del producto:")); panel.add(imagenLabel);

    // 🔹 Forzar ventana más grande con JScrollPane
    panel.setPreferredSize(new Dimension(600, 400));
    JScrollPane scrollPane = new JScrollPane(panel);
    scrollPane.setPreferredSize(new Dimension(650, 450));

    // 🔹 Personalizar botones del JOptionPane
    UIManager.put("OptionPane.okButtonText", " Guardar");
    UIManager.put("OptionPane.cancelButtonText", " Cancelar");
    UIManager.put("Button.background", new Color(200, 160, 220));
    UIManager.put("Button.foreground", Color.WHITE);
    UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));

    int resultado = JOptionPane.showConfirmDialog(
        null,
        scrollPane,
        "Agregar nuevo producto",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (resultado == JOptionPane.OK_OPTION) {
        try {
            if (nombre.getText().trim().isEmpty()) throw new Exception("Nombre inválido");
            if (comboSabor.getSelectedItem() == null) throw new Exception("Sabor inválido");
            if (precioGrande.getText().trim().isEmpty() || cantidadGrande.getText().trim().isEmpty()) throw new Exception("Datos de grande incompletos");
            if (precioMediano.getText().trim().isEmpty() || cantidadMediano.getText().trim().isEmpty()) throw new Exception("Datos de mediano incompletos");
            if (precioChico.getText().trim().isEmpty() || cantidadChico.getText().trim().isEmpty()) throw new Exception("Datos de chico incompletos");
            if (imagenRuta[0].isEmpty()) throw new Exception("No se seleccionó imagen");

            Producto nuevo = new Producto(
                nombre.getText().trim(),
                (String) comboSabor.getSelectedItem(),
                imagenRuta[0],
                Double.parseDouble(precioGrande.getText().trim()),
                Double.parseDouble(precioMediano.getText().trim()),
                Double.parseDouble(precioChico.getText().trim()),
                Integer.parseInt(cantidadGrande.getText().trim()),
                Integer.parseInt(cantidadMediano.getText().trim()),
                Integer.parseInt(cantidadChico.getText().trim())
            );

            productos = Arrays.copyOf(productos, productos.length + 1);
            productos[productos.length - 1] = nuevo;
            guardarInventario();
            mostrarProductos.run();
            JOptionPane.showMessageDialog(null, "Producto agregado exitosamente.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }
});





guardarInventario();

       
//codigo finalizado    





        areaRecibo = new JTextArea();
        areaRecibo.setEditable(false);
        areaRecibo.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaRecibo.setBackground(new Color(255, 255, 240));
        JScrollPane scroll = new JScrollPane(areaRecibo);
        scroll.setBorder(BorderFactory.createTitledBorder("TICKET"));
        add(scroll, BorderLayout.CENTER);

        
        
        productos = cargarInventario();
        if (productos == null) {
          productos = new Producto[]{
    new Producto("Brownie", "Chocolate", "tar.png", 35, 30, 25, 10, 8, 5),
    new Producto("Cannoli Relleno", "Vainilla", "maca.png", 40, 35, 30, 12, 10, 8),
    new Producto("Chocoflan", "Chocolate", "pasteli.png", 45, 40, 35, 6, 5, 4),
    new Producto("Tarta", "Fresa", "rosq.png", 55, 50, 45, 4, 3, 2),
    new Producto("Cupcake", "Vainilla", "pas.png", 30, 25, 20, 20, 15, 10),
    new Producto("Pastel de mil hojas", "Vainilla", "pas.png", 30, 25, 20, 15, 12, 8),
};


        }
   

        botones[0].addActionListener(e -> {
 
          JPanel panelPrincipal = new JPanel(new BorderLayout());
    JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panelBusqueda.add(botonAgregarProducto);



            
           
          
            
           // 🎨 Panel de búsqueda con estilo pastel

panelBusqueda.setBackground(new Color(255, 240, 245)); // rosa pastel
panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(220, 180, 200), 2, true),
    BorderFactory.createEmptyBorder(10, 10, 10, 10)
));

// 🔹 Etiqueta con estilo
JLabel etiquetaBusqueda = new JLabel(" Buscar producto:");
etiquetaBusqueda.setFont(new Font("Segoe UI", Font.BOLD, 14));
etiquetaBusqueda.setForeground(new Color(120, 72, 48)); // marrón chocolate

// 🔹 Campo de texto con diseño pastel
JTextField campoBusqueda = new JTextField(20);
campoBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
campoBusqueda.setBackground(new Color(255, 250, 250));
campoBusqueda.setForeground(new Color(80, 50, 30));
campoBusqueda.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(220, 180, 200), 2, true),
    BorderFactory.createEmptyBorder(5, 5, 5, 5)
));

// 🔹 Botón Buscar con efecto pastel
JButton botonBuscar = new JButton("Buscar");
botonBuscar.setFont(new Font("Segoe UI", Font.BOLD, 14));
botonBuscar.setBackground(new Color(200, 160, 220)); // morado suave
botonBuscar.setForeground(Color.WHITE);
botonBuscar.setFocusPainted(false);
botonBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
botonBuscar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

// Efecto hover/click
botonBuscar.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseEntered(java.awt.event.MouseEvent evt) {
        botonBuscar.setBackground(new Color(180, 120, 200)); // hover
    }
    @Override
    public void mouseExited(java.awt.event.MouseEvent evt) {
        botonBuscar.setBackground(new Color(200, 160, 220)); // normal
    }
    @Override
    public void mousePressed(java.awt.event.MouseEvent evt) {
        botonBuscar.setBackground(new Color(150, 90, 180)); // click
    }
    @Override
    public void mouseReleased(java.awt.event.MouseEvent evt) {
        botonBuscar.setBackground(new Color(180, 120, 200)); // regresa a hover
    }
});

// 🔹 Agregar componentes al panel
panelBusqueda.add(etiquetaBusqueda);
panelBusqueda.add(campoBusqueda);
panelBusqueda.add(botonBuscar);




// 🔹 Agregar panel al principal
panelPrincipal.add(panelBusqueda, BorderLayout.NORTH);
            
            
            
            
            
            
            
            
            
            
            // ✅ Conectar búsqueda al botón y al Enter
botonBuscar.addActionListener(ev -> {
    if (mostrarProductos != null) mostrarProductos.run();
});
campoBusqueda.addActionListener(ev -> {
    if (mostrarProductos != null) mostrarProductos.run();
});

            
            
            JPanel panelProductos = new JPanel(new GridLayout(10, 2, 10, 10));
            panelProductos.setBackground(Color.WHITE);
            panelProductos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JScrollPane scrollProductos = new JScrollPane(panelProductos);
            panelPrincipal.add(scrollProductos, BorderLayout.CENTER);
            
            
            
            
            
            
            
            
            
            //codigo para guardar compras
            
            JButton botonGuardarCompra = new JButton("💾 Guardar compra");
botonGuardarCompra.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
botonGuardarCompra.setBackground(new Color(255, 230, 240));
botonGuardarCompra.setForeground(new Color(90, 50, 70));

botonGuardarCompra.setFocusPainted(false);
botonGuardarCompra.setCursor(new Cursor(Cursor.HAND_CURSOR));

            
            
     

            
            cargarInventario(); // ✅ Carga productos al iniciar


          
             mostrarProductos = () -> {
                
                Window ventana = SwingUtilities.getWindowAncestor(panelProductos);
if (ventana instanceof JFrame) {
    ((JFrame) ventana).setExtendedState(JFrame.MAXIMIZED_BOTH);
}
panelProductos.removeAll();
                
                String filtro = campoBusqueda.getText().trim().toLowerCase();
                
                
                
                panelProductos.setLayout(new GridLayout(0, 6, 20, 20)); // numero  columnas 
panelProductos.setBackground(new Color(255, 250, 255));



                
                for (Producto p : productos) {
                    if (filtro.isEmpty() || p.nombre.toLowerCase().contains(filtro)) {
                       JPanel tarjeta = new JPanel();
tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
tarjeta.setBorder(BorderFactory.createCompoundBorder(      
    BorderFactory.createMatteBorder(2, 2, 4, 2, new Color(220, 190, 210)), // sombra inferior
    BorderFactory.createEmptyBorder(10, 10, 10, 10)              
));
tarjeta.setBackground(new Color(255, 240, 245)); // rosa pastel

// 🔹 Tamaño fijo para que no se achiquen
Dimension tamañoTarjeta = new Dimension(180, 250); 
tarjeta.setPreferredSize(tamañoTarjeta);
tarjeta.setMaximumSize(tamañoTarjeta);
tarjeta.setMinimumSize(tamañoTarjeta);

                        
                        
                        if (p.imagenRuta != null && !p.imagenRuta.isEmpty()) {
    File archivo = new File(p.imagenRuta);
    if (archivo.exists() && archivo.isFile()) {
        try {
            ImageIcon icono = new ImageIcon(p.imagenRuta);
            Image imagenEscalada = icono.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            JLabel imagen = new JLabel(new ImageIcon(imagenEscalada));
            imagen.setAlignmentX(Component.CENTER_ALIGNMENT);
            tarjeta.add(imagen);
        } catch (Exception ex) {
            tarjeta.add(new JLabel("Error al cargar imagen"));
        }
    } else {
        tarjeta.add(new JLabel("Imagen no encontrada"));
    }
} else {
    tarjeta.add(new JLabel("Sin imagen"));
}

                        
                        
                        
                        JLabel etiqueta = new JLabel(p.toString());
                        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
                        tarjeta.add(etiqueta);
                        
                        JButton botonAgregar = new JButton("Comprar");
botonAgregar.setAlignmentX(Component.CENTER_ALIGNMENT);
botonAgregar.setBackground(new Color(200, 160, 220)); // morado suave
botonAgregar.setForeground(Color.WHITE);
botonAgregar.setFont(new Font("Segoe UI", Font.BOLD, 14));
botonAgregar.setFocusPainted(false);
botonAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));

botonAgregar.addActionListener(ev -> {
    // ✅ Crear diálogo con estilo pastel
    JDialog dialogo = new JDialog(Ventarepos.this, "🛒 Agregar al carrito", true);
    dialogo.setLayout(new GridLayout(0, 2, 10, 10));
    dialogo.getContentPane().setBackground(new Color(255, 240, 245)); // rosa pastel
    dialogo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    dialogo.setSize(400, 200);
    dialogo.setLocationRelativeTo(Ventarepos.this);

    // 🔹 Etiquetas con estilo
    JLabel lblTamaño = new JLabel("Tamaño:");
    lblTamaño.setFont(new Font("Segoe UI", Font.BOLD, 14));
    lblTamaño.setForeground(new Color(120, 72, 48)); // marrón chocolate

    JLabel lblCantidad = new JLabel("Cantidad:");
    lblCantidad.setFont(new Font("Segoe UI", Font.BOLD, 14));
    lblCantidad.setForeground(new Color(120, 72, 48));

    // 🔹 ComboBox con diseño pastel
    String[] tamaños = {"Chico", "Mediano", "Grande"};
    JComboBox<String> comboTamaño = new JComboBox<>(tamaños);
    comboTamaño.setBackground(new Color(255, 250, 250));
    comboTamaño.setForeground(new Color(80, 50, 30));
    comboTamaño.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    // 🔹 Campo cantidad con diseño pastel
    JTextField campoCantidad = new JTextField();
    campoCantidad.setBackground(new Color(255, 250, 250));
    campoCantidad.setForeground(new Color(80, 50, 30));
    campoCantidad.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    campoCantidad.setBorder(BorderFactory.createLineBorder(new Color(220, 180, 200), 2));

    // 🔹 Botón aceptar con estilo pastel
    JButton botonAceptar = new JButton("Agregar");
    botonAceptar.setFont(new Font("Segoe UI", Font.BOLD, 14));
    botonAceptar.setBackground(new Color(200, 160, 220));
    botonAceptar.setForeground(Color.WHITE);
    botonAceptar.setFocusPainted(false);
    botonAceptar.setCursor(new Cursor(Cursor.HAND_CURSOR));
    botonAceptar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

    // Hover/click
    botonAceptar.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            botonAceptar.setBackground(new Color(180, 120, 200));
        }
        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            botonAceptar.setBackground(new Color(200, 160, 220));
        }
        @Override
        public void mousePressed(java.awt.event.MouseEvent evt) {
            botonAceptar.setBackground(new Color(150, 90, 180));
        }
        @Override
        public void mouseReleased(java.awt.event.MouseEvent evt) {
            botonAceptar.setBackground(new Color(180, 120, 200));
        }
    });

    // Acción de agregar
    botonAceptar.addActionListener(ev2 -> {
        try {
            int cantidad = Integer.parseInt(campoCantidad.getText().trim());
            String tamañoSeleccionado = (String) comboTamaño.getSelectedItem();

            if (cantidad > 0) {
                boolean suficiente = false;
                switch (tamañoSeleccionado.toLowerCase()) {
                    case "grande":
                        if (p.cantidadGrande >= cantidad) { p.cantidadGrande -= cantidad; suficiente = true; }
                        break;
                    case "mediano":
                        if (p.cantidadMediano >= cantidad) { p.cantidadMediano -= cantidad; suficiente = true; }
                        break;
                    case "chico":
                        if (p.cantidadChico >= cantidad) { p.cantidadChico -= cantidad; suficiente = true; }
                        break;
                }

                if (suficiente) {
                    carrito.add(new ItemVenta(p, cantidad, tamañoSeleccionado));

                    // 🎨 JOptionPane pastel
                    UIManager.put("OptionPane.background", new Color(255, 240, 245));
                    UIManager.put("Panel.background", new Color(255, 240, 245));
                    UIManager.put("OptionPane.messageForeground", new Color(120, 72, 48));
                    UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.BOLD, 14));
                    UIManager.put("Button.background", new Color(200, 160, 220));
                    UIManager.put("Button.foreground", Color.WHITE);

                    JOptionPane.showMessageDialog(
    Ventarepos.this,
    cantidad + " " + p.nombre + 
    " (tamaño: " + tamañoSeleccionado + ") agregadas al carrito.",
    "Carrito actualizado 🛒",
    JOptionPane.INFORMATION_MESSAGE
);


                    guardarInventario();
                    mostrarProductos.run();
                    dialogo.dispose();
                } else {
                    // 🎨 Mensaje pastel de stock insuficiente
                    UIManager.put("OptionPane.background", new Color(255, 240, 245));
                    UIManager.put("Panel.background", new Color(255, 240, 245));
                    UIManager.put("OptionPane.messageForeground", new Color(120, 72, 48));
                    UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.BOLD, 14));
                    UIManager.put("Button.background", new Color(200, 160, 220));
                    UIManager.put("Button.foreground", Color.WHITE);

                    JOptionPane.showMessageDialog(
                        dialogo,
                        " No hay suficiente stock disponible.",
                        "Inventario insuficiente ",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        } catch (NumberFormatException ex) {
            // 🎨 Mensaje pastel de cantidad inválida
            UIManager.put("OptionPane.background", new Color(255, 240, 245));
            UIManager.put("Panel.background", new Color(255, 240, 245));
            UIManager.put("OptionPane.messageForeground", new Color(120, 72, 48));
            UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("Button.background", new Color(200, 160, 220));
            UIManager.put("Button.foreground", Color.WHITE);

            JOptionPane.showMessageDialog(
                dialogo,
                "❌ Cantidad inválida.",
                "Error de entrada ",
                JOptionPane.ERROR_MESSAGE
            );
        }
    });

    // Agregar componentes al diálogo
    dialogo.add(lblTamaño);
    dialogo.add(comboTamaño);
    dialogo.add(lblCantidad);
    dialogo.add(campoCantidad);
    dialogo.add(new JLabel()); // espacio vacío
    dialogo.add(botonAceptar);

    dialogo.setVisible(true);
});



                        
                        
                        
                        botonAgregar.setAlignmentX(Component.CENTER_ALIGNMENT);
                        botonAgregar.setBackground(new Color(200, 160, 220)); // morado suave
botonAgregar.setForeground(Color.WHITE);              // texto blanco

                        
               
                                
                   
                        
                        tarjeta.add(botonAgregar);
                        tarjeta.add(Box.createVerticalStrut(10)); // espacio de 10 píxeles

                        guardarInventario();
                        
                        
                        
                        
                        
                       JButton botonEliminar = new JButton("️ Eliminar");
botonEliminar.setAlignmentX(Component.CENTER_ALIGNMENT);
botonEliminar.setBackground(new Color(200, 160, 220)); // morado suave
botonEliminar.setForeground(Color.WHITE);
botonEliminar.setFont(new Font("Segoe UI", Font.BOLD, 14));
botonEliminar.setFocusPainted(false);
botonEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));

// Efecto hover/click
botonEliminar.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseEntered(java.awt.event.MouseEvent evt) {
        botonEliminar.setBackground(new Color(180, 120, 200));
    }
    @Override
    public void mouseExited(java.awt.event.MouseEvent evt) {
        botonEliminar.setBackground(new Color(200, 160, 220));
    }
    @Override
    public void mousePressed(java.awt.event.MouseEvent evt) {
        botonEliminar.setBackground(new Color(150, 90, 180));
    }
    @Override
    public void mouseReleased(java.awt.event.MouseEvent evt) {
        botonEliminar.setBackground(new Color(180, 120, 200));
    }
});

botonEliminar.addActionListener(ev -> {
    // 🎨 Aplicar diseño pastel a JOptionPane
    UIManager.put("OptionPane.background", new Color(255, 240, 245)); // fondo rosa pastel
    UIManager.put("Panel.background", new Color(255, 240, 245));
    UIManager.put("OptionPane.messageForeground", new Color(120, 72, 48)); // marrón chocolate
    UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.BOLD, 14));
    UIManager.put("Button.background", new Color(200, 160, 220)); // morado suave
    UIManager.put("Button.foreground", Color.WHITE);
    UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));

    int confirmacion = JOptionPane.showConfirmDialog(
            Ventarepos.this,
            "¿Estás seguro de que deseas eliminar el producto \"" + p.nombre + "\"?",
            "🗑️ Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
    );

    if (confirmacion == JOptionPane.YES_OPTION) {
        ArrayList<Producto> lista = new ArrayList<>(Arrays.asList(productos));
        lista.remove(p);
        productos = lista.toArray(new Producto[0]);
        guardarInventario();

        JOptionPane.showMessageDialog(
            Ventarepos.this,
            " Producto eliminado correctamente.",
            "Éxito en la repostería 🍩",
            JOptionPane.INFORMATION_MESSAGE
        );

        mostrarProductos.run(); // ✅ refresca la vista
    }
    guardarInventario();
    mostrarProductos.run();
});

                        tarjeta.add(botonEliminar);
                        
                        tarjeta.add(Box.createVerticalStrut(10)); // espacio de 10 píxeles

                        
                       
                        
                        panelProductos.add(tarjeta);
                    }
                }
                
                panelProductos.revalidate();
                panelProductos.repaint();
            };

            
            guardarInventario();

        

            mostrarProductos.run();
            botonBuscar.addActionListener(ev -> mostrarProductos.run());

            JFrame ventanaProductos = new JFrame("Productos");
ventanaProductos.add(panelPrincipal);
ventanaProductos.setExtendedState(JFrame.MAXIMIZED_BOTH); // pantalla completa
ventanaProductos.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
ventanaProductos.setVisible(true);



        });
        
        
        
botones[1].addActionListener(e -> {
    StringBuilder recibo = new StringBuilder();

    // 🕒 Fecha y hora actual
    LocalDateTime ahora = LocalDateTime.now();
    DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Encabezado
    
    recibo.append("     EL PASTEL DE LA ABUELA  \n");
    recibo.append("  Libramiento Arturo Montiel  \n");
     recibo.append("      Chalco, Chalco      \n ");
    recibo.append("===============================\n");
    recibo.append("        TICKET DEL CLIENTE        \n");
    recibo.append("================================\n");
    recibo.append("Fecha/Hora: ").append(ahora.format(formatoFecha)).append("\n");
    recibo.append("================================\n\n");

    // Detalle de productos (usando toString de ItemVenta)
    for (ItemVenta item : carrito) {
        recibo.append(item.toString()).append("\n");
    }

    // Separador
    recibo.append("\n--------------------------------\n");

    // Total
    recibo.append("TOTAL A PAGAR: $")
          .append(String.format("%.2f", calcularTotal()))
          .append("\n");

    // Pie de página
    recibo.append("================================\n");
    recibo.append("   ¡Gracias por su compra!      \n");
    recibo.append("================================\n");

    areaRecibo.setText(recibo.toString());
    
  
// ✅ Fuente que soporta acentos y ñ
areaRecibo.setFont(new Font("Arial Unicode MS", Font.PLAIN, 12));




});

   
       



botones[2].addActionListener(e -> {
    // 🎨 Personalizar JFileChooser con temática pastel
    UIManager.put("FileChooser.background", new Color(255, 240, 245)); // rosa pastel
    UIManager.put("FileChooser.foreground", new Color(80, 50, 30));    // marrón chocolate
    UIManager.put("FileChooser.font", new Font("Segoe UI", Font.PLAIN, 14));
    UIManager.put("FileChooser.listViewBackground", new Color(255, 250, 250));
    UIManager.put("FileChooser.listViewBorder", BorderFactory.createLineBorder(new Color(220, 180, 200), 2));
    UIManager.put("FileChooser.titleText", new Font("Segoe Script", Font.BOLD, 16));

    // Botones con estilo pastel
    UIManager.put("Button.background", new Color(200, 160, 220)); // morado suave
    UIManager.put("Button.foreground", Color.WHITE);
    UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
    UIManager.put("Button.border", BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(180, 120, 200), 2, true),
        BorderFactory.createEmptyBorder(5, 15, 5, 15)
    ));

    // Paneles internos
    UIManager.put("Panel.background", new Color(255, 240, 245));
    UIManager.put("TextField.background", new Color(255, 250, 250));
    UIManager.put("TextField.foreground", new Color(80, 50, 30));
    UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 14));

    // Crear el selector con título pastelero
    JFileChooser selector = new JFileChooser();
    selector.setDialogTitle("🍰 Guardar recibo como...");
    selector.setPreferredSize(new Dimension(700, 500)); // ventana más grande

    // 🔹 Efecto hover y clic en los botones del JFileChooser
    for (Component comp : selector.getComponents()) {
        if (comp instanceof JButton boton) {
            boton.setBackground(new Color(200, 160, 220));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    boton.setBackground(new Color(180, 120, 200)); // hover
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    boton.setBackground(new Color(200, 160, 220)); // normal
                }
                @Override
                public void mousePressed(java.awt.event.MouseEvent evt) {
                    boton.setBackground(new Color(150, 90, 180)); // click
                }
                @Override
                public void mouseReleased(java.awt.event.MouseEvent evt) {
                    boton.setBackground(new Color(180, 120, 200)); // regresa a hover
                }
            });
        }
    }

    int opcion = selector.showSaveDialog(Ventarepos.this);
    if (opcion == JFileChooser.APPROVE_OPTION) {
        try {
            String contenido = areaRecibo.getText();
            File archivo = selector.getSelectedFile();
            if (!archivo.getName().endsWith(".txt")) {
                archivo = new File(archivo.getAbsolutePath() + ".txt");
            }
            FileWriter escritor = new FileWriter(archivo);
            escritor.write(contenido);
            escritor.close();

            // 🎂 Personalizar JOptionPane con colores pastel
            UIManager.put("OptionPane.background", new Color(255, 240, 245));
            UIManager.put("Panel.background", new Color(255, 240, 245));
            UIManager.put("OptionPane.messageForeground", new Color(120, 72, 48));
            UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.BOLD, 14));

            JOptionPane.showMessageDialog(
                Ventarepos.this,
                "🎉 Recibo guardado correctamente.",
                "Éxito en la repostería 🍩",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                Ventarepos.this,
                "❌ Error al guardar el recibo.",
                "Ups, algo salió mal 🧁",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
});

        

        
  botones[3].addActionListener(e -> {
    String[] columnas = {
        "Nombre", "Sabor",
        "Precio Grande", "Stock Grande",
        "Precio Mediano", "Stock Mediano",
        "Precio Chico", "Stock Chico"
    };

    Object[][] datos = new Object[productos.length][8];

    for (int i = 0; i < productos.length; i++) {
        datos[i][0] = productos[i].nombre;
        datos[i][1] = productos[i].sabor;
        datos[i][2] = productos[i].preciogrande;
        datos[i][3] = productos[i].cantidadGrande;
        datos[i][4] = productos[i].preciomediano;
        datos[i][5] = productos[i].cantidadMediano;
        datos[i][6] = productos[i].preciochico;
        datos[i][7] = productos[i].cantidadChico;
    }

    DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return true;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 2, 4, 6 -> Double.class; // precios
                case 3, 5, 7 -> Integer.class; // stock
                default -> String.class;
            };
        }
    };

    JTable tabla = new JTable(modelo);
    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tabla.setRowHeight(28);
    tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

    // 🎨 Estilo pastel
    tabla.setBackground(new Color(255, 248, 240));
    tabla.setForeground(new Color(80, 50, 30));
    tabla.setSelectionBackground(new Color(255, 220, 230));
    tabla.setGridColor(new Color(220, 180, 200));
    tabla.getTableHeader().setBackground(new Color(255, 200, 220));
    tabla.getTableHeader().setForeground(Color.WHITE);
    tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

    // 💲 Formato de precio en columnas 2, 4 y 6
    DefaultTableCellRenderer precioRenderer = new DefaultTableCellRenderer() {
        @Override
        protected void setValue(Object value) {
            if (value instanceof Number) {
                setText(String.format("$%.2f", value)); // 💲 con signo de peso
            } else {
                super.setValue(value);
            }
        }
    };
    precioRenderer.setHorizontalAlignment(SwingConstants.CENTER); // centrado

    // Renderer general para centrar texto y stock
    DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
    centrado.setHorizontalAlignment(SwingConstants.CENTER);

    // Aplicar renderers según columna
    tabla.getColumnModel().getColumn(0).setCellRenderer(centrado); // Nombre
    tabla.getColumnModel().getColumn(1).setCellRenderer(centrado); // Sabor
    tabla.getColumnModel().getColumn(2).setCellRenderer(precioRenderer); // Precio Grande
    tabla.getColumnModel().getColumn(3).setCellRenderer(centrado); // Stock Grande
    tabla.getColumnModel().getColumn(4).setCellRenderer(precioRenderer); // Precio Mediano
    tabla.getColumnModel().getColumn(5).setCellRenderer(centrado); // Stock Mediano
    tabla.getColumnModel().getColumn(6).setCellRenderer(precioRenderer); // Precio Chico
    tabla.getColumnModel().getColumn(7).setCellRenderer(centrado); // Stock Chico

    // 🧠 Guardar cambios en tiempo real
    modelo.addTableModelListener(ev -> {
        int fila = ev.getFirstRow();
        int columna = ev.getColumn();
        if (fila >= 0 && columna >= 0) {
            try {
                Object valor = modelo.getValueAt(fila, columna);
                Producto p = productos[fila];
                switch (columna) {
                    case 0 -> p.nombre = valor.toString();
                    case 1 -> p.sabor = valor.toString();
                    case 2 -> p.preciogrande = Double.parseDouble(valor.toString());
                    case 3 -> p.cantidadGrande = Integer.parseInt(valor.toString());
                    case 4 -> p.preciomediano = Double.parseDouble(valor.toString());
                    case 5 -> p.cantidadMediano = Integer.parseInt(valor.toString());
                    case 6 -> p.preciochico = Double.parseDouble(valor.toString());
                    case 7 -> p.cantidadChico = Integer.parseInt(valor.toString());
                }
                guardarInventario();
                mostrarProductos.run(); // refresca la vista
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error al guardar cambio: " + ex.getMessage());
            }
        }
    });

    // 📊 Resumen visual
    int totalProductos = Arrays.stream(productos)
        .mapToInt(p -> p.cantidadGrande + p.cantidadMediano + p.cantidadChico)
        .sum();

    double valorTotal = Arrays.stream(productos)
        .mapToDouble(p -> (p.preciogrande * p.cantidadGrande) +
                          (p.preciomediano * p.cantidadMediano) +
                          (p.preciochico * p.cantidadChico))
        .sum();

    JLabel resumen = new JLabel(String.format(
        "    Total de productos: %d                    Valor estimado: $%.2f",
        totalProductos, valorTotal
    ));
    resumen.setFont(new Font("Segoe UI", Font.BOLD, 14));
    resumen.setForeground(new Color(120, 72, 48));

    // 🪟 Diálogo con tabla + resumen + exportar
    JPanel panelInferior = new JPanel(new BorderLayout());
    panelInferior.add(resumen, BorderLayout.WEST);

    JPanel panelInventario = new JPanel(new BorderLayout());
    panelInventario.add(new JScrollPane(tabla), BorderLayout.CENTER);
    panelInventario.add(panelInferior, BorderLayout.SOUTH);

    JDialog dialogo = new JDialog(Ventarepos.this, " Inventario de productos 🍰", true);
    dialogo.setSize(1560, 480);
    dialogo.setLocationRelativeTo(Ventarepos.this);
    dialogo.add(panelInventario);
    dialogo.setVisible(true);
});
  
  
  
  

   botones[4].addActionListener(e -> {
    try {
        // ✅ Ventana más grande
        JDialog ventanaTicket = new JDialog(Ventarepos.this, "🧾 Vista previa del Ticket 🍰", true);
        ventanaTicket.setSize(700, 950); 
        ventanaTicket.setLocationRelativeTo(Ventarepos.this);

        JPanel panelTicket = new JPanel(new BorderLayout());
        panelTicket.setBackground(new Color(255, 240, 245));
        panelTicket.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 🔹 Área de ticket más grande y con estilo pastel
        JTextPane areaPreview = new JTextPane();
        areaPreview.setText(areaRecibo.getText());
        areaPreview.setFont(new Font("Segoe UI", Font.PLAIN, 26)); // ✅ Fuente más grande
        areaPreview.setBackground(new Color(255, 250, 250));
        areaPreview.setForeground(new Color(80, 50, 30));
        areaPreview.setEditable(false);
        areaPreview.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 180, 200), 3), // borde más grueso
            BorderFactory.createEmptyBorder(20, 20, 20, 20) // ✅ márgenes internos
        ));

        // Centrar texto
        StyledDocument doc = areaPreview.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);

        // ✅ Scroll para agrandar el recuadro
        JScrollPane scrollPreview = new JScrollPane(areaPreview);
        scrollPreview.setPreferredSize(new Dimension(700, 450)); // ✅ recuadro más grande

        // 🔹 Botón imprimir con diseño pastel
        JButton botonImprimir = new JButton(" Imprimir Ticket");
        botonImprimir.setFont(new Font("Segoe UI", Font.BOLD, 16));
        botonImprimir.setBackground(new Color(200, 160, 220));
        botonImprimir.setForeground(Color.WHITE);
        botonImprimir.setFocusPainted(false);
        botonImprimir.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        botonImprimir.addActionListener(ev -> {
            try {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setPrintable(areaRecibo.getPrintable(null, null));

                // ⚡ Ruta fija del PDF
                File pdfFile = new File(System.getProperty("user.home") + "/Desktop/Ticket.pdf");

                HashPrintRequestAttributeSet attr = new HashPrintRequestAttributeSet();
                attr.add(new Destination(pdfFile.toURI()));

                // Buscar impresora PDF
                PrintService[] services = PrinterJob.lookupPrintServices();
                for (PrintService ps : services) {
                    if (ps.getName().toLowerCase().contains("pdf")) {
                        job.setPrintService(ps);
                        break;
                    }
                }

                job.print(attr); // genera el PDF automáticamente

                // ✅ Abrir el PDF con la aplicación predeterminada
                if (pdfFile.exists()) {
                    Desktop.getDesktop().open(pdfFile);
                }

                ventasDelDia.addAll(carrito);
                carrito.clear();
                ventanaTicket.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    Ventarepos.this,
                    "❌ Error al exportar/abrir el PDF.",
                    "Ups, algo salió mal 🧁",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // Agregar al panel
        panelTicket.add(scrollPreview, BorderLayout.CENTER);
        panelTicket.add(botonImprimir, BorderLayout.SOUTH);

        ventanaTicket.add(panelTicket);
        ventanaTicket.setVisible(true);

    } catch (Exception ex) {
        System.out.println("Error al mostrar/imprimir el ticket: " + ex.getMessage());
    }
});

     
   
   

        
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                guardarInventario();
            }
        });
     
        
        setVisible(true);
    }

public void guardarInventario() {
    try (FileWriter writer = new FileWriter("inventario.txt")) {
        for (Producto p : productos) {
            writer.write(
                p.nombre + "," + p.sabor + "," + p.imagenRuta + "," +
                p.preciogrande + "," + p.cantidadGrande + "," +
                p.preciomediano + "," + p.cantidadMediano + "," +
                p.preciochico + "," + p.cantidadChico + "\n"
            );
        }
    } catch (Exception e) {
        System.out.println("Error al guardar inventario: " + e.getMessage());
    }
}





 public Producto[] cargarInventario() {
    ArrayList<Producto> lista = new ArrayList<>();
    File archivo = new File("inventario.txt");
    if (!archivo.exists()) return null;

    try (Scanner scanner = new Scanner(archivo)) {
        while (scanner.hasNextLine()) {
            String[] partes = scanner.nextLine().split(",");
            if (partes.length >= 9) {
                String nombre = partes[0];
                String sabor = partes[1];
                String imagenRuta = partes[2];
                double precioGrande = Double.parseDouble(partes[3]);
                int cantidadGrande = Integer.parseInt(partes[4]);
                double precioMediano = Double.parseDouble(partes[5]);
                int cantidadMediano = Integer.parseInt(partes[6]);
                double precioChico = Double.parseDouble(partes[7]);
                int cantidadChico = Integer.parseInt(partes[8]);

                lista.add(new Producto(
                    nombre, sabor, imagenRuta,
                    precioGrande, precioMediano, precioChico,
                    cantidadGrande, cantidadMediano, cantidadChico
                ));
            }
        }
    } catch (Exception e) {
        System.out.println("Error al cargar inventario: " + e.getMessage());
    }
    return lista.isEmpty() ? null : lista.toArray(new Producto[0]);
}




 
public static void registrarIngreso(String nombre, String rol) {
    String hora = java.time.LocalTime.now().toString();
    
}


    
       
    }

