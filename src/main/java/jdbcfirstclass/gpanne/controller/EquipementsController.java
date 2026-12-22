package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.impl.EquipementDao;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.model.Equipement;
import jdbcfirstclass.gpanne.model.EtatEquipement;
import jdbcfirstclass.gpanne.model.Panne;
import jdbcfirstclass.gpanne.util.Couleurs;

public class EquipementsController {

    @FXML
    private TableView<Equipement> table;
    @FXML
    private TextField champReference;
    @FXML
    private TextField champNom;
    @FXML
    private ComboBox<String> comboType;
    @FXML
    private TextField champSalle;
    @FXML
    private CheckBox caseHorsService;
    @FXML
    private Button boutonAjouter;
    @FXML
    private Button boutonModifier;
    @FXML
    private Button boutonSupprimer;
    @FXML
    private TableView<Panne> tableHistorique;
    @FXML
    private TableColumn<Panne, Object> colonnePriorite;
    @FXML
    private TableColumn<Panne, Object> colonneStatut;

    private EquipementDao equipementDao = new EquipementDao();
    private PanneDao panneDao = new PanneDao();

    @FXML
    public void initialize() {
        Couleurs.colorer(colonnePriorite);
        Couleurs.colorer(colonneStatut);
        comboType.getItems().addAll("PC", "Imprimante", "Climatiseur", "Machine");

        boutonAjouter.setOnAction(event -> ajouter());
        boutonModifier.setOnAction(event -> modifier());
        boutonSupprimer.setOnAction(event -> supprimer());

        // Quand on choisit un equipement, on remplit le formulaire et son historique
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, e) -> {
            if (e == null) {
                vider();
            } else {
                champReference.setText(e.getReference());
                champNom.setText(e.getNom());
                comboType.setValue(e.getType());
                champSalle.setText(e.getLocalisation());
                caseHorsService.setSelected(e.getEtat() == EtatEquipement.HORS_SERVICE);
                tableHistorique.getItems().setAll(panneDao.listerParEquipement(e.getId()));
            }
        });
        charger();
    }

    private void charger() {
        table.getSelectionModel().clearSelection();
        table.getItems().setAll(equipementDao.listerTous());
        vider();
    }

    private void vider() {
        champReference.clear();
        champNom.clear();
        comboType.setValue(null);
        champSalle.clear();
        caseHorsService.setSelected(false);
        tableHistorique.getItems().clear();
    }

    /** Cree un equipement avec les champs du formulaire, ou retourne null si un champ manque. */
    private Equipement lireFormulaire() {
        String reference = champReference.getText().trim();
        String nom = champNom.getText().trim();
        String type = comboType.getValue();
        String salle = champSalle.getText() == null ? "" : champSalle.getText().trim();

        if (reference.isEmpty() || nom.isEmpty() || type == null || salle.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Référence, nom, type et salle sont obligatoires").showAndWait();
            return null;
        }
        Equipement e = new Equipement(reference, nom, type, salle, null);
        if (caseHorsService.isSelected()) {
            e.setEtat(EtatEquipement.HORS_SERVICE);
        }
        return e;
    }

    private void ajouter() {
        Equipement e = lireFormulaire();
        if (e == null) {
            return;
        }
        try {
            equipementDao.ajouter(e);
            charger();
        } catch (DaoException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, ex.getMessage() + " (référence déjà utilisée ?)").showAndWait();
        }
    }

    private void modifier() {
        Equipement choisi = table.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis un équipement dans le tableau").showAndWait();
            return;
        }
        Equipement e = lireFormulaire();
        if (e == null) {
            return;
        }
        e.setId(choisi.getId());
        e.setDateAcquisition(choisi.getDateAcquisition());
        try {
            equipementDao.modifier(e);
            panneDao.mettreAJourEquipement(e.getId());
            charger();
        } catch (DaoException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, ex.getMessage() + " (référence déjà utilisée ?)").showAndWait();
        }
    }

    private void supprimer() {
        Equipement e = table.getSelectionModel().getSelectedItem();
        if (e == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis un équipement dans le tableau").showAndWait();
            return;
        }
        try {
            equipementDao.supprimer(e.getId());
            charger();
        } catch (DaoException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }
}
