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

    @Test
    void R3_quota_epuise_la_vente_bascule_sur_la_vague_suivante() {
    GrilleTarifaire grille = Fixtures.grilleStandard();
    grille.reserver(TypePass.PASS_3_JOURS, Quantite.de(8), MAINTENANT);

    List<Tranche> tranches = grille.reserver(TypePass.PASS_3_JOURS, Quantite.de(4), MAINTENANT);

    assertThat(tranches).containsExactly(
            new Tranche(CodeVague.EARLY, Quantite.de(2), Montant.euros(149)),
            new Tranche(CodeVague.REGULAR, Quantite.de(2), Montant.euros(169)));
    assertThat(grille.vague(CodeVague.EARLY).placesRestantes()).isZero();
    assertThat(grille.vague(CodeVague.REGULAR).placesRestantes()).isEqualTo(18);    }

    @Test
    void R3_sans_assez_de_places_rien_n_est_reserve() {
    GrilleTarifaire grille = Fixtures.grilleStandard();

    assertThatThrownBy(() -> grille.reserver(TypePass.PASS_3_JOURS, Quantite.de(1031), MAINTENANT))
            .isInstanceOf(PlusDePlacesException.class);

    assertThat(grille.vague(CodeVague.EARLY).placesRestantes()).isEqualTo(10);
    assertThat(grille.vague(CodeVague.REGULAR).placesRestantes()).isEqualTo(20);
    assertThat(grille.vague(CodeVague.LAST_MINUTE).placesRestantes()).isEqualTo(1000);    }
}
