package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.model.Panne;
import jdbcfirstclass.gpanne.model.Priorite;
import jdbcfirstclass.gpanne.model.StatutPanne;
import jdbcfirstclass.gpanne.util.Couleurs;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class PannesController {

    @FXML
    private TextField champRecherche;
    @FXML
    private ComboBox<StatutPanne> filtreStatut;
    @FXML
    private ComboBox<Priorite> filtrePriorite;
    @FXML
    private Button boutonEffacer;
    @FXML
    private Button boutonExporter;
    @FXML
    private TableView<Panne> table;
    @FXML
    private TableColumn<Panne, Object> colonnePriorite;
    @FXML
    private TableColumn<Panne, Object> colonneStatut;
    @FXML
    private TextField champDescription;
    @FXML
    private ComboBox<Priorite> comboPriorite;
    @FXML
    private Button boutonModifier;
    @FXML
    private Button boutonAnnuler;

    private PanneDao panneDao = new PanneDao();

    @FXML
    public void initialize() {
        Couleurs.colorer(colonnePriorite);
        Couleurs.colorer(colonneStatut);
        filtreStatut.getItems().addAll(StatutPanne.values());
        filtrePriorite.getItems().addAll(Priorite.values());
        comboPriorite.getItems().addAll(Priorite.values());

        champRecherche.setOnAction(event -> charger());
        filtreStatut.setOnAction(event -> charger());
        filtrePriorite.setOnAction(event -> charger());
        boutonEffacer.setOnAction(event -> {
            champRecherche.clear();
            filtreStatut.setValue(null);
            filtrePriorite.setValue(null);
            charger();
        });
        boutonExporter.setOnAction(event -> exporter());
        boutonModifier.setOnAction(event -> modifier());
        boutonAnnuler.setOnAction(event -> annuler());

        // Quand on choisit une panne, on remplit le formulaire
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancienne, p) -> {
            if (p == null) {
                champDescription.clear();
                comboPriorite.setValue(null);
            } else {
                champDescription.setText(p.getDescription());
                comboPriorite.setValue(p.getPriorite());
            }
        });
        charger();
    }

    /** Affiche les pannes qui correspondent a la recherche et aux filtres. */
    private void charger() {
        String recherche = champRecherche.getText().trim().toLowerCase();
        StatutPanne statut = filtreStatut.getValue();
        Priorite priorite = filtrePriorite.getValue();

        table.getSelectionModel().clearSelection();
        table.getItems().clear();
        for (Panne p : panneDao.listerTous()) {
            String texte = (p.getDescription() + " " + p.getEquipement() + " " + p.getEmploye()).toLowerCase();
            if (texte.contains(recherche)
                    && (statut == null || p.getStatut() == statut)
                    && (priorite == null || p.getPriorite() == priorite)) {
                table.getItems().add(p);
            }
        }
    }

    /** Retourne la panne choisie si on peut encore la modifier, sinon null. */
    private Panne panneChoisie() {
        Panne p = table.getSelectionModel().getSelectedItem();
        if (p == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis une panne dans le tableau").showAndWait();
            return null;
        }
        if (p.estTerminee()) {
            new Alert(Alert.AlertType.ERROR, "Une panne résolue ou annulée ne peut plus être modifiée").showAndWait();
            return null;
        }
        return p;
    }

    private void modifier() {
        Panne p = panneChoisie();
        if (p == null) {
            return;
        }
        String description = champDescription.getText().trim();
        if (description.isEmpty() || description.length() > 500) {
            new Alert(Alert.AlertType.ERROR, "La description est obligatoire (500 caractères maximum)").showAndWait();
            return;
        }
        p.setDescription(description);
        p.setPriorite(comboPriorite.getValue());
        enregistrer(p);
    }

    private void annuler() {
        Panne p = panneChoisie();
        if (p == null) {
            return;
        }
        p.annuler();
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

    private void exporter() {
        FileChooser choix = new FileChooser();
        choix.setInitialFileName("pannes.csv");
        File fichier = choix.showSaveDialog(table.getScene().getWindow());
        if (fichier != null) {
            ecrireCsv(fichier);
        }
    }

    /** Ecrit les pannes affichees dans le tableau. */
    private void ecrireCsv(File fichier) {
        // \uFEFF au debut : Excel affiche bien les accents
        String csv = "\uFEFFid;equipement;description;priorite;statut;declaration;resolution;employe;technicien\n";
        for (Panne p : table.getItems()) {
            csv += p.getId() + ";" + texte(p.getEquipement()) + ";" + texte(p.getDescription()) + ";"
                    + p.getPriorite() + ";" + p.getStatut() + ";" + p.getDateDeclaration() + ";"
                    + texte(p.getDateResolution()) + ";" + texte(p.getEmploye()) + ";" + texte(p.getTechnicien()) + "\n";
        }
        try {
            Files.writeString(fichier.toPath(), csv);
            new Alert(Alert.AlertType.INFORMATION, "Export terminé").showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Export impossible").showAndWait();
        }
    }

    /** Met la valeur entre guillemets, ou rien si elle est null. */
    private String texte(Object valeur) {
        if (valeur == null) {
            return "";
        }
        return "\"" + valeur.toString().replace("\"", "\"\"") + "\"";
    }
}
