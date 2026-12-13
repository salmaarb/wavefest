package fr.wavefest.billetterie.domaine.offre;

import fr.wavefest.billetterie.domaine.commun.Montant;
import fr.wavefest.billetterie.domaine.commun.Quantite;
import fr.wavefest.support.Fixtures;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static fr.wavefest.support.Fixtures.FIN_EARLY;
import static fr.wavefest.support.Fixtures.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GrilleTarifaireTest {

    @Test
    void R2_le_prix_est_celui_de_la_vague_active() {
    GrilleTarifaire grille = Fixtures.grilleStandard();

    Vague active = grille.vagueActive(MAINTENANT).orElseThrow();

    assertThat(active.code()).isEqualTo(CodeVague.EARLY);
    assertThat(active.prix(TypePass.PASS_3_JOURS)).isEqualTo(Montant.euros(149));
    }

    @Test
    void R2_apres_sa_date_de_fin_la_vague_suivante_s_applique() {
    GrilleTarifaire grille = Fixtures.grilleStandard();
    var lendemainDeFinEarly = FIN_EARLY.plus(Duration.ofDays(1));

    Vague active = grille.vagueActive(lendemainDeFinEarly).orElseThrow();

    assertThat(active.code()).isEqualTo(CodeVague.REGULAR);
    }

    @Disabled("TP3 R3")
    @Test
    void R3_quota_epuise_la_vente_bascule_sur_la_vague_suivante() {
        // TODO TP3 R3 : EARLY a 10 places ; on en vend 8 puis on en demande 4 : 2 en EARLY + 2 en REGULAR
    }

    @Disabled("TP3 R3")
    @Test
    void R3_sans_assez_de_places_rien_n_est_reserve() {
        // TODO TP3 R3 : demander plus que le total disponible lève PlusDePlacesException et ne consomme rien
    }
}
