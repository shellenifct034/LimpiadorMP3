import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            VentanaLimpiador ventana =
                new VentanaLimpiador();

            ventana.setVisible(true);
        });
    }
}