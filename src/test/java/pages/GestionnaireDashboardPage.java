package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class GestionnaireDashboardPage extends BasePage {

    public GestionnaireDashboardPage(WebDriver driver) {
        super(driver);
    }

    public GestionnaireDashboardPage ouvrir() {
        ouvrir("/gestionnaire/dashboard");
        attendreChargement();
        return this;
    }

    public void attendreChargement() {
        attendreTitre("Espace Gestionnaire");
    }

    /** Les trois compteurs valent 0 avant le chargement : on attend que leur somme soit positive. */
    public void attendreDemandesComptees() {
        attendre().until(d -> compteur("En attente") + compteur("Validées") + compteur("Rejetées") > 0);
    }

    private int compteur(String libelle) {
        By valeur = By.xpath("//main//p[normalize-space()='" + libelle + "']/preceding-sibling::h2");
        return Integer.parseInt(driver.findElement(valeur).getText().trim());
    }

    public void voirToutesLesDemandes() {
        cliquer(By.cssSelector("main a[href='/demandes']"));
    }

    public void ajouterUneDemande() {
        cliquer(By.cssSelector("main a[href='/demandes/new']"));
    }
}
