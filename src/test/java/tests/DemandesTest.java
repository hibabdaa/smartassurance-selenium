package tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pages.DemandeDetailsPage;
import pages.DemandesPage;
import pages.GestionnaireDashboardPage;
import pages.NouvelleDemandePage;
import utils.ApiClient;
import utils.TestConfig.Compte;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Parcours du gestionnaire sur les demandes de remboursement. */
class DemandesTest extends BaseTest {

    private DemandesPage page;

    @BeforeEach
    void connexion() {
        seConnecter(Compte.GESTIONNAIRE);
        page = new DemandesPage(driver);
    }

    @Test
    void creer_ajouteUneDemandeEnAttente() {
        JsonNode client = ApiClient.premierClient();
        String description = unique("Consultation Selenium ");
        page.ouvrir().nouvelleDemande();
        NouvelleDemandePage formulaire = new NouvelleDemandePage(driver);
        formulaire.attendreFormulaire("Créer une Demande");

        formulaire.choisirClient(client.get("id").asText());
        formulaire.remplir("AUTO", "321", LocalDate.now().toString(), description);
        formulaire.soumettre();

        formulaire.attendreSucces("Demande créée avec succès");
        formulaire.attendreUrl("/demandes");
        String cle = "#" + ApiClient.idDemande(description);
        page.attendreBadge(cle, "EN_ATTENTE");
        String ligne = page.texteLigne(cle);
        assertTrue(ligne.contains(client.get("nom").asText()), ligne);
        assertTrue(ligne.contains("321 DH"), ligne);
        assertTrue(ligne.contains("AUTO"), ligne);
    }

    @Test
    void creer_sansMontant_bloqueLEnvoi() {
        page.ouvrir().nouvelleDemande();
        NouvelleDemandePage formulaire = new NouvelleDemandePage(driver);
        formulaire.attendreFormulaire("Créer une Demande");
        formulaire.choisirClient(ApiClient.premierClient().get("id").asText());

        formulaire.soumettre();

        assertTrue(formulaire.montantEstInvalide());
        formulaire.attendreUrl("/demandes/new");
        formulaire.annuler();
        formulaire.attendreUrl("/demandes");
    }

    @Test
    void valider_passeLaDemandeAValidee() {
        long id = ApiClient.creerDemande(unique("À valider "));
        page.ouvrir().valider(id);
        assertTrue(page.messageModale().contains("valider cette demande"));

        page.confirmerModale();

        page.attendreToast("Demande validée avec succès");
        page.attendreBadge("#" + id, "VALIDEE");
        assertFalse(page.aBouton("#" + id, "Valider"));
    }

    @Test
    void rejeter_demandeConfirmationPuisPasseARejetee() {
        long id = ApiClient.creerDemande(unique("À rejeter "));
        page.ouvrir();

        page.rejeter(id);
        page.refuserModale();
        page.attendreBadge("#" + id, "EN_ATTENTE");

        page.rejeter(id);
        page.confirmerModale();
        page.attendreToast("Demande rejetée avec succès");
        page.attendreBadge("#" + id, "REJETEE");
    }

    @Test
    void detail_depuisLaListe_afficheLaDemandeEtLAvisIA() {
        JsonNode demande = ApiClient.demandeDuClient();
        long id = demande.get("id").asLong();
        page.ouvrir().voirDetails(id);

        DemandeDetailsPage detail = new DemandeDetailsPage(driver);
        detail.attendreUrl("/demandes/" + id);
        detail.attendreDemande(id);
        String contenu = detail.contenu();
        assertTrue(contenu.contains(demande.get("client").get("nom").asText()), contenu);
        assertTrue(contenu.contains("Compte-rendu de l'Agent IA"), contenu);

        detail.retour();
        detail.attendreUrl("/demandes");
    }

    @Test
    void detail_demandeInexistante_revientALaListe() {
        DemandeDetailsPage detail = new DemandeDetailsPage(driver).ouvrirGestionnaire(999999999L);

        detail.attendreUrl("/demandes");
    }

    @Test
    void dashboard_afficheLesCompteursEtMeneAuxDemandes() {
        ApiClient.demandeDuClient();
        // Rechargement nécessaire : le dashboard ouvert à la connexion a pu l'être avant la création de la demande
        GestionnaireDashboardPage dashboard = new GestionnaireDashboardPage(driver).ouvrir();
        dashboard.attendreDemandesComptees();

        dashboard.voirToutesLesDemandes();
        dashboard.attendreUrl("/demandes");

        dashboard.allerPar("Espace Gestion");
        dashboard.ajouterUneDemande();
        dashboard.attendreUrl("/demandes/new");
    }
}
