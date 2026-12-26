package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Page contenant un tableau, dont chaque ligne est identifiée par le texte exact d'une de ses cellules. */
public abstract class TableauPage extends BasePage {

    protected TableauPage(WebDriver driver) {
        super(driver);
    }

    private static String ligne(String cle) {
        return "//table/tbody/tr[td[normalize-space()='" + cle + "']]";
    }

    private static By bouton(String cle, String libelle) {
        return By.xpath(ligne(cle) + "//button[normalize-space()='" + libelle + "']");
    }

    public String texteLigne(String cle) {
        return visible(By.xpath(ligne(cle))).getText();
    }

    public List<String> entetes() {
        return driver.findElements(By.cssSelector("table thead th")).stream().map(WebElement::getText).toList();
    }

    public void attendreBadge(String cle, String valeur) {
        visible(By.xpath(ligne(cle) + "//span[contains(@class,'badge')][normalize-space()='" + valeur + "']"));
    }

    protected void cliquerLigne(String cle, String libelle) {
        cliquer(bouton(cle, libelle));
    }

    /** À appeler une fois la ligne affichée dans son état attendu. */
    public boolean aBouton(String cle, String libelle) {
        attendre().until(ExpectedConditions.presenceOfElementLocated(By.xpath(ligne(cle))));
        return estPresent(bouton(cle, libelle));
    }
}
