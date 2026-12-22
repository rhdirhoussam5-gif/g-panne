package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.impl.EquipementDao;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.model.Equipement;
import jdbcfirstclass.gpanne.model.EtatEquipement;
import jdbcfirstclass.gpanne.model.Panne;
import jdbcfirstclass.gpanne.model.Priorite;
import jdbcfirstclass.gpanne.util.Session;

public class DeclarerController {

    @FXML
    private ComboBox<Equipement> comboEquipement;
    @FXML
    private ComboBox<Priorite> comboPriorite;
    @FXML
    private TextArea champDescription;
    @FXML
    private Button boutonDeclarer;

    private EquipementDao equipementDao = new EquipementDao();
    private PanneDao panneDao = new PanneDao();

    @FXML
    public void initialize() {
        comboPriorite.getItems().addAll(Priorite.values());
        for (Equipement e : equipementDao.listerTous()) {
            if (e.getEtat() != EtatEquipement.HORS_SERVICE) {
                comboEquipement.getItems().add(e);
            }
        }

        boutonDeclarer.setOnAction(event -> declarer());
    }

    private void declarer() {
        Equipement equipement = comboEquipement.getValue();
        Priorite priorite = comboPriorite.getValue();
        String description = champDescription.getText().trim();

        if (equipement == null || priorite == null || description.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Équipement, priorité et description sont obligatoires").showAndWait();
            return;
        }
        if (description.length() > 500) {
            new Alert(Alert.AlertType.ERROR, "La description ne doit pas dépasser 500 caractères").showAndWait();
            return;
        }

        try {
            // La date du jour et le statut DECLAREE sont mis par defaut dans Panne
            panneDao.ajouter(new Panne(description, priorite, equipement, Session.getUtilisateur()));
            panneDao.mettreAJourEquipement(equipement.getId());

            comboEquipement.setValue(null);
            comboPriorite.setValue(null);
            champDescription.clear();
            new Alert(Alert.AlertType.INFORMATION, "La panne est déclarée").showAndWait();
        } catch (DaoException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
