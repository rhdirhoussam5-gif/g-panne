package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.model.StatutPanne;

public class DashboardController {

    @FXML
    private Label labelDeclarees;
    @FXML
    private Label labelEnCours;
    @FXML
    private Label labelResolues;
    @FXML
    private Label labelAnnulees;

    private PanneDao panneDao = new PanneDao();

    @FXML
    public void initialize() {
        labelDeclarees.setText("" + panneDao.listerParStatut(StatutPanne.DECLAREE).size());
        labelEnCours.setText("" + panneDao.listerParStatut(StatutPanne.EN_COURS).size());
        labelResolues.setText("" + panneDao.listerParStatut(StatutPanne.RESOLUE).size());
        labelAnnulees.setText("" + panneDao.listerParStatut(StatutPanne.ANNULEE).size());
    }
}
