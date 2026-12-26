package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Lignes identifiées par le nom d'utilisateur. Les champs n'ont ni id ni name : on utilise type et placeholder. */
public class AdminUtilisateursPage extends TableauPage {

    private static final By USERNAME = By.cssSelector("form input[placeholder='ex: gestionnaire2']");
    private static final By PASSWORD = By.cssSelector("form input[type='password']");
    private static final By ROLE = By.cssSelector("form select");
    private static final By EMAIL = By.cssSelector("form input[type='email']");
    private static final By NOM = By.cssSelector("form input[placeholder='ex: SARL Tech']");
    private static final By VALIDER = By.cssSelector("form button[type='submit']");

    public AdminUtilisateursPage(WebDriver driver) {
        super(driver);
    }

    public AdminUtilisateursPage ouvrir() {
        ouvrir("/admin/utilisateurs");
        attendreChargement();
        return this;
    }

    public void attendreChargement() {
        attendreTitre("Gestion des Utilisateurs");
    }

    public void creerClient(String username, String password, String nom) {
        remplirCreation(username, password, "CLIENT");
        saisir(NOM, nom);
        cliquer(VALIDER);
    }

    /** GESTIONNAIRE ou ADMIN : le formulaire ne demande pas de nom. */
    public void creerCompteInterne(String username, String password, String role) {
        remplirCreation(username, password, role);
        cliquer(VALIDER);
    }

    private void remplirCreation(String username, String password, String role) {
        cliquer(By.xpath("//button[normalize-space()='+ Nouvel Utilisateur']"));
        saisir(USERNAME, username);
        saisir(PASSWORD, password);
        choisir(ROLE, role);
        saisir(EMAIL, username + "@test.ma");
    }

    public void modifier(String username, String email, String role) {
        cliquerLigne(username, "Modifier");
        saisir(EMAIL, email);
        choisir(ROLE, role);
        cliquer(VALIDER);
    }

    public void desactiver(String username) {
        cliquerLigne(username, "Désactiver");
    }
}
