package fr.wavefest.billetterie.application;

import fr.wavefest.billetterie.application.ports.Commandes;
import fr.wavefest.billetterie.application.ports.GrillesTarifaires;
import fr.wavefest.billetterie.application.ports.Horloge;
import fr.wavefest.billetterie.application.ports.PublicateurEvenements;
import fr.wavefest.billetterie.domaine.commande.Commande;
import fr.wavefest.billetterie.domaine.commande.LigneCommande;
import fr.wavefest.billetterie.domaine.commun.Quantite;
import fr.wavefest.billetterie.domaine.offre.CodeVague;
import fr.wavefest.billetterie.domaine.offre.GrilleTarifaire;

import java.time.Instant;
import java.util.List;

/**
 * R4 : exécuté périodiquement (toutes les minutes en production).
 * Fait expirer les commandes non payées sous 15 minutes et rend leurs places aux quotas.
 */
public class ExpirerCommandesUseCase {

    private final Commandes commandes;
    private final GrillesTarifaires grilles;
    private final PublicateurEvenements publicateur;
    private final Horloge horloge;

    public ExpirerCommandesUseCase(Commandes commandes, GrillesTarifaires grilles,
                                   PublicateurEvenements publicateur, Horloge horloge) {
        this.commandes = commandes;
        this.grilles = grilles;
        this.publicateur = publicateur;
        this.horloge = horloge;
    }

    /** @return le nombre de commandes expirées. */
    public int executer() {
        // TODO TP3 R4 : faire expirer les commandes concernées et libérer leurs places => Fini
        
        Instant maintenant = horloge.maintenant();
        //récupere le list de commande en cours
        List<Commande> listCommandes = commandes.enCoursOuvertesAvant(maintenant);
        // grill tarifaire courante
        GrilleTarifaire grille = grilles.courante();
        //compteur de nombre expirées
        int nombre = 0; 
        
        for(Commande c : listCommandes){
            if(c.estExpireeA(maintenant)) {
                // changer létat en EXPIREE
                c.expirer(maintenant);


                //liberer les places de chaque ligne
                for( LigneCommande ligne : c.lignes()) {
                    CodeVague code = ligne.vague();
                    Quantite quantite = ligne.quantite();
                    // libérer les quotas
                    grille.liberer(code,quantite);
                }
    
                // enregistrer la commande
                commandes.enregistrer(c);
                // publier cet évenement
                publicateur.publier(c.extraireEvenements());
                nombre ++;
            }            
        } 
        // enregistrer la grille 
        grilles.enregistrer(grille);
        return nombre;
        // throw new UnsupportedOperationException("TODO TP3 R4");
    }
}
