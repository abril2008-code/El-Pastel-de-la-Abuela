package ventarepos;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class RegistroFrame extends JFrame {

    public RegistroFrame() {
        setTitle("Registro de nuevo cliente");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // 🌸 Fondo pastel
        getContentPane().setBackground(new Color(255, 250, 205)); // crema vainilla


        // 🎀 Título superior con emoji
JLabel titulo = new JLabel("Formulario de Registro 🍩");
titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
titulo.setHorizontalAlignment(SwingConstants.CENTER);
titulo.setForeground(new Color(139, 69, 19)); // chocolate
titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
add(titulo, BorderLayout.NORTH);


        // 📋 Panel principal con colores suaves
JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
panel.setBackground(new Color(255, 240, 245)); // rosa pastel


        
        

        JLabel usuarioLabel = new JLabel("Nuevo usuario:");
        usuarioLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JTextField usuarioField = new JTextField();

        JLabel contraseñaLabel = new JLabel("Contraseña:");
        contraseñaLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JPasswordField contraseñaField = new JPasswordField();
        JButton ojitoBtn = new JButton("👁️");
        ojitoBtn.setFocusable(false);
        ojitoBtn.setPreferredSize(new Dimension(50, 25));
        ojitoBtn.setBackground(new Color(230, 200, 250));
        ojitoBtn.setBorder(BorderFactory.createLineBorder(new Color(150, 100, 200)));

        // Panel para contraseña + ojito
        JPanel contraseñaPanel = new JPanel(new BorderLayout());
        contraseñaPanel.add(contraseñaField, BorderLayout.CENTER);
        contraseñaPanel.add(ojitoBtn, BorderLayout.EAST);

        JLabel rolLabel = new JLabel("Rol:");
        rolLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JComboBox<String> rolCombo = new JComboBox<>(new String[]{"Cliente"});
        rolCombo.setBackground(new Color(255, 230, 240));

        JButton registrarBtn = new JButton("Registrar ✅");
        registrarBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        registrarBtn.setBackground(new Color(102, 0, 153));
        registrarBtn.setForeground(Color.WHITE);
        registrarBtn.setFocusPainted(false);
        registrarBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registrarBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // ✨ Efecto hover para el botón Registrar
        registrarBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registrarBtn.setBackground(new Color(153, 51, 204));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                registrarBtn.setBackground(new Color(102, 0, 153));
            }
        });

        // 👁️ Acción del ojito
        ojitoBtn.addActionListener(e -> {
            if (contraseñaField.getEchoChar() != '\u0000') {
                contraseñaField.setEchoChar('\u0000'); // mostrar texto
            } else {
                contraseñaField.setEchoChar('•'); // ocultar texto
            }
        });

        // 📌 Añadir componentes al panel
        panel.add(usuarioLabel);
        panel.add(usuarioField);
        panel.add(contraseñaLabel);
        panel.add(contraseñaPanel);
        panel.add(rolLabel);
        panel.add(rolCombo);
        panel.add(new JLabel());
        panel.add(registrarBtn);

        add(panel, BorderLayout.CENTER);

        // 🚀 Acción del botón Registrar
        registrarBtn.addActionListener(e -> {
            String usuario = usuarioField.getText().trim();
            String contraseña = new String(contraseñaField.getPassword()).trim();
            String rol = rolCombo.getSelectedItem().toString();

            if (usuario.isEmpty() || contraseña.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Completa todos los campos.");
                return;
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter("usuarios.txt", true))) {
                writer.write(usuario + "," + contraseña + "," + rol);
                writer.newLine();
                JOptionPane.showMessageDialog(this, "Registro exitoso. Ahora puedes iniciar sesión.");
                dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar el usuario.");
            }
        });
    }
}
