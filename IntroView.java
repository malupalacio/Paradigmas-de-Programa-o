import javax.swing.*;
import java.awt.*;

public class IntroView extends JDialog {
  private boolean proceedToMainUI = false; // Controle para saber se o usuário quer prosseguir
  private boolean loadSavedGame = false; // Indica se o jogador deseja o jogo salvo

  public IntroView(JFrame parent) {
    super(parent, "Monopoly", true); // Modal da tela de introdução

    // Obtem a largura e altura da tela dinamicamente
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    int width = screenSize.width;
    int height = screenSize.height;
    setSize(width, height);

    // Painel de fundo com cor
    JPanel backgroundPanel = new JPanel();
    backgroundPanel.setBackground(new Color(0, 0, 0));
    backgroundPanel.setLayout(null); // Usando layout nulo para posicionamento absoluto
    add(backgroundPanel);

    // Definindo GridBagConstraints para o layout
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10); // Espaçamento entre os componentes

    // Adicionando uma imagem
    JLabel imageLabel = new JLabel();
    ImageIcon icon = new ImageIcon("Images/logo.png");
    imageLabel.setIcon(icon);
    imageLabel.setHorizontalAlignment(JLabel.CENTER); // Centraliza a imagem
    imageLabel.setBounds((width - icon.getIconWidth()) / 2, height / 3, icon.getIconWidth(), icon.getIconHeight());
    backgroundPanel.add(imageLabel);

    // Texto na tela
    JLabel welcomeLabel = new JLabel("Bem-vindo ao Monopoly!", JLabel.CENTER);
    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 30));
    welcomeLabel.setForeground(Color.WHITE);
    welcomeLabel.setBounds((width - 500) / 2, height / 4, 500, 50);
    backgroundPanel.add(welcomeLabel);

    // Botão para começar
    JButton newGameButton = new JButton("Novo Jogo");
    newGameButton.setBounds((width / 2) + 40, height / 2 + 55, 150, 40);
    newGameButton.setBackground(new Color(255, 0, 0)); // Cor de fundo do botão
    newGameButton.setForeground(Color.WHITE); // Cor do texto do botão
    newGameButton.addActionListener(e -> {
      proceedToMainUI = true;
      dispose();
    });
    backgroundPanel.add(newGameButton);

    // Botão para carregar jogo salvo
    JButton loadGameButton = new JButton("Carregar Jogo");
    loadGameButton.setBounds((width - 430) / 2, height / 2 + 55, 150, 40);
    loadGameButton.setBackground(new Color(255, 0, 0)); // Cor de fundo do botão
    loadGameButton.setForeground(Color.WHITE); // Cor do texto do botão
    loadGameButton.addActionListener(e -> {
      loadSavedGame = true;
      dispose();
    });
    backgroundPanel.add(loadGameButton);

    // Configuração do fechamento pelo botão "X" para fechar tudo na introdução
    addWindowListener(new java.awt.event.WindowAdapter() {
      @Override
      public void windowClosing(java.awt.event.WindowEvent e) {
        System.exit(0);
      }
    });
  }

  public boolean shouldLoadSavedGame() {
    return loadSavedGame;
  }
}
