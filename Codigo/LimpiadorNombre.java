import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

public class LimpiadorNombre {

    private final Map<Character, String> cirilico = new HashMap<>();

    public LimpiadorNombre() {
        cargarAlfabeto();
    }

    private void cargarAlfabeto() {
        String letras = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
        String[] equivalentes = {
            "a", "b", "v", "g", "d", "e", "yo", "zh",
            "z", "i", "y", "k", "l", "m", "n", "o",
            "p", "r", "s", "t", "u", "f", "kh", "ts",
            "ch", "sh", "shch", "", "y", "", "e", "yu", "ya"
        };

        for (int i = 0; i < letras.length(); i++) {
            cirilico.put(letras.charAt(i), equivalentes[i]);
        }
    }

    public String limpiarNombre(String nombreOriginal) {

        int punto = nombreOriginal.lastIndexOf(".");

        String nombre = nombreOriginal;
        String extension = "";

        if (punto > 0) {
            nombre = nombreOriginal.substring(0, punto);
            extension = nombreOriginal.substring(punto);
        }

        nombre = nombre.toLowerCase();

        StringBuilder resultado = new StringBuilder();

        for (char caracter : nombre.toCharArray()) {

            if (cirilico.containsKey(caracter)) {
                resultado.append(cirilico.get(caracter));
            } else {
                resultado.append(caracter);
            }
        }

        nombre = resultado.toString();

        nombre = Normalizer.normalize(
            nombre,
            Normalizer.Form.NFD
        );

        nombre = nombre.replaceAll("\\p{M}", "");

        nombre = nombre.replaceAll("[^a-z0-9]+", "-");

        nombre = nombre.replaceAll("^-|-$", "");

        return nombre + extension.toLowerCase();
    }
}