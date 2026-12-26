package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/** Prépare les données dont un test a besoin quand leur création n'est pas ce qu'il vérifie. */
public final class ApiClient {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private ApiClient() {
    }

    private static String envoyer(String methode, String chemin, Object corps) {
        try {
            HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create(TestConfig.API_URL + chemin))
                    .timeout(TestConfig.DEMANDE_TIMEOUT)
                    .header("Content-Type", "application/json")
                    .method(methode, corps == null
                            ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(corps)));
            HttpResponse<String> reponse = HTTP.send(requete.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (reponse.statusCode() >= 400) {
                throw new IllegalStateException(methode + " " + chemin + " -> " + reponse.statusCode() + " " + reponse.body());
            }
            return reponse.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Backend injoignable : " + TestConfig.API_URL + chemin, e);
        }
    }

    private static JsonNode lire(String chemin) {
        try {
            return JSON.readTree(envoyer("GET", chemin, null));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException("Réponse illisible : " + chemin, e);
        }
    }

    public static JsonNode premierClient() {
        JsonNode clients = lire("/clients");
        if (clients.isEmpty()) {
            throw new IllegalStateException("Aucun client en base : le DataInitializer du backend a-t-il tourné ?");
        }
        return clients.get(0);
    }

    public static void creerFacture(String reference) {
        envoyer("POST", "/factures", Map.of(
                "reference", reference, "montantHt", 1000, "tauxTva", 20, "clientId", premierClient().get("id").asLong()));
    }

    public static void creerFactureEmise(String reference) {
        creerFacture(reference);
        for (JsonNode facture : lire("/factures")) {
            if (reference.equals(facture.get("reference").asText())) {
                envoyer("PATCH", "/factures/" + facture.get("id").asLong() + "/emettre", null);
                return;
            }
        }
        throw new IllegalStateException("Facture introuvable après création : " + reference);
    }

    public static void inscrireClient(String username, String password) {
        envoyer("POST", "/auth/register", Map.of(
                "username", username, "password", password, "nom", "Client " + username, "email", username + "@test.ma"));
    }

    /** Crée une demande EN_ATTENTE pour le compte client de démonstration et retourne son id. */
    public static long creerDemande(String description) {
        envoyer("POST", "/demandes?username=" + TestConfig.Compte.CLIENT.username, Map.of(
                "montant", 250, "type", "SANTE", "dateDemande", LocalDate.now().toString(),
                "dateSoin", LocalDate.now().toString(), "description", description));
        return idDemande(description);
    }

    /** L'API ne renvoie pas l'id créé : on retrouve la demande par sa description, unique par test. */
    public static long idDemande(String description) {
        for (JsonNode demande : lire("/demandes")) {
            if (description.equals(demande.path("description").asText())) {
                return demande.get("id").asLong();
            }
        }
        throw new IllegalStateException("Demande introuvable : " + description);
    }

    /** Une demande du client de démonstration, pour les tests en lecture seule ; créée seulement s'il n'y en a pas. */
    public static JsonNode demandeDuClient() {
        String chemin = "/demandes/mes-demandes?username=" + TestConfig.Compte.CLIENT.username;
        return Optional.ofNullable(lire(chemin).get(0)).orElseGet(() -> {
            creerDemande("Demande de lecture Selenium");
            return lire(chemin).get(0);
        });
    }
}
