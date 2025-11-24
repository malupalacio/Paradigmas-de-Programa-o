import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import javax.swing.JOptionPane;

// Classe principal do jogo.
public class GameController {
    static List<Property> board = new ArrayList<>(); // Tabuleiro do jogo, representado por uma lista de propriedades.
    static List<Player> players = new ArrayList<>(); // Lista de jogadores.
    static Random random = new Random(); // Gerador de números aleatórios para eventos como rolar dados.

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        // Menu inicial para selecionar Novo Jogo ou Carregar Jogo.
        System.out.println("1. Novo Jogo");
        System.out.println("2. Carregar Jogo");
        int option = scanner.nextInt();
        scanner.nextLine(); // Limpa o buffer.

        if (option == 1) {
            System.out.println("Quantos jogadores irão jogar?");
            int playerCount = scanner.nextInt(); // Captura a quantidade de jogadores.
            scanner.nextLine(); // Limpa o buffer.

            List<String> playerNames = new ArrayList<>(); // Lista para armazenar os nomes dos jogadores.
            for (int i = 0; i < playerCount; i++) {
                System.out.println("Nome do Jogador " + (i + 1) + ":");
                String name = scanner.nextLine();
                playerNames.add(name.trim());
            }

            // Passa os nomes capturados para configurar o jogo
            setupGame(playerNames);

        } else if (option == 2) {
            if (!loadGame()) { // Tenta carregar o jogo salvo.
                System.out.println("Nenhum jogo salvo encontrado. Saindo...");
                return;
            }
        } else {
            System.out.println("Opção inválida. Saindo...");
            return;
        }

