package champollion;

import java.time.LocalDate;

/**
 * Une séance planifiée : date / heure, UE, salle, type, enseignant.
 */
public class Intervention {
    private final LocalDate debut;
    private final int duree;
    private final int heureDebut;
    private boolean annulee = false;

    private final Salle lieu;
    private final UE matiere;
    private final TypeIntervention type;
    private final Enseignant intervenant;

    /**
     * @param debut       la date de l'intervention
     * @param heureDebut  l'heure de début (0-23)
     * @param duree       la durée en heures (> 0)
     * @param lieu        la salle
     * @param matiere     l'UE concernée
     * @param type        CM, TD ou TP
     * @param intervenant l'enseignant qui effectue l'intervention
     */
    public Intervention(LocalDate debut, int heureDebut, int duree, Salle lieu, UE matiere,
                        TypeIntervention type, Enseignant intervenant) {
        if (duree <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive");
        }
        this.debut = debut;
        this.heureDebut = heureDebut;
        this.duree = duree;
        this.lieu = lieu;
        this.matiere = matiere;
        this.type = type;
        this.intervenant = intervenant;
    }

    public LocalDate getDebut() {
        return debut;
    }

    public int getHeureDebut() {
        return heureDebut;
    }

    public int getDuree() {
        return duree;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }

    public Salle getLieu() {
        return lieu;
    }

    public UE getMatiere() {
        return matiere;
    }

    public TypeIntervention getType() {
        return type;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }
}
