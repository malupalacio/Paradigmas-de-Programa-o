import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ColorUtils {
  private static final List<Color> availableColors = new ArrayList<>();
  private static final List<Color> usedColors = new ArrayList<>();

  static {
    // Inicializa com uma lista fixa de cores
    availableColors.add(Color.RED);
    availableColors.add(Color.BLUE);
    availableColors.add(Color.GREEN);
    availableColors.add(Color.YELLOW);
    availableColors.add(Color.ORANGE);
    availableColors.add(Color.MAGENTA);
    availableColors.add(Color.CYAN);
    availableColors.add(Color.PINK);
  }

  /**
   * Retorna uma cor aleatória que ainda não foi utilizada.
   * Remove a cor da lista de disponíveis e a adiciona na lista de usadas.
   *
   * @return Uma cor aleatória disponível.
   * @throws IllegalStateException se não houver mais cores disponíveis.
   */
  public static Color getRandomUnusedColor() {
    if (availableColors.isEmpty()) {
      throw new IllegalStateException("Não há mais cores disponíveis!");
    }

    // Embaralha as cores disponíveis
    Collections.shuffle(availableColors);

    // Remove a primeira cor disponível e marca como usada
    Color selectedColor = availableColors.remove(0);
    usedColors.add(selectedColor);

    return selectedColor;
  }

  /**
   * Reinicia a lista de cores disponíveis, permitindo reutilizar as cores.
   */
  public static void resetColors() {
    availableColors.addAll(usedColors);
    usedColors.clear();
  }
}
