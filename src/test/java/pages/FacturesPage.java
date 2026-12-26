package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Lignes identifiées par la référence de la facture. */
public class FacturesPage extends TableauPage {

    public FacturesPage(WebDriver driver) {
        super(driver);
    }

    public FacturesPage ouvrir() {
        ouvrir("/factures");
        attendreChargement();
        return this;
    }

    public void attendreChargement() {
        attendreTitre("Gestion des Factures");
    }

    public void creer(String reference, String clientId, String montantHt, String tauxTva) {
        cliquer(By.xpath("//button[normalize-space()='+ Nouvelle facture']"));
        saisir(By.id("reference"), reference);
        choisir(By.id("clientId"), clientId);
        saisir(By.id("montantHt"), montantHt);
        saisir(By.id("tauxTva"), tauxTva);
        cliquer(By.cssSelector("main form button[type='submit']"));
    }

    public void emettre(String reference) {
        cliquerLigne(reference, "Émettre");
    }

    public void payer(String reference) {
        cliquerLigne(reference, "Payer");
    }

    /** Ouvre la modale de confirmation. */
    public void annuler(String reference) {
        cliquerLigne(reference, "Annuler");
    }

    public void exporterExcel() {
        cliquer(By.xpath("//button[normalize-space()='Exporter Excel']"));
    }
}
