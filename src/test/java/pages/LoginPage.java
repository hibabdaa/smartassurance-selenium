package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.TestConfig.Compte;

public class LoginPage extends BasePage {

    // Les champs n'ont ni id ni name : seul leur type les distingue.
    private static final By USERNAME = By.cssSelector("main form input[type='text']");
    private static final By PASSWORD = By.cssSelector("main form input[type='password']");
    private static final By VALIDER = By.cssSelector("main form button[type='submit']");
    /** Bloc d'erreur sans classe : le frère du formulaire qui ne contient pas le titre. */
    private static final By ERREUR = By.xpath("//main//form/preceding-sibling::div[not(.//h2)]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage ouvrir() {
        ouvrir("/login");
        attendreTitre("Connexion");
        return this;
    }

    public void soumettre(String username, String password) {
        saisir(USERNAME, username);
        saisir(PASSWORD, password);
        cliquer(VALIDER);
    }

    public void connecter(Compte compte) {
        ouvrir().soumettre(compte.username, compte.password);
        attendreUrl(compte.accueil);
    }

    public String erreur() {
        return visible(ERREUR).getText();
    }
}
