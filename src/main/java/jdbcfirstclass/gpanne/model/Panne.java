package jdbcfirstclass.gpanne.model;

import java.time.LocalDate;

public class Panne {
    private int id;
    private String description;
    private LocalDate dateDeclaration = LocalDate.now();
    private LocalDate dateResolution;
    private Priorite priorite = Priorite.MOYENNE;
    private StatutPanne statut = StatutPanne.DECLAREE;
    private Equipement equipement;     // obligatoire
    private Technicien technicien;     // peut etre null (pas encore affectee)
    private Utilisateur utilisateur;   // celui qui a declare la panne

    public Panne() {}

    public Panne(String description, Priorite priorite, Equipement equipement, Utilisateur utilisateur) {
        this.description = description;
        this.priorite = priorite;
        this.equipement = equipement;
        this.utilisateur = utilisateur;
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
    public Technicien getTechnicien() { return technicien; }
    public void setTechnicien(Technicien technicien) { this.technicien = technicien; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    @Override
    public String toString() {
        return "#" + id + " " + description + " [" + statut + ", " + priorite + "]"
                + (equipement != null ? " sur " + equipement.getReference() : "");
    }
}
