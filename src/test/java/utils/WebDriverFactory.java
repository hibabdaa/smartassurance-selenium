package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Path;
import java.util.Map;

public final class WebDriverFactory {

    private WebDriverFactory() {
    }

    public static WebDriver creer(Path dossierTelechargement) {
        ChromeOptions options = new ChromeOptions();
        if (TestConfig.HEADLESS) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1400,1000", "--lang=fr");
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", dossierTelechargement.toAbsolutePath().toString(),
                "download.prompt_for_download", false,
                // Sans cela, Chrome peut afficher une alerte de mot de passe compromis (admin123...)
                "profile.password_manager_leak_detection", false,
                "credentials_enable_service", false));
        return new ChromeDriver(options);
    }
}
