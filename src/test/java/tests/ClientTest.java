package tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import pages.ClientDashboardPage;
import pages.DemandeDetailsPage;
import pages.LoginPage;
import pages.NouvelleDemandePage;
import utils.ApiClient;
import utils.TestConfig.Compte;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest extends BaseTest {

    @Test
    void dashboard_nouveauClient_naAucuneDemande() {
        String username = unique("sel_");
        ApiClient.inscrireClient(username, "motdepasse");
        new LoginPage(driver).ouvrir().soumettre(username, "motdepasse");

        ClientDashboardPage dashboard = new ClientDashboardPage(driver);
        dashboard.attendreUrl("/client/dashboard");
        dashboard.attendreChargement(username);
        dashboard.attendreAucuneDemande();
    }

    @Test
    void creer_ajouteLaDemandeAuDashboard() {
        seConnecter(Compte.CLIENT);
        String description = unique("Demande client Selenium ");
        ClientDashboardPage dashboard = new ClientDashboardPage(driver);
        dashboard.nouvelleDemande();
        NouvelleDemandePage formulaire = new NouvelleDemandePage(driver);
        formulaire.attendreFormulaire("Soumettre une Demande");

        formulaire.remplir("VOYAGE", "456", LocalDate.now().toString(), description);
        formulaire.soumettre();

        formulaire.attendreSucces("Demande soumise avec succès");
        dashboard.attendreUrl("/client/dashboard");
        String carte = dashboard.carte(ApiClient.idDemande(description));
        assertTrue(carte.contains("EN_ATTENTE"), carte);
        assertTrue(carte.contains("VOYAGE"), carte);
        assertTrue(carte.contains("456 DH"), carte);
    }

    @Test
    void detail_depuisLeDashboard_afficheLaDemande() {
        JsonNode demande = ApiClient.demandeDuClient();
        long id = demande.get("id").asLong();
        seConnecter(Compte.CLIENT);
        ClientDashboardPage dashboard = new ClientDashboardPage(driver);
        dashboard.attendreChargement(Compte.CLIENT.username);

        dashboard.voirDetails(id);

        DemandeDetailsPage detail = new DemandeDetailsPage(driver);
        detail.attendreUrl("/client/demandes/" + id);
        detail.attendreDemande(id);
        String contenu = detail.contenu();
        assertTrue(contenu.contains(demande.get("type").asText()), contenu);
        assertTrue(contenu.contains("Retour de l'assurance"), contenu);
        detail.retour();
        detail.attendreUrl("/client/dashboard");
    }

    @Test
    void detail_demandeInexistante_revientAuDashboard() {
        seConnecter(Compte.CLIENT);

        DemandeDetailsPage detail = new DemandeDetailsPage(driver).ouvrirClient(999999999L);

        detail.attendreUrl("/client/dashboard");
    }
}
