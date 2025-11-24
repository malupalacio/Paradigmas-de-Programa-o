import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Player {
  private String name; // Nome do jogador.
  private int money = 1500; // Dinheiro inicial.
  private int position = 0; // Posição inicial no tabuleiro.
  private boolean bankrupt = false; // Estado de falência.
  private boolean inPrison = false; // Indica se o jogador está na prisão.
  private Color color;
  private List<Property> ownedProperties = new ArrayList<>(); // Lista de propriedades possuídas.

  // Construtor para criar um jogador com um nome.
  Player(String name) {
    this.name = name;
    this.color = ColorUtils.getRandomUnusedColor();
  }

  // Getters e Setters
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getMoney() {
    return money;
  }

  public void setMoney(int money) {
    this.money = money;
  }

  public int getPosition() {
    return position;
  }

  public void setPosition(int position) {
    this.position = position;
  }

  public boolean isBankrupt() {
    return bankrupt;
  }

  public void setBankrupt(boolean bankrupt) {
    this.bankrupt = bankrupt;
  }

  public boolean isInPrison() {
    return inPrison;
  }

  public void setInPrison(boolean inPrison) {
    this.inPrison = inPrison;
  }

  public Color getColor() {
    return color;
  }

  public void setColor(Color color) {
    this.color = color;
  }

  public List<Property> getOwnedProperties() {
    return ownedProperties;
  }

  public void setOwnedProperties(List<Property> ownedProperties) {
    this.ownedProperties = ownedProperties;
  }

  public void addProperty(Property property) {
    if (property != null) { // Verifica se a propriedade não é nula.
      if (ownedProperties.contains(property)) { // Verifica se o jogador já possui a propriedade.
        System.out.println(name + " já possui a propriedade " + property.getName() + ".");
      } else {
        ownedProperties.add(property);
        property.setOwner(this); // Define o jogador como dono da propriedade.
      }
    } else {
      System.out.println("A propriedade fornecida é inválida.");
    }
  }

  // Método para mover o jogador no tabuleiro.
  void move(int steps, List<Property> board) {
    position = (position + steps) % board.size();
  }

  // Método para pagar aluguel ao dono da propriedade onde o jogador caiu.
  void payRent(Property property) {
    if (property.getOwner() != null && property.getOwner() != this) {
      System.out.println(name + " paga aluguel de " + property.getRent() + " para " + property.getOwner().getName());
      this.money -= property.getRent(); // Deduz o aluguel do dinheiro do jogador.
      property.getOwner().setMoney(property.getOwner().getMoney() + property.getRent()); // Adiciona o aluguel ao dono.
      if (this.money < 0)
        tryToAvoidBankruptcy(property.getRent()); // Tenta evitar falência se o saldo ficar negativo.
    }
  }

  // Método para comprar uma propriedade.
  void buyProperty(Property property) {
    if (property.getOwner() == null && this.money >= property.getPrice()) {
      System.out.println(name + " comprou " + property.getName() + " por " + property.getPrice());
      this.money -= property.getPrice(); // Deduz o preço da propriedade do dinheiro do jogador.
      property.setOwner(this); // Define o jogador como dono da propriedade.
      ownedProperties.add(property); // Adiciona a propriedade à lista de propriedades possuídas.
    }
  }

  // Método para vender uma propriedade.
  void sellProperty(Property property) {
    if (ownedProperties.contains(property)) { // Verifica se o jogador realmente possui a propriedade.
      System.out.println(name + " vendeu " + property.getName() + " por " + property.getPrice());
      this.money += property.getPrice(); // Adiciona o valor da venda ao dinheiro do jogador.
      property.setOwner(null); // Remove o dono da propriedade.
      ownedProperties.remove(property); // Remove a propriedade da lista de posses do jogador.
    }
  }

  // Método para tentar evitar falência, permitindo vender propriedades para
  // cobrir uma dívida.
  void tryToAvoidBankruptcy(int debt) {
    Scanner scanner = new Scanner(System.in);
    System.out.println(name + " está sem dinheiro para pagar uma dívida de " + debt);
    if (!ownedProperties.isEmpty()) { // Verifica se o jogador possui propriedades.
      System.out.println("Você possui as seguintes propriedades:");
      for (int i = 0; i < ownedProperties.size(); i++) {
        System.out.println((i + 1) + ". " + ownedProperties.get(i).getName() + " (Preço: "
            + ownedProperties.get(i).getPrice() + ")");
      }
      System.out.println("Deseja vender uma propriedade para continuar? (s/n)");
      String choice = scanner.nextLine();
      if (choice.equalsIgnoreCase("s")) { // Caso o jogador opte por vender.
        System.out.println("Escolha uma propriedade para vender:");
        int propertyIndex = scanner.nextInt() - 1;
        scanner.nextLine(); // Limpa o buffer do scanner.
        if (propertyIndex >= 0 && propertyIndex < ownedProperties.size()) {
          sellProperty(ownedProperties.get(propertyIndex)); // Vende a propriedade escolhida.
          if (money >= debt) { // Verifica se conseguiu cobrir a dívida.
            System.out.println(name + " conseguiu pagar a dívida após a venda!");
            return;
          }
        }
      }
    }
    System.out.println(name + " foi à falência!"); // Declara falência caso não consiga cobrir a dívida.
    bankrupt = true;
  }
}