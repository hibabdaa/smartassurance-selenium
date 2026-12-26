package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Détail en lecture seule, commun à /demandes/{id} et /client/demandes/{id}. */
public class DemandeDetailsPage extends BasePage {

    public DemandeDetailsPage(WebDriver driver) {
        super(driver);
    }

    public DemandeDetailsPage ouvrirGestionnaire(long id) {
        ouvrir("/demandes/" + id);
        return this;
    }

    public DemandeDetailsPage ouvrirClient(long id) {
        ouvrir("/client/demandes/" + id);
        return this;
    }

    public void attendreDemande(long id) {
        attendreTitre("emande #" + id);
    }

    public String contenu() {
        return visible(By.cssSelector("main .card")).getText();
    }

    public void retour() {
        cliquer(By.xpath("//main//button[contains(normalize-space(),'Retour')]"));
    }
}
