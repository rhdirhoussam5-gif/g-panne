package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.model.Panne;
import jdbcfirstclass.gpanne.util.Couleurs;
import jdbcfirstclass.gpanne.util.Session;

public class MesDeclarationsController {

    @FXML
    private TableView<Panne> table;
    @FXML
    private TableColumn<Panne, Object> colonnePriorite;
    @FXML
    private TableColumn<Panne, Object> colonneStatut;

    private PanneDao panneDao = new PanneDao();

    @FXML
    public void initialize() {
        Couleurs.colorer(colonnePriorite);
        Couleurs.colorer(colonneStatut);
        table.getItems().setAll(panneDao.listerParEmploye(Session.getUtilisateur().getId()));
    }
}
