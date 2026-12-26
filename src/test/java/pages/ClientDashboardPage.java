package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ClientDashboardPage extends BasePage {

    public ClientDashboardPage(WebDriver driver) {
        super(driver);
    }

    public ClientDashboardPage ouvrir() {
        ouvrir("/client/dashboard");
        return this;
    }

    public void attendreChargement(String username) {
        attendreTitre("Bonjour, " + username);
        attendreTitre("Mes Demandes");
    }

    public void attendreAucuneDemande() {
        visible(By.xpath("//p[contains(.,\"aucune demande en cours\")]"));
    }

    public String carte(long id) {
        return visible(By.xpath("//div[contains(@class,'card')][.//h3[normalize-space()='Demande #" + id + "']]")).getText();
    }

    public void nouvelleDemande() {
        cliquer(By.cssSelector("main a[href='/client/demandes/new']"));
    }

    public void voirDetails(long id) {
        cliquer(By.cssSelector("main a[href='/client/demandes/" + id + "']"));
    }
}
