package ventarepos;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class LoginFrame extends JFrame {
    private String rolSeleccionado;
    private boolean mostrar = false; // estado del ojito

    public LoginFrame(String rol) {
        this.rolSeleccionado = rol;
        setTitle("Login - " + rol);
        setSize(700, 400); // 🔹 Ventana más grande
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 🔹 Quitar barra de título
        setUndecorated(true);

        // 🌸 Fondo pastel
        getContentPane().setBackground(new Color(255, 228, 225));

        // 🔹 Mensaje superior dinámico
        JLabel mensajeBienvenida = new JLabel("Bienvenido " + rolSeleccionado);
        mensajeBienvenida.setFont(new Font("Verdana", Font.BOLD, 36));
        mensajeBienvenida.setHorizontalAlignment(SwingConstants.CENTER);
        mensajeBienvenida.setForeground(new Color(199, 21, 133));
        mensajeBienvenida.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(mensajeBienvenida, BorderLayout.NORTH);

        // 📋 Panel principal con campos
        JPanel panelCampos = new JPanel(new GridLayout(3, 2, 10, 15));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panelCampos.setBackground(new Color(255, 240, 245));

        JLabel etiquetaUsuario = new JLabel("Usuario:");
        etiquetaUsuario.setFont(new Font("Tahoma", Font.BOLD, 28));
        JTextField campoUsuario = new JTextField();
        campoUsuario.setPreferredSize(new Dimension(90, 30));     // ancho 200px, alto 30px
        campoUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 182, 193), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JLabel etiquetaContraseña = new JLabel("Contraseña:");
        etiquetaContraseña.setFont(new Font("Tahoma", Font.BOLD, 28));
        JPasswordField campoContraseña = new JPasswordField();
        campoContraseña.setEchoChar('•');
        campoContraseña.setPreferredSize(new Dimension(90, 30));  // igual tamaño
        campoContraseña.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 182, 193), 2, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        

        
        
        // 🔤 Ojito más chico para mostrar/ocultar contraseña
        ImageIcon ojoAbierto = new ImageIcon(getClass().getResource("ojo_abierto.png"));
        ImageIcon ojoCerrado = new ImageIcon(getClass().getResource("ojo_cerrado.png"));
        Image imgAbierto = ojoAbierto.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        Image imgCerrado = ojoCerrado.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        JButton botonMostrar = new JButton(new ImageIcon(imgCerrado));
        botonMostrar.setBackground(new Color(255, 240, 245));
        botonMostrar.setBorder(BorderFactory.createEmptyBorder());
        botonMostrar.setFocusPainted(false);

        botonMostrar.addActionListener(e -> {
            if (!mostrar) {
                campoContraseña.setEchoChar((char) 0); // mostrar texto
                botonMostrar.setIcon(new ImageIcon(imgAbierto));
                mostrar = true;
            } else {
                campoContraseña.setEchoChar('•'); // ocultar texto
                botonMostrar.setIcon(new ImageIcon(imgCerrado));
                mostrar = false;
            }
        });

        JPanel panelContraseña = new JPanel(new BorderLayout());
        panelContraseña.add(campoContraseña, BorderLayout.CENTER);
        panelContraseña.add(botonMostrar, BorderLayout.EAST);

        // Botones más pequeños
        JButton botonRegresar = crearBoton("Regresar", new Color(255, 182, 193), new Color(255, 105, 180));
        JButton botonIngresar = crearBoton("Ingresar", new Color(255, 182, 193), new Color(255, 105, 180));
        

        // Acción del botón REGRESAR
        botonRegresar.addActionListener(e -> {
            new BienvenidaFrame().setVisible(true);
            dispose();
        });

        // Acción del botón INGRESAR
        botonIngresar.addActionListener(e -> {
            String usuario = campoUsuario.getText().trim();
            String contraseña = new String(campoContraseña.getPassword());

            if (validarUsuario(usuario, contraseña, rolSeleccionado)) {
                Ventarepos.registrarIngreso(usuario, rolSeleccionado);

                if (rolSeleccionado.equals("Administrador") || rolSeleccionado.equals("Vendedor")) {
                    new Ventarepos(usuario, rolSeleccionado).setVisible(true);
                } else {
                    new Ventarepos(usuario, "Cliente").setVisible(true);
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Credenciales incorrectas para " + rolSeleccionado,
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Agregar componentes
        panelCampos.add(etiquetaUsuario);
        panelCampos.add(campoUsuario);
        panelCampos.add(etiquetaContraseña);
        panelCampos.add(panelContraseña);
        panelCampos.add(botonRegresar);
        panelCampos.add(botonIngresar);
        

        add(panelCampos, BorderLayout.CENTER);

        // Enter activa ingresar
        getRootPane().setDefaultButton(botonIngresar);
    }

    // Método auxiliar para botones con estilo pastel y más pequeños
    private JButton crearBoton(String texto, Color colorBase, Color colorHover) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14)); // 🔹 más pequeño
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorBase);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(new Color(255, 250, 205), 2, true));
        boton.setPreferredSize(new Dimension(90, 35)); // 🔹 botones más chicos

        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setBackground(colorHover);
                boton.setFont(boton.getFont().deriveFont(Font.BOLD, 16f));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setBackground(colorBase);
                boton.setFont(boton.getFont().deriveFont(Font.BOLD, 14f));
            }
        });

        return boton;
    }

    private boolean validarUsuario(String usuario, String contraseña, String rol) {
        try (BufferedReader reader = new BufferedReader(new FileReader("usuarios.txt"))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] partes = linea.split(",");
                if (partes.length == 3) {
                    String u = partes[0].trim();
                    String c = partes[1].trim();
                    String r = partes[2].trim();
                    if (usuario.equals(u) && contraseña.equals(c) && rol.equalsIgnoreCase(r)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al leer usuarios.txt");
        }
        return false;
    }
}