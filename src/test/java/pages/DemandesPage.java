package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Lignes identifiées par « #id ». C'est ici, et non sur la page de détail, que se trouvent Valider et Rejeter. */
public class DemandesPage extends TableauPage {

    public DemandesPage(WebDriver driver) {
        super(driver);
    }

    public DemandesPage ouvrir() {
        ouvrir("/demandes");
        attendreChargement();
        return this;
    }

    public void attendreChargement() {
        attendreTitre("Gestion des Demandes");
    }

    public void nouvelleDemande() {
        cliquer(By.cssSelector("main a[href='/demandes/new']"));
    }

    public void voirDetails(long id) {
        cliquerLigne("#" + id, "Détails");
    }

    public void valider(long id) {
        cliquerLigne("#" + id, "Valider");
    }

    public void rejeter(long id) {
        cliquerLigne("#" + id, "Rejeter");
    }
}
