import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class Culture {
    private String nom;
    private double superficie;
    private double rendement;

    public Culture(String nom, double superficie, double rendement) {
        this.nom = nom;
        this.superficie = superficie;
        this.rendement = rendement;
    }

    public String getNom() {
        return nom;
    }

    public double getSuperficie() {
        return superficie;
    }

    public double getRendement() {
        return rendement;
    }
}

class ParcCulture {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/parc_db?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "amina2026";
    private List<Culture> cultures;

    public ParcCulture() {
        this.cultures = new ArrayList<>();
    }

    public void ajouterCulture(String nom, double superficie, double rendement) {
        Culture c = new Culture(nom, superficie, rendement);
        cultures.add(c);
        sauvegarderEnBDD(c);
    }

    private void sauvegarderEnBDD(Culture c) {
        String sql = "INSERT INTO cultures (nom, surface, rendement_hectare, type_culture) VALUES (?, ?, ?, 'AUTRE')";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNom());
            stmt.setDouble(2, c.getSuperficie());
            stmt.setDouble(3, c.getRendement());

            stmt.executeUpdate();
            System.out.println("-> " + c.getNom() + " enregistré en BDD.");

        } catch (SQLException e) {
            System.err.println("Erreur d'insertion BDD pour " + c.getNom() + " : " + e.getMessage());
        }
    }

    public void afficherBilan() {
        System.out.println("=== Bilan du parc de cultures ===");
        double productionTotale = 0;
        double besoinEauTotal = 0;

        for (Culture c : cultures) {
            System.out.printf("%-10s | %4.1f ha | %6.2f t%n", c.getNom(), c.getSuperficie(), c.getRendement());
            productionTotale += c.getRendement();
            besoinEauTotal += c.getSuperficie() * 1500;
        }

        System.out.println("-----------------------------------");
        System.out.printf("Production totale : %.2f t%n", productionTotale);
        System.out.printf("Besoin en eau total : %.2f m3%n", besoinEauTotal);
    }
}
public class ParcCultureBDD{
    public static void main(String[] args) {
        ParcCulture parc = new ParcCulture();

        parc.ajouterCulture("Ble", 10.0, 65.0);
        parc.ajouterCulture("Mais", 8.0, 72.0);
        parc.ajouterCulture("Tomate", 3.0, 108.0);
        parc.ajouterCulture("Pommier", 5.0, 16.0);

        System.out.println();
        parc.afficherBilan();
    }
}