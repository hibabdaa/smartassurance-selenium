package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccueilPage extends BasePage {

    public AccueilPage(WebDriver driver) {
        super(driver);
    }

    public AccueilPage ouvrir() {
        ouvrir("/");
        attendreTitre("Pourquoi choisir SmartAssurance");
        return this;
    }

    /** Bouton principal : son libellé et sa destination dépendent du rôle connecté. */
    public void cliquerBoutonPrincipal(String libelle) {
        cliquer(By.xpath("//main//a[normalize-space()=\"" + libelle + "\"]"));
    }

    public void attendreMenuVisiteur() {
        visible(By.xpath("//nav//a[normalize-space()='Se connecter']"));
    }
}