        int turn = 0; // Controla o turno do jogo.
        while (players.size() > 1) { // Continua enquanto houver mais de um jogador.
            Player currentPlayer = players.get(turn % players.size()); // Seleciona o jogador do turno atual.
            if (!currentPlayer.isBankrupt()) {
                if (currentPlayer.isInPrison()) { // Verifica se o jogador está na prisão.
                    System.out.println(currentPlayer.getName() + " está na prisão e perderá esta rodada.");
                    currentPlayer.setInPrison(false); // Sai da prisão no próximo turno.
                } else {
                    System.out.println("\nTurno de " + currentPlayer.getName());
                    System.out
                            .println(currentPlayer.getName() + " está na posição " + currentPlayer.getPosition()
                                    + " e tem $"
                                    + currentPlayer.getMoney());
                    System.out.println("Pressione ENTER para jogar o dado ou digite 'salvar' para salvar e sair.");
                    String choice = scanner.nextLine();
                    if (choice.equalsIgnoreCase("salvar")) {
                        saveGame(); // Salva o jogo.
                        System.out.println("Jogo salvo. Até a próxima!");
                        return;
                    }
                    int dice1 = random.nextInt(6) + 1;
                    int dice2 = random.nextInt(6) + 1;
                    takeTurn(currentPlayer, dice1 + dice2); // Realiza o turno do jogador.
                }
            }
            turn++; // Avança para o próximo turno.
        }
        System.out.println("O vencedor é " + players.get(0).getName() + "! Parabéns!"); // Declara o vencedor.
        scanner.close();
    }

    static void setupGame(List<String> playerNames) { // Inicializza o jogo.
        board.add(new Property("Início", 0, 0));
        board.add(new Property("Dinf", 300, 50));
        board.add(new Property("Sorte ou Azar", 0, 0));
        board.add(new Property("Campus Botanico", 400, 70));
        board.add(new Property("Centro de CWB", 160, 80));

        board.add(new Property("Prisão", 0, 0));
        board.add(new Property("Mansao do Guedes", 1000, 120));
        board.add(new Property("Sorte ou Azar", 0, 0));
        board.add(new Property("Casa de apostas", 700, 130));
        board.add(new Property("Bar do Pedrão", 250, 50));

        board.add(new Property("Parada Livre", 0, 0));
        board.add(new Property("Batcaverna", 750, 100));
        board.add(new Property("Sorte ou Azar", 0, 0));
        board.add(new Property("Casinhas", 350, 50));
        board.add(new Property("Casa do CR7", 1000, 200));

        board.add(new Property("Vá para Prisão", 0, 0));
        board.add(new Property("Estadio do Coxa", 350, 40));
        board.add(new Property("Caad", 250, 30));
        board.add(new Property("Sorte ou Azar", 0, 0));
        board.add(new Property("Shed Club", 650, 85));

        // Adiciona os jogadores com os nomes fornecidos à lista de jogadores
        for (String name : playerNames) {
            players.add(new Player(name));
        }
    }

    // Método para realizar o turno de um jogador
    static void takeTurn(Player player, int moves) { // Turno de cada jogador
        player.move(moves, board); // Se move pelo tabuleiro

        Property currentProperty = board.get(player.getPosition());
        GameView.updateGameStatus(player.getName() + " tirou " + moves + " caiu em " + currentProperty.getName());

        switch (currentProperty.getName()) {
            case "Sorte ou Azar":
                handleChanceOrLuck(player);
                break;
            case "Vá para Prisão":
                GameView.updateGameStatus(player.getName() + " foi para a prisão e perderá a próxima rodada.");
                JOptionPane.showMessageDialog(null, player.getName() + ", você foi para a prisão e perdera a proxima rodada!");
                player.setInPrison(true);
                player.setPosition(5);
                break;
            case "Prisão":
                if (player.getMoney() >= 80) {
                    player.setMoney(player.getMoney() - 80);
                    JOptionPane.showMessageDialog(null, player.getName() + ", você teve que pagar $80 na prissão!", "Prisão",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null, player.getName() + ", você não tem dinheiro suficiente para pagar, faliu!", "Prisão",
                            JOptionPane.INFORMATION_MESSAGE);
                }
                player.setMoney(player.getMoney() - 80);

                // Verifica se o jogador faliu após pagar a fiança
                if (player.getMoney() < 0) {
                    handleBankruptcy(player);
                }
            default:
                if (currentProperty.getOwner() == null && currentProperty.getPrice() > 0) {
                    if (currentProperty.getPrice() > player.getMoney()) {
                        JOptionPane.showMessageDialog(null,
                                player.getName() + " não tem dinheiro suficiente para a propriedade " + currentProperty.getName() + "!");
                        break;
                    }

                    int choice = JOptionPane.showConfirmDialog(
                            null, player.getName() +
                            ", você deseja comprar a propriedade " + currentProperty.getName() + " por $"
                                    + currentProperty.getPrice() + "?",
                            "Compra de Propriedade",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE);

                    if (choice == JOptionPane.YES_OPTION) {
                        player.buyProperty(currentProperty);
                        JOptionPane.showMessageDialog(null, "Você comprou a propriedade " + player.getName() + "!");
                    } else if (choice == JOptionPane.NO_OPTION) {
                        JOptionPane.showMessageDialog(null, player.getName() + " optou por não comprar a propriedade.");
                    }
                } else if (currentProperty.getOwner() != null && !currentProperty.getOwner().equals(player)) {
                    int rent = currentProperty.getRent(); // Calcula o aluguel da propriedade

                    // Se o jogador tiver dinheiro suficiente, paga o aluguel
                    if (player.getMoney() >= rent) {
                        player.payRent(currentProperty);
                        GameView.updateGameStatus(player.getName() + " pagou $" + rent + " de aluguel para "
                                + currentProperty.getOwner().getName() + " pela propriedade " + currentProperty.getName());
                        JOptionPane.showMessageDialog(null, player.getName() + ", você pagou $" + rent
                                + " de aluguel para " + currentProperty.getOwner().getName() + "!");
                    } else {
                        JOptionPane.showMessageDialog(null, player.getName() + ", você não tem dinheiro suficiente para pagar!", "Aluguel",
                                JOptionPane.INFORMATION_MESSAGE);
                        handleBankruptcy(player);
                    }
                }
                break;
        }

        // Verifica se o jogador faliu após o turno
        if (player.getMoney() < 0) {
            handleBankruptcy(player);
        }
    }

    // Método para lidar com eventos de sorte ou azar
    static void handleChanceOrLuck(Player player) {
        String[] events = {
                "perca $200 por apostar no tigrinho!",
                "pague $150 por multas.",
                "ganhe $100 em um sorteio.",
                "perda de $50 por despesas imprevistas.",
                "receba $50 de presente de aniversário.",
                "apostou no Vasco perca $80."
        };
        int[] values = { -200, -150, 100, -50, 50, -80 }; // Criamos um vetor com alguns eventos de sorte ou azar

        int eventIndex = random.nextInt(events.length); // A chance de vir um dos 5 eh aleatoria
        String eventMessage = events[eventIndex];
        int value = values[eventIndex];

        // Exibe o evento sorte ou azar em um modal
        JOptionPane.showMessageDialog(null, player.getName() + ", " + eventMessage, "Sorte ou Azar", JOptionPane.INFORMATION_MESSAGE);

        // Se o jogador tiver dinheiro suficiente, aplica o valor do evento
        if (player.getMoney() >= Math.abs(value)) {
            player.setMoney(player.getMoney() + value);
        } else {
            JOptionPane.showMessageDialog(null, player.getName() + ", você não tem dinheiro suficiente para pagar!", "Sorte ou Azar",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Se o jogador não tiver dinheiro suficiente, ele faliu
            handleBankruptcy(player);
        }
    }

    // Método para lidar com a falência de um jogador
    static void handleBankruptcy(Player player) {

        // Se o jogador falir libera as propriedades dele
        for (Property property : board) {
            if (property.getOwner() != null && property.getOwner().equals(player)) {
                property.setOwner(null); // Libera a propriedade
            }
        }

        // Remove o jogador da lista de jogadores
        players.remove(player);

        // Exibe uma mensagem de falência
        JOptionPane.showMessageDialog(null, player.getName() + ", você faliu e está fora do jogo!", "Falência",
                JOptionPane.INFORMATION_MESSAGE);
        
        // Atualiza o estado do jogo
        GameView.updateGameStatus(player.getName() + " faliu e está fora do jogo!");
    
        // Verifica se resta apenas um jogador para declarar o vencedor
        if (players.size() == 1) {
            JOptionPane.showMessageDialog(null, "O vencedor é " + players.get(0).getName() + "! Parabéns!", "Vencedor",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Fecha o jogo depois de declarar o vencedor
            System.exit(0);
        }
    }

    // Método para salvar o jogo
    static void saveGame() throws IOException {
        // Inicia a escrita no arquivo de salvamento.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("savegame.txt"))) {
            writer.write(players.size() + "\n"); // Salva o número de jogadores.
            // Salva os dados de cada jogador.
            for (Player player : players) {
                writer.write(player.getName() + "," + player.getMoney() + "," + player.getPosition() + ","
                        + player.isBankrupt() + ","
                        + player.isInPrison() + "\n");
            }
            // Salva os dados das propriedades do tabuleiro.
            for (Property property : board) {
                writer.write(property.getName() + "," + property.getPrice() + "," + property.getRent() + ","
                        + (property.getOwner() != null ? property.getOwner().getName() : "null") + "\n");
            }
        }
    }

    // Método para carregar um jogo salvo
    static boolean loadGame() throws IOException {
        // Verifica se o arquivo de salvamento existe.
        File file = new File("savegame.txt");
        if (!file.exists())
            return false; // Se não existir, retorna falso, indicando que não há jogo salvo.

        // Inicia a leitura do arquivo de salvamento.
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            // Lê o número de jogadores salvos.
            int playerCount = Integer.parseInt(reader.readLine());
            players.clear(); // Limpa a lista de jogadores antes de carregar os dados.

            // Carrega os dados de cada jogador.
            for (int i = 0; i < playerCount; i++) {
                String[] playerData = reader.readLine().split(","); // Divide os dados do jogador em partes.
                Player player = new Player(playerData[0]); // Cria um novo jogador com o nome carregado.
                player.setMoney(Integer.parseInt(playerData[1])); // Define o dinheiro do jogador.
                player.setPosition(Integer.parseInt(playerData[2])); // Define a posição do jogador no tabuleiro.
                player.setBankrupt(Boolean.parseBoolean(playerData[3]));// Define se o jogador está falido.
                player.setInPrison(Boolean.parseBoolean(playerData[4]));// Define se o jogador está na prisão.

                players.add(player); // Adiciona o jogador à lista de jogadores.
            }

            board.clear(); // Limpa o tabuleiro antes de carregar os dados.

            // Carrega os dados de cada propriedade.
            String line;
            while ((line = reader.readLine()) != null) {
                String[] propertyData = line.split(","); // Divide os dados da propriedade em partes.
                Property property = new Property(
                        propertyData[0], // Nome da propriedade.
                        Integer.parseInt(propertyData[1]), // Preço da propriedade.
                        Integer.parseInt(propertyData[2]) // Aluguel da propriedade.
                );
                // Verifica se a propriedade tem um dono.
                if (!propertyData[3].equals("null")) {
                    for (Player player : players) {
                        if (player.getName().equals(propertyData[3])) { // Encontra o dono pelo nome.
                            property.setOwner(player); // Define o dono da propriedade.
                            player.addProperty(property); // Adiciona a propriedade à lista do dono.
                        }
                    }
                }
                board.add(property); // Adiciona a propriedade ao tabuleiro.
            }
        }
        return true; // Retorna verdadeiro, indicando que o jogo foi carregado com sucesso.
    }

    // Método para agrupar as propriedades por grupos
    public static List<List<Property>> getPropertiesByGroups(List<Property> properties) {
        // Listas para os 4 grupos
        List<Property> group1 = new ArrayList<>();
        List<Property> group2 = new ArrayList<>();
        List<Property> group3 = new ArrayList<>();
        List<Property> group4 = new ArrayList<>();

        // Definindo a lógica de separação (exemplo com base no preço)
        for (Property property : properties) {
            if (property.getPrice() < 200) {
                group1.add(property); // Grupo 1: Preço menor que 200
            } else if (property.getPrice() >= 200 && property.getPrice() < 500) {
                group2.add(property); // Grupo 2: Preço entre 200 e 500
            } else if (property.getPrice() >= 500 && property.getPrice() < 800) {
                group3.add(property); // Grupo 3: Preço entre 500 e 800
            } else {
                group4.add(property); // Grupo 4: Preço maior que 800
            }
        }

        // Adicionando as listas em uma lista de grupos
        List<List<Property>> groups = new ArrayList<>();
        groups.add(group1);
        groups.add(group2);
        groups.add(group3);
        groups.add(group4);

        return groups;
    }
}