package tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.FacturesPage;
import utils.ApiClient;
import utils.TestConfig;
import utils.TestConfig.Compte;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class FacturesTest extends BaseTest {

    private FacturesPage page;
    private String reference;

    @BeforeEach
    void connexion() {
        seConnecter(Compte.GESTIONNAIRE);
        page = new FacturesPage(driver);
        reference = unique("SEL-");
    }

    @Test
    void menu_afficheLaListeDesFactures() {
        ApiClient.creerFacture(reference);

        page.allerPar("Factures");

        page.attendreUrl("/factures");
        page.attendreChargement();
        assertTrue(page.texteLigne(reference).contains("BROUILLON"));
    }

    @Test
    void creer_ajouteUneFactureBrouillonAvecTtcCalcule() {
        JsonNode client = ApiClient.premierClient();

        page.ouvrir().creer(reference, client.get("id").asText(), "1000", "10");

        page.attendreToast("Facture créée avec succès");
        page.attendreBadge(reference, "BROUILLON");
        String ligne = page.texteLigne(reference);
        assertTrue(ligne.contains(client.get("nom").asText()), ligne);
        assertTrue(ligne.contains("1100 DH"), ligne);
    }

    @Test
    void creer_referenceExistante_afficheUneErreur() {
        ApiClient.creerFacture(reference);

        page.ouvrir().creer(reference, ApiClient.premierClient().get("id").asText(), "1000", "20");

        page.attendreToast("Erreur lors de la création de la facture");
    }

    @Test
    void emettre_passeDeBrouillonAEmise() {
        ApiClient.creerFacture(reference);

        page.ouvrir().emettre(reference);

        page.attendreToast("Facture émise avec succès");
        page.attendreBadge(reference, "EMISE");
        assertFalse(page.aBouton(reference, "Émettre"));
        assertTrue(page.aBouton(reference, "Payer"));
    }

    @Test
    void payer_passeDEmiseAPayee() {
        ApiClient.creerFactureEmise(reference);

        page.ouvrir().payer(reference);

        page.attendreToast("Facture payée avec succès");
        page.attendreBadge(reference, "PAYEE");
        assertFalse(page.aBouton(reference, "Annuler"));
    }

    @Test
    void annuler_demandeConfirmationPuisPasseAAnnulee() {
        ApiClient.creerFacture(reference);
        page.ouvrir();

        page.annuler(reference);
        assertTrue(page.messageModale().contains(reference));
        page.refuserModale();
        page.attendreBadge(reference, "BROUILLON");

        page.annuler(reference);
        page.confirmerModale();
        page.attendreToast("Facture annulée avec succès");
        page.attendreBadge(reference, "ANNULEE");
    }

    @Test
    void exporterExcel_telechargeLeFichier() {
        ApiClient.creerFacture(reference);

        page.ouvrir().exporterExcel();

        page.attendreToast("Export Excel généré");
        new WebDriverWait(driver, TestConfig.TIMEOUT).until(d -> {
            File[] fichiers = telechargements.toFile().listFiles((dossier, nom) -> nom.matches("factures-.*\\.xlsx"));
            return fichiers != null && fichiers.length == 1 && fichiers[0].length() > 0;
        });
    }
}
