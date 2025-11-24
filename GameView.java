import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GameView extends JFrame {
  private JLabel gameStatus, dice1Label, dice2Label;
  private JPanel playerCardsPanel;
  private Map<Player, JPanel> playerBalls = new HashMap<>();
  private JButton rollDiceButton, saveGameButton, sellPropertyButton;
  private JPanel setupPanel;
  private int currentPlayerIndex = 0;
  private GameController game;
  private static GameView instance; // Instância global da interface
  Board gameBoard;
  int width = 0;
  int height = 0;
  int dice1, dice2;

  public GameView(boolean loadSavedGame) {
    instance = this; // Define a instância global
    game = new GameController();
    setTitle("Monopoly");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);

    // Obtem a largura e altura da tela dinamicamente
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    width = screenSize.width;
    height = screenSize.height;
    setSize(width, height);

    // Verifica se o jogo anterior deve ou pode ser carregado
    if (loadSavedGame) {
      try {
        if (!game.loadGame()) {
          JOptionPane.showMessageDialog(this, "Nenhum jogo salvo encontrado. Iniciando novo jogo.");
          initializePlayersScreen();
        } else {
          initializeMainGameScreen();
        }
      } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Erro ao carregar o jogo: " + e.getMessage());
        initializePlayersScreen();
      }
    } else {
      initializePlayersScreen();
    }
  }

  private void initializePlayersScreen() {
    JPanel setupPanel = new JPanel(null);
    setupPanel.setBackground(Color.BLACK);

    // Cria e configura os componentes
    JLabel playerCountLabel = new JLabel("Quantos jogadores irão jogar?");
    playerCountLabel.setBounds((width - 500) / 2, 0 - 50, 550, 225);
    playerCountLabel.setFont(new Font("Arial", Font.BOLD, 30));
    playerCountLabel.setForeground(Color.WHITE);

    JTextField playerCountField = new JTextField();
    playerCountField.setBounds((width - 250) / 2, 320, 250, 35); // Define posição e tamanho do campo de texto
    playerCountField.setFont(new Font("Arial", Font.PLAIN, 20)); // Define a fonte do campo de texto
    playerCountField.setHorizontalAlignment(JTextField.CENTER); // Centraliza o texto no campo
    playerCountField.setBackground(Color.WHITE);

    JButton startButton = new JButton("Iniciar Jogo");
    startButton.setBounds((width - 120) / 2, 410, 120, 30); // Define posição e tamanho do botão
    startButton.setBackground(new Color(255, 0, 0));
    startButton.setForeground(Color.WHITE);

    setupPanel.add(playerCountLabel);
    setupPanel.add(playerCountField);
    setupPanel.add(startButton);

    setLayout(new BorderLayout());
    add(setupPanel, BorderLayout.CENTER);

    // Adiciona ação ao botão de iniciar jogo para coletar nomes dos jogadores com
    // limitação de 2 a 8 jogadores
    startButton.addActionListener(e -> {
      int playerCount;
      try {
        playerCount = Integer.parseInt(playerCountField.getText());
        if (playerCount < 2) {
          JOptionPane.showMessageDialog(this, "O jogo precisa de pelo menos 2 jogadores.");
          return;
        }
        if (playerCount > 4) {
          JOptionPane.showMessageDialog(this, "O jogo permite até 4 jogadores.");
          return;
        }
      } catch (NumberFormatException ex) { // Trata para garantir que seja apenas numeros
        JOptionPane.showMessageDialog(this, "Por favor, insira um número válido de jogadores.");
        return;
      }

      // Define a cor de fundo do JOptionPane
      UIManager.put("OptionPane.background", Color.WHITE);
      UIManager.put("Panel.background", Color.WHITE);

      // Define a cor do texto do JOptionPane
      UIManager.put("OptionPane.messageForeground", Color.BLACK);

      // Remove o icone padrão do JOptionPane
      UIManager.put("OptionPane.questionIcon", new ImageIcon());

      // Verificação para garantir a entrada de um nome para cada jogador
      List<String> playerNames = new ArrayList<>(); // Lista para armazenar os nomes dos jogadores
      for (int i = 0; i < playerCount; i++) {
        String name = JOptionPane.showInputDialog(this, "Nome do Jogador " + (i + 1) + ":", "Entrada de Nomes",
            JOptionPane.QUESTION_MESSAGE); // Modal para o nome dos jogadores
        if (name == null || name.trim().isEmpty()) {
          JOptionPane.showMessageDialog(this, "Nome do jogador não pode ser vazio.");
          i--; // Pede novamente o nome para o jogador atual
        } else {
          playerNames.add(name.trim());
        }
      }

      // Inicializa o jogo com os nomes dos jogadores
      GameController.setupGame(playerNames);

      remove(setupPanel);
      initializeMainGameScreen();
      revalidate();
      repaint();
    });

  }

  // Logica do Tabuleiro
  private void initializeMainGameScreen() {
    setupPanel = new JPanel(null);
    setupPanel.setBackground(Color.BLACK);

    gameStatus = new JLabel("Bem-vindo ao Monopoly!", JLabel.CENTER);
    gameStatus.setBounds(width / 2 - 285, 0 - 50, 550, 225);
    gameStatus.setFont(new Font("Arial", Font.BOLD, 30));
    gameStatus.setForeground(Color.WHITE);

    dice1Label = new JLabel(getDiceIcon(1));
    dice1Label.setBounds(width / 2 - 50, height / 2 - 50, 50, 50);
    dice2Label = new JLabel(getDiceIcon(6));
    dice2Label.setBounds(width / 2 + 50, height / 2 - 50, 50, 50);

    gameBoard = new Board(width / 2 - 306, height / 2 - 346, 612, 612, game.board);
    gameBoard.setBackground(Color.WHITE);

    for (Player player : game.players) {
      JPanel playerBall = new JPanel();
      playerBalls.put(player, playerBall);
      movePlayerToPosition(playerBall, player, width / 2 - 306, height / 2 - 346);
      setupPanel.add(playerBall);
    }

    playerCardsPanel = new JPanel();
    playerCardsPanel.setLayout(new BoxLayout(playerCardsPanel, BoxLayout.Y_AXIS));
    playerCardsPanel.setBounds(25, 25, 150, height - 75);
    playerCardsPanel.setBackground(Color.BLACK);

    rollDiceButton = new JButton("Jogar Dados");
    rollDiceButton.setBounds(width / 2 - 245, height - 150, 150, 40);
    rollDiceButton.setBackground(new Color(255, 0, 0));
    rollDiceButton.setForeground(Color.WHITE);
    rollDiceButton.addActionListener(this::rollDice);

    saveGameButton = new JButton("Salvar Jogo");
    saveGameButton.setBounds((width / 2) - 75, height - 150, 150, 40);
    saveGameButton.setBackground(new Color(255, 0, 0));
    saveGameButton.setForeground(Color.WHITE);
    saveGameButton.addActionListener(this::saveGame);

    sellPropertyButton = new JButton("Vender Propriedade");
    sellPropertyButton.setBounds((width / 2) + 95, height - 150, 150, 40);
    sellPropertyButton.setBackground(new Color(255, 0, 0));
    sellPropertyButton.setForeground(Color.WHITE);
    sellPropertyButton.addActionListener(this::sellProperty);

    setupPanel.add(dice1Label);
    setupPanel.add(dice2Label);
    setupPanel.add(gameStatus);
    setupPanel.add(playerCardsPanel);
    setupPanel.add(gameBoard);
    setupPanel.add(rollDiceButton);
    setupPanel.add(saveGameButton);
    setupPanel.add(sellPropertyButton);

    setLayout(new BorderLayout());
    add(setupPanel, BorderLayout.CENTER);

    updatePlayerInfo(game.players);
  }

  private void movePlayerToPosition(JPanel playerBall, Player player, int boardX, int boardY) {
    Color color = player.getColor();
    int position = player.getPosition();
    int[][] positions = {
        { 16, 16 }, { 140, 16 }, { 240, 16 }, { 340, 16 }, { 440, 16 }, { 540, 16 },
        { 566, 140 }, { 566, 240 }, { 566, 340 }, { 566, 440 }, { 566, 560 },
        { 440, 566 }, { 340, 566 }, { 240, 566 }, { 140, 566 }, { 16, 566 },
        { 16, 440 }, { 16, 340 }, { 16, 240 }, { 16, 140 }
    };

    playerBall.setBounds(positions[position][0] + boardX, positions[position][1] + boardY, 30, 30);
    playerBall.setBackground(color);
  }

  // Atualiza as informações dos jogadores na tela
  private void updatePlayerInfo(List<Player> players) {
    playerCardsPanel.removeAll(); // Remove cards existentes antes de adicionar os novos

    for (Player player : players) {
      JPanel card = new JPanel();
      card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); // Layout vertical
      card.setBackground(Color.WHITE);
      card.setBorder(BorderFactory.createLineBorder(Color.BLACK)); // Adiciona borda preta ao card

      // Faixa colorida no topo do card
      JPanel colorBand = new JPanel();
      colorBand.setBackground(player.getColor()); // Cor associada ao jogador
      colorBand.setPreferredSize(new Dimension(200, 10)); // Define altura da faixa
      colorBand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10)); // Faz a faixa se estender na largura

      JLabel nameLabel = new JLabel("Nome: " + player.getName());
      nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
      JLabel moneyLabel = new JLabel("Dinheiro: $" + player.getMoney());
      moneyLabel.setFont(new Font("Arial", Font.PLAIN, 12));
      JLabel positionLabel = new JLabel("Posição: " + player.getPosition());
      positionLabel.setFont(new Font("Arial", Font.PLAIN, 12));

      nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
      moneyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
      positionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

      // Adiciona os componentes principais ao card
      card.add(colorBand); // Adiciona a faixa colorida
      card.add(Box.createVerticalStrut(10));
      card.add(nameLabel);
      card.add(Box.createVerticalStrut(5));
      card.add(moneyLabel);
      card.add(Box.createVerticalStrut(5));
      card.add(positionLabel);
      card.add(Box.createVerticalStrut(10));

      // Exibir propriedades possuídas pelo jogador
      JLabel propertiesTitle = new JLabel("Propriedades:");
      propertiesTitle.setFont(new Font("Arial", Font.BOLD, 12));
      propertiesTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
      card.add(propertiesTitle);
      card.add(Box.createVerticalStrut(5));

      // Itera pelas propriedades do jogador
      List<Property> ownedProperties = player.getOwnedProperties(); // Supondo que retorna List<String>
      if (ownedProperties.isEmpty()) {
        JLabel noPropertiesLabel = new JLabel("Nenhuma propriedade.");
        noPropertiesLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        noPropertiesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(noPropertiesLabel);
      } else {
        for (Property property : ownedProperties) {
          JLabel propertyLabel = new JLabel("- " + property.getName());
          propertyLabel.setFont(new Font("Arial", Font.PLAIN, 12));
          propertyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
          card.add(propertyLabel);
        }
      }

      card.add(Box.createVerticalStrut(10)); // Espaço final no card

      playerCardsPanel.add(card);
    }

    playerCardsPanel.revalidate();
    playerCardsPanel.repaint();
  }

  private void rollDice(ActionEvent e) {
    Player currentPlayer = game.players.get(currentPlayerIndex);

    // Verifica se o jogador está na prisão e exibe uma mensagem
    if (currentPlayer.isInPrison()) {
      JOptionPane.showMessageDialog(this, currentPlayer.getName() + " está na prisão e perderá esta rodada.");
      currentPlayer.setInPrison(false);
    } else {
      int startX1 = width / 2 - 100;
      int startY1 = height / 2 - 100;
      int startX2 = width / 2 - 20;
      int startY2 = height / 2 - 20;
      int x1 = startX1 + new Random().nextInt(200) - 100;
      int y1 = startY1 + new Random().nextInt(200) - 100;
      int x2 = startX2 + new Random().nextInt(200) - 100;
      int y2 = startY2 + new Random().nextInt(200) - 100;

      // Aplica o movimento dos dados
      dice1Label.setBounds(x1, y1, 50, 50);
      dice2Label.setBounds(x2, y2, 50, 50);
      dice1 = new Random().nextInt(6) + 1;
      dice2 = new Random().nextInt(6) + 1;

      // Exibe o valor final dos dados
      dice1Label.setIcon(getDiceIcon(dice1));
      dice2Label.setIcon(getDiceIcon(dice2));

      GameController.takeTurn(currentPlayer, dice1 + dice2);
      JPanel playerBall = playerBalls.get(currentPlayer);
      movePlayerToPosition(playerBall, currentPlayer, width / 2 - 306, height / 2 -
          346);

      setupPanel.revalidate();
      setupPanel.repaint();
    }

    // Atualiza o índice do jogador atual e exibe as informações do jogador
    currentPlayerIndex = (currentPlayerIndex + 1) % game.players.size();
    updatePlayerInfo(game.players);
  }

  // Vende uma propriedade do jogador atual
  private void sellProperty(ActionEvent e) {
    Player currentPlayer = game.players.get(currentPlayerIndex);

    if (currentPlayer.getOwnedProperties().isEmpty()) {
      JOptionPane.showMessageDialog(this, "Você não possui propriedades para vender.");
    } else {
      // Exibe uma lista das propriedades do jogador para o usuário escolher
      String[] properties = currentPlayer.getOwnedProperties().stream()
          .map(p -> p.getName() + " ($" + p.getPrice() + ")")
          .toArray(String[]::new);

      String choice = (String) JOptionPane.showInputDialog(
          this,
          currentPlayer.getName() + " escolha uma propriedade para vender:",
          "Vender Propriedade",
          JOptionPane.PLAIN_MESSAGE,
          null,
          properties,
          properties[0]);

      if (choice != null) {
        // Encontra a propriedade selecionada com base na string exibida
        for (Property property : currentPlayer.getOwnedProperties()) {
          String propertyDisplay = property.getName() + " ($" + property.getPrice() + ")";
          if (propertyDisplay.equals(choice)) {
            // Remove a propriedade selecionada
            currentPlayer.sellProperty(property);
            break;
          }
        }
        // Atualiza a interface do jogador
        updatePlayerInfo(game.players);
      }
    }
  }

  // Salva o jogo atual
  private void saveGame(ActionEvent e) {
    try {
      game.saveGame();
      JOptionPane.showMessageDialog(this, "Jogo salvo com sucesso!");
      System.exit(0);
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(this, "Erro ao salvar o jogo: " + ex.getMessage());
    }
  }

  // Atualiza o status do jogo na tela
  public static void updateGameStatus(String message) {
    if (instance != null) {
      instance.gameStatus.setText("<html>" + message + "</html>");
    }
  }

  private ImageIcon getDiceIcon(int value) {
    String path = "Images/Dice" + value + ".png"; // Caminho para a imagem do dado
    ImageIcon originalIcon = new ImageIcon(path);
    Image img = originalIcon.getImage();
    Image resizedImg = img.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
    return new ImageIcon(resizedImg);
  }

  // Atualiza a interface com base no jogador atual
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      IntroView intro = new IntroView(null);
      intro.setVisible(true);

      GameView ui = new GameView(intro.shouldLoadSavedGame());
      ui.setVisible(true);
    });
  }
}