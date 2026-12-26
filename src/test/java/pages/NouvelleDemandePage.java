package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.TestConfig;

/** Formulaire de demande, commun à /demandes/new (gestionnaire) et /client/demandes/new (client). */
public class NouvelleDemandePage extends BasePage {

    public NouvelleDemandePage(WebDriver driver) {
        super(driver);
    }

    public void attendreFormulaire(String titre) {
        attendreTitre(titre);
        visible(By.name("montant"));
    }

    /** Réservé au gestionnaire : le client connecté n'a pas ce champ. */
    public void choisirClient(String clientId) {
        choisir(By.name("clientId"), clientId);
    }

    public void remplir(String type, String montant, String dateSoin, String description) {
        choisir(By.name("type"), type);
        saisir(By.name("montant"), montant);
        saisirDate(By.name("dateSoin"), dateSoin);
        saisir(By.name("description"), description);
    }

    public void soumettre() {
        cliquer(By.cssSelector("main form button[type='submit']"));
    }

    /** Le backend interroge Ollama avant de répondre : attente longue. */
    public void attendreSucces(String message) {
        attendreToast(message, TestConfig.DEMANDE_TIMEOUT);
    }

    public boolean montantEstInvalide() {
        return estPresent(By.cssSelector("input[name='montant']:invalid"));
    }

    public void annuler() {
        cliquer(By.xpath("//main//form//button[normalize-space()='Annuler']"));
    }
}
