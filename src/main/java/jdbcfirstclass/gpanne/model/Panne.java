package jdbcfirstclass.gpanne.model;

import java.time.LocalDate;

public class Panne {
    private int id;
    private String description;
    private LocalDate dateDeclaration = LocalDate.now();
    private LocalDate dateResolution;
    private Priorite priorite = Priorite.MOYENNE;
    private StatutPanne statut = StatutPanne.DECLAREE;
    private Equipement equipement;   // obligatoire
    private Utilisateur employe;     // l'employe qui a declare la panne
    private Utilisateur technicien;  // null tant qu'aucun technicien n'a pris la panne

    public Panne() {}

    public Panne(String description, Priorite priorite, Equipement equipement, Utilisateur employe) {
        this.description = description;
        this.priorite = priorite;
        this.equipement = equipement;
        this.employe = employe;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDateDeclaration() { return dateDeclaration; }
    public void setDateDeclaration(LocalDate dateDeclaration) { this.dateDeclaration = dateDeclaration; }
    public LocalDate getDateResolution() { return dateResolution; }
    public void setDateResolution(LocalDate dateResolution) { this.dateResolution = dateResolution; }
    public Priorite getPriorite() { return priorite; }
    public void setPriorite(Priorite priorite) { this.priorite = priorite; }
    public StatutPanne getStatut() { return statut; }
    public void setStatut(StatutPanne statut) { this.statut = statut; }
    public Equipement getEquipement() { return equipement; }
    public void setEquipement(Equipement equipement) { this.equipement = equipement; }
    public Utilisateur getEmploye() { return employe; }
    public void setEmploye(Utilisateur employe) { this.employe = employe; }
    public Utilisateur getTechnicien() { return technicien; }
    public void setTechnicien(Utilisateur technicien) { this.technicien = technicien; }

    /** Un technicien prend la panne. */
    public void prendre(Utilisateur technicien) {
        this.technicien = technicien;
        this.statut = StatutPanne.EN_COURS;
    }

    public void resoudre() {
        this.statut = StatutPanne.RESOLUE;
        this.dateResolution = LocalDate.now();
    }

    public void annuler() {
        this.statut = StatutPanne.ANNULEE;
    }

    /** Une panne resolue ou annulee ne peut plus etre modifiee. */
    public boolean estTerminee() {
        return statut == StatutPanne.RESOLUE || statut == StatutPanne.ANNULEE;
    }

    @Override
    public String toString() {
        return "#" + id + " " + description + " [" + statut + ", " + priorite + "]"
                + (equipement != null ? " sur " + equipement.getReference() : "");
    }
}
