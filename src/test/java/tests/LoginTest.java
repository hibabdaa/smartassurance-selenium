package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import pages.AccueilPage;
import pages.InscriptionPage;
import pages.LoginPage;
import utils.TestConfig;
import utils.TestConfig.Compte;

import static org.junit.jupiter.api.Assertions.*;

/** Connexion, déconnexion, inscription, page d'accueil et protection des routes. */
class LoginTest extends BaseTest {

    @ParameterizedTest
    @EnumSource(Compte.class)
    void connexion_redirigeVersLEspaceDuRole(Compte compte) {
        LoginPage page = new LoginPage(driver);
        page.connecter(compte);

        assertTrue(page.estConnecte());
        assertTrue(utilisateurEnSession().toString().contains(compte.name()));
    }

    @Test
    void mauvaisMotDePasse_afficheUneErreur() {
        LoginPage page = new LoginPage(driver).ouvrir();
        page.soumettre(Compte.ADMIN.username, "mauvais");

        assertEquals("Identifiants invalides", page.erreur());
        page.attendreUrl("/login");
        assertNull(utilisateurEnSession());
    }

    @ParameterizedTest
    @EnumSource(Compte.class)
    void deconnexion_revientALAccueilEtVideLaSession(Compte compte) {
        seConnecter(compte);
        AccueilPage accueil = new AccueilPage(driver);

        accueil.seDeconnecter();

        accueil.attendreUrl("/");
        accueil.attendreMenuVisiteur();
        assertNull(utilisateurEnSession());
    }

    @Test
    void accueil_boutonPrincipalSelonLaSession() {
        AccueilPage accueil = new AccueilPage(driver).ouvrir();
        accueil.cliquerBoutonPrincipal("Se connecter");
        accueil.attendreUrl("/login");

        seConnecter(Compte.GESTIONNAIRE);
        accueil.ouvrir().cliquerBoutonPrincipal("Accéder à mon espace Gestion");
        accueil.attendreUrl(Compte.GESTIONNAIRE.accueil);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin/utilisateurs", "/demandes", "/factures", "/client/dashboard"})
    void routeProtegee_visiteurRenvoyeAuLogin(String route) {
        driver.get(TestConfig.BASE_URL + route);

        new LoginPage(driver).attendreUrl("/login");
    }

    @ParameterizedTest
    @CsvSource({"CLIENT,/admin/utilisateurs", "CLIENT,/factures", "GESTIONNAIRE,/admin/dashboard", "ADMIN,/client/dashboard"})
    void routeProtegee_mauvaisRoleRenvoyeASonEspace(Compte compte, String route) {
        seConnecter(compte);

        driver.get(TestConfig.BASE_URL + route);

        new LoginPage(driver).attendreUrl(compte.accueil);
    }

    @Test
    void inscription_creeUnCompteUtilisable() {
        String username = unique("sel_");
        InscriptionPage inscription = new InscriptionPage(driver).ouvrir();

        inscription.inscrire(username, "motdepasse", "SOCIETE", "Société " + username);

        assertTrue(inscription.accepterAlerte().contains("Compte créé avec succès"));
        inscription.attendreUrl("/login");
        LoginPage login = new LoginPage(driver);
        login.soumettre(username, "motdepasse");
        login.attendreUrl("/client/dashboard");
    }

    @Test
    void inscription_nomDejaPris_afficheUneErreur() {
        InscriptionPage inscription = new InscriptionPage(driver).ouvrir();

        inscription.inscrire(Compte.CLIENT.username, "x", "PHYSIQUE", "Doublon");

        assertTrue(inscription.erreur().contains("existe déjà"));
    }
}
