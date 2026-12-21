package jdbcfirstclass.gpanne.model;

import java.time.LocalDate;

public class Equipement {
    private int id;
    private String reference;
    private String nom;
    private String type;
    private String localisation;
    private LocalDate dateAcquisition;
    private EtatEquipement etat = EtatEquipement.EN_SERVICE;

    public Equipement() {}

    public Equipement(String reference, String nom, String type, String localisation, LocalDate dateAcquisition) {
        this.reference = reference;
        this.nom = nom;
        this.type = type;
        this.localisation = localisation;
        this.dateAcquisition = dateAcquisition;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }
    public LocalDate getDateAcquisition() { return dateAcquisition; }
    public void setDateAcquisition(LocalDate dateAcquisition) { this.dateAcquisition = dateAcquisition; }
    public EtatEquipement getEtat() { return etat; }
    public void setEtat(EtatEquipement etat) { this.etat = etat; }

    @Override
    public String toString() { return reference + " - " + nom; }
}
