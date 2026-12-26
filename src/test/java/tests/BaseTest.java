package tests;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import pages.LoginPage;
import utils.TestConfig;
import utils.TestConfig.Compte;
import utils.WebDriverFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Un navigateur par classe, une session vierge par test. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class BaseTest {

    protected WebDriver driver;
    protected Path telechargements;

    /** En cas d'échec : capture d'écran dans target/screenshots. */
    @RegisterExtension
    final AfterTestExecutionCallback captureSiEchec = contexte -> {
        if (contexte.getExecutionException().isPresent() && driver != null) {
            Path dossier = Files.createDirectories(Path.of("target", "screenshots"));
            byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(dossier.resolve(getClass().getSimpleName() + "-"
                    + contexte.getRequiredTestMethod().getName() + ".png"), image);
        }
    };

    @BeforeAll
    void demarrerNavigateur() throws IOException {
        Files.createDirectories(Path.of("target"));
        telechargements = Files.createTempDirectory(Path.of("target"), "telechargements-");
        driver = WebDriverFactory.creer(telechargements);
    }

    @BeforeEach
    void nettoyerSession() {
        driver.get(TestConfig.BASE_URL + "/");
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("localStorage.clear(); sessionStorage.clear();");
    }

    @AfterAll
    void fermerNavigateur() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void seConnecter(Compte compte) {
        new LoginPage(driver).connecter(compte);
    }

    protected Object utilisateurEnSession() {
        return ((JavascriptExecutor) driver).executeScript("return localStorage.getItem('user')");
    }

    /** Valeur unique, pour que les tests restent indépendants et rejouables sur la même base. */
    protected static String unique(String prefixe) {
        return prefixe + UUID.randomUUID().toString().substring(0, 8);
    }
}
