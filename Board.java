import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

public class Board extends JPanel {

  private ArrayList<Square> allSquares = new ArrayList<Square>();
  private ArrayList<Square> unbuyableSquares = new ArrayList<Square>(); // squares like "Go", "Chances" etc...

  public ArrayList<Square> getUnbuyableSquares() {
    return unbuyableSquares;
  }

  public ArrayList<Square> getAllSquares() {
    return allSquares;
  }

  public Square getSquareAtIndex(int location) {
    return allSquares.get(location);
  }

  public Board(int xCoord, int yCoord, int width, int height, List<Property> properties) {
    setBorder(new LineBorder(new Color(0, 0, 0)));
    setBounds(xCoord, yCoord, 612, 612);
    this.setLayout(null);
    initializeSquares(properties);
  }

  private void initializeSquares(List<Property> properties) {
    int[][] positions = {
        { 6, 6 }, { 106, 6 }, { 206, 6 }, { 306, 6 }, { 406, 6 }, { 506, 6 },
        { 506, 106 }, { 506, 206 }, { 506, 306 }, { 506, 406 }, { 506, 506 },
        { 406, 506 }, { 306, 506 }, { 206, 506 }, { 106, 506 }, { 6, 506 },
        { 6, 406 }, { 6, 306 }, { 6, 206 }, { 6, 106 }
    };

    int[] angles = { 135, 180, 180, 180, 180, -135, -90, -90, -90, -90, -45, 0, 0, 0, 0, 45, 90, 90, 90, 90 };

    // Criando os quadrados e associando as propriedades a eles
    for (int i = 0; i < properties.size(); i++) {
      Property property = properties.get(i);
      int x = positions[i][0];
      int y = positions[i][1];
      int angle = angles[i];

      // Criando o quadrado
      Square square = new Square(x, y, 100, 100, property.getName(), angle);
      this.add(square);
      allSquares.add(square);

      // Definindo o preço e aluguel com base nas propriedades
      square.setPrice(property.getPrice());
      square.setRentPrice(property.getRent());

      // Se for um quadrado não comprável, adiciona à lista unbuyableSquares
      if (property.getPrice() == 0) {
        unbuyableSquares.add(square);
      }
    }

    // Exemplo de exibição do título "MONOPOLY" no centro do painel
    JLabel lblMonopoly = new JLabel("MONOPOLY") {
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        AffineTransform aT = g2.getTransform();
        Shape oldshape = g2.getClip();
        double x = getWidth() / 2.0;
        double y = getHeight() / 2.0;
        aT.rotate(Math.toRadians(-35), x, y);
        g2.setTransform(aT);
        g2.setClip(oldshape);
        super.paintComponent(g);
      }
    };
    lblMonopoly.setForeground(Color.WHITE);
    lblMonopoly.setBackground(Color.RED);
    lblMonopoly.setOpaque(true);
    lblMonopoly.setHorizontalAlignment(SwingConstants.CENTER);
    lblMonopoly.setFont(new Font("Lucida Grande", Font.PLAIN, 40));
    lblMonopoly.setBounds(179, 277, 263, 55);
    this.add(lblMonopoly);
  }

  @Override
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
  }
}
