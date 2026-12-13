package fr.wavefest.billetterie.domaine.offre;

import fr.wavefest.billetterie.domaine.commun.ExceptionMetier;
import fr.wavefest.billetterie.domaine.commun.Quantite;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Agrégat : les vagues de vente du festival et leurs quotas.
 * R2 : le prix dépend de la vague active.
 * R3 : quand le quota d'une vague est épuisé, la vente bascule sur la vague suivante.
 */
public class GrilleTarifaire {

    private final List<Vague> vagues;

    public GrilleTarifaire(List<Vague> vagues) {
        if (vagues.isEmpty()) {
            throw new ExceptionMetier("Une grille tarifaire contient au moins une vague");
        }
        this.vagues = new ArrayList<>(vagues);
        this.vagues.sort(Comparator.comparing(Vague::code));
    }

    /** La première vague ouverte à cet instant, s'il y en a une. */
    public Optional<Vague> vagueActive(Instant maintenant) {
        return vagues.stream()
            .filter(vague -> vague.estOuverteA(maintenant))
            .findFirst();
    }

    /**
     * Réserve des places et renvoie les tranches tarifaires correspondantes.
     * Si la vague active n'a plus assez de places, le reste bascule sur la vague suivante (R3).
     * Tout ou rien : si le festival n'a pas assez de places, rien n'est réservé.
     */
    public List<Tranche> reserver(TypePass type, Quantite quantite, Instant maintenant) {
    //découper la demande vague par vague sans rien consommer
    List<Tranche> tranches = new ArrayList<>();
    int restant = quantite.valeur();
    for (Vague vague : vagues) {
        if (restant == 0) {
            break;
        }
        if (!vague.estOuverteA(maintenant)) {
            continue;
        }
        int prises = Math.min(restant, vague.placesRestantes());
        tranches.add(new Tranche(vague.code(), Quantite.de(prises), vague.prix(type)));
        restant -= prises;
    }

    // s'il manque des places, on refuse avant d'avoir touché aux quotas
    if (restant > 0) {
        throw new PlusDePlacesException(quantite.valeur(), quantite.valeur() - restant);
    }

    //  maintenant qu'on est sur, on vend vraiment
    tranches.forEach(t -> vague(t.vague()).vendre(t.quantite().valeur()));
    return tranches;
    }

    //on remet des places dans le quota de leur vague  
    public void liberer(List<Tranche> tranches) {
        tranches.forEach(t -> vague(t.vague()).liberer(t.quantite().valeur()));
    }

    public void liberer(CodeVague code, Quantite quantite) {
        vague(code).liberer(quantite.valeur());
    }

    public Vague vague(CodeVague code) {
        return vagues.stream()
                .filter(v -> v.code() == code)
                .findFirst()
                .orElseThrow(() -> new ExceptionMetier("Vague inconnue : " + code));
    }

    public List<Vague> vagues() {
        return List.copyOf(vagues);
    }
}
