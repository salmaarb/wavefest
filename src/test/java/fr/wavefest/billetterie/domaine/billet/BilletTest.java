package fr.wavefest.billetterie.domaine.billet;

import fr.wavefest.billetterie.domaine.commun.BilletId;
import fr.wavefest.billetterie.domaine.commun.CommandeId;
import fr.wavefest.billetterie.domaine.commun.Montant;
import fr.wavefest.billetterie.domaine.offre.Formule;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static fr.wavefest.support.Fixtures.ALICE;
import static fr.wavefest.support.Fixtures.BOB;
import static fr.wavefest.support.Fixtures.DATES;
import static fr.wavefest.support.Fixtures.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BilletTest {

    private Billet unPass3JoursAchete149Euros() {
        return Billet.emettre(BilletId.nouveau(), CommandeId.nouveau(), Formule.troisJours(), ALICE, Montant.euros(149));
    }

    // ---------- R5 : changement de nom gratuit jusqu'à J-7 ----------

    @Disabled("TP3 R5")
    @Test
    void R5_changement_de_nom_accepte_avant_J_moins_7() {
        // TODO TP3 R5 : à J-8, le titulaire devient BOB
    }

    @Disabled("TP3 R5")
    @Test
    void R5_changement_de_nom_refuse_a_partir_de_J_moins_7() {
        // TODO TP3 R5 : à J-7 pile, ChangementDeNomHorsDelaiException et le titulaire reste ALICE
    }

    // ---------- R6 : revente plafonnée, commission 5 % ----------

    @Test
    void R6_revente_refusee_au_dessus_du_prix_d_achat() {
        // Given
        var billet = unPass3JoursAchete149Euros();
        // When / Then
        assertThatThrownBy(() ->billet.mettreEnRevente(Montant.euros(150)))
            .isInstanceOf(PrixDeReventeTropEleveException.class);
        // Then
        assertThat(billet.statut()).isEqualTo(StatutBillet.VALIDE);
    }

    @Test
    void R6_revente_au_prix_d_achat_commission_de_5_pourcents() {
        //Given
        var billet = unPass3JoursAchete149Euros();
        //When
        var offre = billet.mettreEnRevente(Montant.euros(149));

        // Then
        assertThat(offre.commission()).isEqualTo(Montant.euros("7.45"));
        assertThat(offre.netVendeur()).isEqualTo(Montant.euros("141.55"));
        assertThat(billet.statut()).isEqualTo(StatutBillet.EN_REVENTE);
    }

    @Test
    void R6_apres_revente_le_billet_change_de_titulaire() {
        //Given
        var billet = unPass3JoursAchete149Euros();
        billet.mettreEnRevente((Montant.euros(120)));
        //When
        billet.conclureRevente(BOB, MAINTENANT);
        //Then
        assertThat(billet.titulaire()).isEqualTo(BOB);
        assertThat(billet.prixPaye()).isEqualTo(Montant.euros(120));
        assertThat(billet.evenements()).hasAtLeastOneElementOfType(BilletRevendu.class);

    }
}
