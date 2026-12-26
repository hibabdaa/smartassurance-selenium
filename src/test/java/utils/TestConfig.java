package utils;

import java.time.Duration;

/** Configuration, surchargeable en ligne de commande : -DbaseUrl=... -DapiUrl=... -Dheadless=false -DdemandeTimeout=... */
public final class TestConfig {

    public static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:5173");
    public static final String API_URL = System.getProperty("apiUrl", "http://localhost:8080/api");
    public static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "true"));

    public static final Duration TIMEOUT = Duration.ofSeconds(15);
    /** Créer une demande attend la réponse d'Ollama, qui peut dépasser une minute sur CPU. */
    public static final Duration DEMANDE_TIMEOUT = Duration.ofSeconds(Long.getLong("demandeTimeout", 300));

    private TestConfig() {
    }

    /** Comptes de démonstration créés par le DataInitializer du backend. */
    public enum Compte {
        ADMIN("admin", "admin123", "/admin/dashboard"),
        GESTIONNAIRE("gestionnaire", "gestion123", "/gestionnaire/dashboard"),
        CLIENT("client", "client123", "/client/dashboard");

        public final String username;
        public final String password;
        public final String accueil;

        Compte(String username, String password, String accueil) {
            this.username = username;
            this.password = password;
            this.accueil = accueil;
        }
    }
}
