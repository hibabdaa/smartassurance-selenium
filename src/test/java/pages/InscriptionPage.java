package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class InscriptionPage extends BasePage {

    private static final By ERREUR = By.xpath("//main//form/preceding-sibling::div[not(.//h2)]");

    public InscriptionPage(WebDriver driver) {
        super(driver);
    }

    public InscriptionPage ouvrir() {
        ouvrir("/register");
        attendreTitre("Créer un compte");
        return this;
    }

    public void inscrire(String username, String password, String type, String nom) {
        saisir(By.name("username"), username);
        saisir(By.name("password"), password);
        choisir(By.name("type"), type);
        saisir(By.name("nom"), nom);
        saisir(By.name("email"), username + "@test.ma");
        saisir(By.name("telephone"), "0600000000");
        cliquer(By.cssSelector("main form button[type='submit']"));
    }

    /** Cette page confirme par un alert() natif et non par un Toast. */
    public String accepterAlerte() {
        var alerte = attendre().until(ExpectedConditions.alertIsPresent());
        String texte = alerte.getText();
        alerte.accept();
        return texte;
    }

    public String erreur() {
        return visible(ERREUR).getText();
    }
}
