package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pages.AdminDashboardPage;
import pages.AdminUtilisateursPage;
import pages.FacturesPage;
import pages.LoginPage;
import utils.ApiClient;
import utils.TestConfig.Compte;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest extends BaseTest {

    @BeforeEach
    void connexion() {
        seConnecter(Compte.ADMIN);
    }

    @Test
    void dashboard_meneALaListeDesUtilisateurs() {
        AdminDashboardPage dashboard = new AdminDashboardPage(driver);
        dashboard.attendreChargement();
        dashboard.ouvrirGestionUtilisateurs();

        AdminUtilisateursPage page = new AdminUtilisateursPage(driver);
        page.attendreUrl("/admin/utilisateurs");
        page.attendreChargement();
        assertEquals(List.of("ID", "USERNAME", "EMAIL", "RÔLE", "STATUT", "ACTIONS"),
                page.entetes().stream().map(String::toUpperCase).toList());
        for (Compte compte : Compte.values()) {
            assertTrue(page.texteLigne(compte.username).contains(compte.name()));
        }
    }

    @Test
    void creerUnClient_lAjouteAuTableau() {
        String username = unique("sel_");
        AdminUtilisateursPage page = new AdminUtilisateursPage(driver).ouvrir();

        page.creerClient(username, "motdepasse", "Client " + username);

        page.attendreToast("Utilisateur créé avec succès");
        page.attendreBadge(username, "CLIENT");
        page.attendreBadge(username, "Actif");
    }

    @ParameterizedTest
    @EnumSource(value = Compte.class, names = {"GESTIONNAIRE", "ADMIN"})
    void creerUnCompteInterne_permetLaConnexionAvecSonRole(Compte modele) {
        String username = unique("sel_");
        AdminUtilisateursPage page = new AdminUtilisateursPage(driver).ouvrir();

        page.creerCompteInterne(username, "motdepasse", modele.name());

        page.attendreToast("Utilisateur créé avec succès");
        page.attendreBadge(username, modele.name());
        page.seDeconnecter();
        page.attendreUrl("/");
        LoginPage login = new LoginPage(driver).ouvrir();
        login.soumettre(username, "motdepasse");
        login.attendreUrl(modele.accueil);
    }

    @Test
    void modifierUnUtilisateur_metAJourEmailEtRole() {
        String username = unique("sel_");
        ApiClient.inscrireClient(username, "motdepasse");
        AdminUtilisateursPage page = new AdminUtilisateursPage(driver).ouvrir();

        page.modifier(username, "modifie@test.ma", "GESTIONNAIRE");

        page.attendreToast("Utilisateur modifié avec succès");
        page.attendreBadge(username, "GESTIONNAIRE");
        assertTrue(page.texteLigne(username).contains("modifie@test.ma"));
    }

    @Test
    void desactiverUnUtilisateur_bloqueSaConnexion() {
        String username = unique("sel_");
        ApiClient.inscrireClient(username, "motdepasse");
        AdminUtilisateursPage page = new AdminUtilisateursPage(driver).ouvrir();

        page.desactiver(username);
        assertTrue(page.messageModale().contains("désactiver cet utilisateur"));
        page.confirmerModale();

        page.attendreToast("Utilisateur désactivé avec succès");
        page.attendreBadge(username, "Désactivé");
        assertFalse(page.aBouton(username, "Désactiver"));

        page.seDeconnecter();
        page.attendreUrl("/");
        LoginPage login = new LoginPage(driver).ouvrir();
        login.soumettre(username, "motdepasse");
        assertTrue(login.erreur().contains("désactivé"));
    }

    @Test
    void menu_donneAccesAuxFactures() {
        FacturesPage factures = new FacturesPage(driver);
        factures.allerPar("Factures");

        factures.attendreUrl("/factures");
        factures.attendreChargement();
    }
}
