import ui.ConsoleUI;
import service.NetworkSingleton;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("\n--- Duck Social Network: Initializare Sistem ---");

            NetworkSingleton network = NetworkSingleton.getInstance();

            System.out.println("\n--- Pornire Consola (Aplicația Rulează) ---");
            ConsoleUI console = new ConsoleUI();
            console.start();

        } catch (Exception e) {
            System.err.println("\n--- EROARE FATALA LA PORNIRE ---");
            System.err.println("Aplicația nu a putut porni din cauza unei erori de configurare sau de conexiune la baza de date.");
            System.err.println("Mesajul sistemului: " + e.getMessage());
        }
    }
}