import javax.swing.*;
import java.awt.*;
import java.io.File;

public class VentanaLimpiador extends JFrame {

    private JTextField campoCarpeta;
    private JTextArea registro;
    private JButton botonProcesar;
    private JButton botonExaminar;

    private File carpetaSeleccionada;

    public VentanaLimpiador() {

        setTitle("LimpiadorMP3");
        setSize(650, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        crearInterfaz();
    }

    private void crearInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        principal.setBackground(new Color(245, 242, 250));

        // Título
        JLabel titulo = new JLabel("♫ LimpiadorMP3");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));
        titulo.setForeground(new Color(105, 80, 145));

        JLabel subtitulo = new JLabel(
            "Organiza y limpia tu colección musical"
        );

        JPanel cabecera = new JPanel(new GridLayout(2, 1, 0, 5));
        cabecera.setOpaque(false);
        cabecera.add(titulo);
        cabecera.add(subtitulo);

        principal.add(cabecera, BorderLayout.NORTH);

        // Panel central
        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);

        JLabel etiqueta = new JLabel("Carpeta de música");
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel selector = new JPanel(new BorderLayout(8, 0));
        selector.setOpaque(false);

        campoCarpeta = new JTextField();
        campoCarpeta.setEditable(false);

        botonExaminar = new JButton("Examinar");
        botonExaminar.addActionListener(e -> seleccionarCarpeta());

        selector.add(campoCarpeta, BorderLayout.CENTER);
        selector.add(botonExaminar, BorderLayout.EAST);

        JLabel informacion = new JLabel(
            "Formatos compatibles: MP3, M4A, WAV, FLAC y OGG"
        );

        informacion.setForeground(Color.GRAY);

        centro.add(etiqueta);
        centro.add(Box.createVerticalStrut(8));
        centro.add(selector);
        centro.add(Box.createVerticalStrut(8));
        centro.add(informacion);
        centro.add(Box.createVerticalStrut(20));

        // Botón principal
        botonProcesar = new JButton("PROCESAR CARPETA");
        botonProcesar.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );
        botonProcesar.setBackground(new Color(125, 100, 165));
        botonProcesar.setForeground(Color.WHITE);
        botonProcesar.setFocusPainted(false);
        botonProcesar.addActionListener(e -> procesarCarpeta());

        centro.add(botonProcesar);
        centro.add(Box.createVerticalStrut(20));

        JLabel tituloRegistro = new JLabel("Registro de actividad");
        tituloRegistro.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        registro = new JTextArea(12, 40);
        registro.setEditable(false);
        registro.setFont(new Font("Monospaced", Font.PLAIN, 12));
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);

        JScrollPane desplazamiento = new JScrollPane(registro);

        centro.add(tituloRegistro);
        centro.add(Box.createVerticalStrut(8));
        centro.add(desplazamiento);

        principal.add(centro, BorderLayout.CENTER);

        add(principal);
    }

    private void seleccionarCarpeta() {

        JFileChooser selector = new JFileChooser();

        selector.setFileSelectionMode(
            JFileChooser.DIRECTORIES_ONLY
        );

        selector.setDialogTitle("Seleccionar carpeta musical");

        int resultado = selector.showOpenDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {

            carpetaSeleccionada = selector.getSelectedFile();

            campoCarpeta.setText(
                carpetaSeleccionada.getAbsolutePath()
            );

            registro.append(
                "Carpeta seleccionada: "
                + carpetaSeleccionada.getAbsolutePath()
                + "\n"
            );
        }
    }

    private void procesarCarpeta() {

        if (carpetaSeleccionada == null) {

            JOptionPane.showMessageDialog(
                this,
                "Selecciona primero una carpeta.",
                "Carpeta no seleccionada",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        botonProcesar.setEnabled(false);
        botonExaminar.setEnabled(false);

        registro.append("\nIniciando procesamiento...\n\n");

        SwingWorker<Void, String> trabajador =
            new SwingWorker<Void, String>() {

            @Override
            protected Void doInBackground() {

                LimpiadorNombre limpiador =
                    new LimpiadorNombre();

                GestorArchivos gestor =
                    new GestorArchivos(limpiador, this::publish);

                gestor.procesarCarpeta(carpetaSeleccionada);

                return null;
            }

            @Override
            protected void process(
                java.util.List<String> mensajes
            ) {

                for (String mensaje : mensajes) {
                    registro.append(mensaje + "\n");
                }
            }

            @Override
            protected void done() {

                botonProcesar.setEnabled(true);
                botonExaminar.setEnabled(true);

                try {

                    get();

                    registro.append(
                        "\nProcesamiento finalizado.\n"
                    );

                    JOptionPane.showMessageDialog(
                        VentanaLimpiador.this,
                        "El procesamiento ha terminado.",
                        "Finalizado",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {

                    registro.append(
                        "\nError: " + ex.getMessage() + "\n"
                    );
                }
            }
        };

        trabajador.execute();
    }
}