package ventarepos;

import javax.swing.*;
import java.awt.*;

public class BienvenidaFrame extends JFrame {
    public BienvenidaFrame() {
        setTitle("Bienvenido a EL PASTEL DE LA ABUELA");
        setSize(1500, 900); // Ventana grande
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Quitar barra de título
        setUndecorated(true);

        // Fondo pastel general
        getContentPane().setBackground(new Color(255, 240, 245));
        setLayout(new BorderLayout());

        // 🌸 Panel superior con degradado
        JPanel panelSuperior = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(255, 204, 229), 0, h,
                        new Color(255, 240, 245));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        panelSuperior.setLayout(new BorderLayout());

        // 🔹 Botón salir arriba a la derecha
        JButton salirBtn = crearBoton("🚪 Salir", new Color(200, 80, 80));
        JPanel salirPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        salirPanel.setOpaque(false);
        salirPanel.add(salirBtn);
        panelSuperior.add(salirPanel, BorderLayout.NORTH);

        // Mensaje central
        JLabel mensaje = new JLabel("BIENVENIDO");
        mensaje.setFont(new Font("Verdana", Font.BOLD, 60));
        mensaje.setHorizontalAlignment(SwingConstants.CENTER);
        mensaje.setForeground(new Color(102, 0, 102));
        panelSuperior.add(mensaje, BorderLayout.CENTER);

        // Animación de color en el mensaje
        Timer animacionMensaje = new Timer(600, e -> {
            Color actual = mensaje.getForeground();
            if (actual.equals(new Color(102, 0, 102))) {
                mensaje.setForeground(new Color(255, 105, 180)); // fresa vibrante
            } else {
                mensaje.setForeground(new Color(102, 0, 102)); // púrpura original
            }
        });
        animacionMensaje.start();

        // Logo con borde decorativo
        ImageIcon iconoOriginal = new ImageIcon(getClass().getResource("logo.png"));
        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH);
        ImageIcon icono = new ImageIcon(imagenEscalada);

        JLabel logo = new JLabel(icono);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 180, 200), 4, true),
                BorderFactory.createEmptyBorder(10, 10, 20, 10)
        ));
        panelSuperior.add(logo, BorderLayout.SOUTH);

        add(panelSuperior, BorderLayout.NORTH);

        // 🎨 Panel central con botones horizontales
        JPanel panelCentral = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 40));
        panelCentral.setBackground(new Color(255, 230, 240));

        JButton adminBtn = crearBoton("👩‍🍳 Administrador", new Color(150, 75, 0));
        JButton vendedorBtn = crearBoton("🍰 Vendedor", new Color(255, 200, 150));

        panelCentral.add(adminBtn);
        panelCentral.add(vendedorBtn);

        add(panelCentral, BorderLayout.CENTER);

       // 🌟 Pie de página decorativo
JLabel footer = new JLabel("  El sabor de la tradición ");
footer.setFont(new Font("Tahoma", Font.BOLD, 40)); // 🔹 Más grande
footer.setHorizontalAlignment(SwingConstants.CENTER);
footer.setForeground(new Color(120, 72, 48));
footer.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));
add(footer, BorderLayout.SOUTH);


        // 🚀 Acciones de los botones
        adminBtn.addActionListener(e -> {
            new LoginFrame("Administrador").setVisible(true);
            dispose();
        });

        vendedorBtn.addActionListener(e -> {
            new LoginFrame("Vendedor").setVisible(true);
            dispose();
        });

        salirBtn.addActionListener(e -> System.exit(0));
    }

    // Método auxiliar para dar estilo uniforme a los botones
    private JButton crearBoton(String texto, Color colorFondo) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(15, 35, 15, 35));
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);

        // ✨ Efecto hover con rebote
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setFont(boton.getFont().deriveFont(Font.BOLD, 24f));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setFont(boton.getFont().deriveFont(Font.BOLD, 22f));
            }
        });

        return boton;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BienvenidaFrame().setVisible(true));
    }
}