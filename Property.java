public class Property {
  private String name; // Nome da propriedade.
  private int price; // Preço da propriedade.
  private int rent; // Valor do aluguel cobrado.
  private Player owner; // Jogador que possui a propriedade.

  // Construtor para inicializar uma propriedade.
  Property(String name, int price, int rent) {
    this.name = name;
    this.price = price;
    this.rent = rent;
    this.owner = null; // Inicialmente, a propriedade não tem dono.
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getPrice() {
    return price;
  }

  public void setPrice(int price) {
    this.price = price;
  }

  public int getRent() {
    return rent;
  }

  public void setRent(int rent) {
    this.rent = rent;
  }

  public Player getOwner() {
    return owner;
  }

  public void setOwner(Player owner) {
    this.owner = owner;
  }
}