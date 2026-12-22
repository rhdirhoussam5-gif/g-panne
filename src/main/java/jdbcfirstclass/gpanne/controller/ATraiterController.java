package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.model.Panne;
import jdbcfirstclass.gpanne.model.StatutPanne;
import jdbcfirstclass.gpanne.util.Couleurs;
import jdbcfirstclass.gpanne.util.Session;

public class ATraiterController {

    @FXML
    private TableView<Panne> tableDeclarees;
    @FXML
    private TableColumn<Panne, Object> colonnePriorite1;
    @FXML
    private Button boutonPrendre;
    @FXML
    private TableView<Panne> tableEnCours;
    @FXML
    private TableColumn<Panne, Object> colonnePriorite2;
    @FXML
    private Button boutonResoudre;

    private PanneDao panneDao = new PanneDao();

    @FXML
    public void initialize() {
        Couleurs.colorer(colonnePriorite1);
        Couleurs.colorer(colonnePriorite2);

        boutonPrendre.setOnAction(event -> prendre());
        boutonResoudre.setOnAction(event -> resoudre());
        charger();
    }

    private void charger() {
        tableDeclarees.getItems().setAll(panneDao.listerParStatut(StatutPanne.DECLAREE));

        // Mes pannes en cours
        tableEnCours.getItems().clear();
        for (Panne p : panneDao.listerParTechnicien(Session.getUtilisateur().getId())) {
            if (p.getStatut() == StatutPanne.EN_COURS) {
                tableEnCours.getItems().add(p);
            }
        }
    }

    private void prendre() {
        Panne p = tableDeclarees.getSelectionModel().getSelectedItem();
        if (p == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis une panne déclarée").showAndWait();
            return;
        }
        p.prendre(Session.getUtilisateur());
        enregistrer(p);
    }

    private void resoudre() {
        Panne p = tableEnCours.getSelectionModel().getSelectedItem();
        if (p == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis une de tes pannes en cours").showAndWait();
            return;
        }
        p.resoudre();
        enregistrer(p);
    }

    private void enregistrer(Panne p) {
        try {
            panneDao.modifier(p);
            panneDao.mettreAJourEquipement(p.getEquipement().getId());
            charger();
        } catch (DaoException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
