package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.TestConfig;

import java.time.Duration;

/** Attentes, saisies et éléments communs à toutes les pages (menu, Toast, ConfirmModal). */
public abstract class BasePage {

    private static final By DECONNEXION = By.xpath("//nav//button[normalize-space()='Déconnexion']");
    /** Le Toast n'a ni classe ni id : on le repère par son bouton de fermeture « × ». */
    private static final By TOAST = By.xpath("//button[normalize-space()='×']/preceding-sibling::p");
    private static final String MODALE = "//h3[normalize-space()='Confirmation']/..";

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected WebDriverWait attendre(Duration duree) {
        WebDriverWait attente = new WebDriverWait(driver, duree);
        attente.ignoring(StaleElementReferenceException.class);
        return attente;
    }

    protected WebDriverWait attendre() {
        return attendre(TestConfig.TIMEOUT);
    }

    protected void ouvrir(String chemin) {
        driver.get(TestConfig.BASE_URL + chemin);
    }

    protected WebElement visible(By selecteur) {
        return attendre().until(ExpectedConditions.visibilityOfElementLocated(selecteur));
    }

    protected boolean estPresent(By selecteur) {
        return !driver.findElements(selecteur).isEmpty();
    }

    protected void attendreTitre(String titre) {
        visible(By.xpath("//main//*[self::h1 or self::h2][contains(normalize-space(),\"" + titre + "\")]"));
    }

    /** Centre l'élément (menu fixe en haut) et réessaie tant qu'un Toast le recouvre. */
    protected void cliquer(By selecteur) {
        attendre().ignoring(ElementClickInterceptedException.class).until(d -> {
            WebElement element = ExpectedConditions.elementToBeClickable(selecteur).apply(d);
            if (element == null) {
                return false;
            }
            ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block:'center',behavior:'instant'})", element);
            element.click();
            return true;
        });
    }

    protected void saisir(By selecteur, String valeur) {
        visible(selecteur).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, valeur);
    }

    protected void choisir(By selecteur, String valeur) {
        By option = By.cssSelector("option[value='" + valeur + "']");
        attendre().until(ExpectedConditions.presenceOfNestedElementLocatedBy(selecteur, option));
        new Select(driver.findElement(selecteur)).selectByValue(valeur);
    }

    /** Le format d'un champ date dépend de la langue du navigateur : on passe par le setter natif, que React écoute. */
    protected void saisirDate(By selecteur, String dateIso) {
        ((JavascriptExecutor) driver).executeScript(
                "Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(arguments[0],arguments[1]);"
                        + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));",
                visible(selecteur), dateIso);
    }

    // --- Éléments communs ---

    public void attendreUrl(String chemin) {
        attendre().until(ExpectedConditions.urlToBe(TestConfig.BASE_URL + chemin));
    }

    public void attendreToast(String texte) {
        attendreToast(texte, TestConfig.TIMEOUT);
    }

    protected void attendreToast(String texte, Duration duree) {
        attendre(duree).until(ExpectedConditions.textToBePresentInElementLocated(TOAST, texte));
    }

    public String messageModale() {
        return visible(By.xpath(MODALE + "/p")).getText();
    }

    public void confirmerModale() {
        fermerModale("Oui, confirmer");
    }

    public void refuserModale() {
        fermerModale("Annuler");
    }

    private void fermerModale(String bouton) {
        cliquer(By.xpath(MODALE + "//button[normalize-space()='" + bouton + "']"));
        attendre().until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(MODALE)));
    }

    public void allerPar(String lienMenu) {
        cliquer(By.xpath("//nav//a[normalize-space()='" + lienMenu + "']"));
    }

    public void seDeconnecter() {
        cliquer(DECONNEXION);
    }

    public boolean estConnecte() {
        return estPresent(DECONNEXION);
    }
}
