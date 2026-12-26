package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdminDashboardPage extends BasePage {

    public AdminDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void attendreChargement() {
        attendreTitre("Espace Administrateur");
    }

    public void ouvrirGestionUtilisateurs() {
        cliquer(By.cssSelector("main a[href='/admin/utilisateurs']"));
    }
}
