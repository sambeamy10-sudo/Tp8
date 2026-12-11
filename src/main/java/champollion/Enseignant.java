package champollion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    /** Seuil en dessous duquel un enseignant est en sous-service (heures équivalent TD) */
    public static final int SERVICE_STATUTAIRE = 192;

    // Service prévu : un ServicePrevu par UE
    private final Map<UE, ServicePrevu> enseignements = new LinkedHashMap<>();
    // Interventions planifiées
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : enseignements.values()) {
            total += s.equivalentTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu s = enseignements.get(ue);
        return s == null ? 0 : (int) Math.round(s.equivalentTD());
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     * @throws IllegalArgumentException si un volume est négatif
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires doivent être positifs ou nuls");
        }
        enseignements
            .computeIfAbsent(ue, u -> new ServicePrevu(this, u))
            .ajouteVolumes(volumeCM, volumeTD, volumeTP);
    }

    /**
     * Un enseignant est en sous-service si son nombre d'heures prévues est inférieur à 192.
     *
     * @return true si l'enseignant est en sous-service
     */
    public boolean enSousService() {
        return heuresPrevues() < SERVICE_STATUTAIRE;
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant. On vérifie qu'on n'excède pas le service prévu pour
     * cet enseignant, cette UE et ce type d'intervention.
     *
     * @param inter l'intervention à planifier
     * @throws IllegalArgumentException si l'intervention concerne un autre enseignant ou une UE où cet enseignant
     *                                  n'a pas de service prévu
     * @throws IllegalStateException    si l'intervention fait dépasser le service prévu
     */
    public void ajouteIntervention(Intervention inter) {
        if (inter.getIntervenant() != this) {
            throw new IllegalArgumentException("Cette intervention concerne un autre enseignant");
        }
        if (!enseignements.containsKey(inter.getMatiere())) {
            throw new IllegalArgumentException("L'enseignant n'a pas de service prévu dans l'UE "
                + inter.getMatiere().getIntitule());
        }
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalStateException("Dépassement du service prévu en " + inter.getType()
                + " pour l'UE " + inter.getMatiere().getIntitule());
        }
        interventionsPlanifiees.add(inter);
    }

    /**
     * Cumule la durée des interventions planifiées (non annulées) pour une UE et un type donnés.
     */
    private int heuresPlanifiees(UE ue, TypeIntervention type) {
        int total = 0;
        for (Intervention i : interventionsPlanifiees) {
            if (!i.isAnnulee() && i.getMatiere() == ue && i.getType() == type) {
                total += i.getDuree();
            }
        }
        return total;
    }

    /**
     * Calcule le nombre total d'heures restant à planifier pour cet enseignant dans l'UE spécifiée, pour le type
     * d'intervention spécifié (heures réelles, pas "équivalent TD"). Les interventions annulées ne sont pas comptées.
     *
     * @param ue   l'UE concernée
     * @param type le type d'intervention concerné
     * @return le nombre d'heures prévues moins le nombre d'heures planifiées
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu s = enseignements.get(ue);
        int prevu = (s == null) ? 0 : s.getVolume(type);
        return prevu - heuresPlanifiees(ue, type);
    }

    /**
     * @return la liste (non modifiable) des interventions planifiées
     */
    public List<Intervention> getInterventionsPlanifiees() {
        return Collections.unmodifiableList(interventionsPlanifiees);
    }
}
