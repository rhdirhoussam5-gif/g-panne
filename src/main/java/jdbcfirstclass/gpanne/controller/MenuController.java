package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import jdbcfirstclass.gpanne.HelloApplication;
import jdbcfirstclass.gpanne.model.Role;
import jdbcfirstclass.gpanne.model.Utilisateur;
import jdbcfirstclass.gpanne.util.Session;

import java.io.IOException;

public class MenuController {

    @FXML
    private BorderPane fenetre;
    @FXML
    private VBox menu;
    @FXML
    private Label labelUtilisateur;
    @FXML
    private Button boutonTableauDeBord;
    @FXML
    private Button boutonUtilisateurs;
    @FXML
    private Button boutonEquipements;
    @FXML
    private Button boutonToutesPannes;
    @FXML
    private Button boutonATraiter;
    @FXML
    private Button boutonDeclarer;
    @FXML
    private Button boutonMesDeclarations;
    @FXML
    private Button boutonDeconnexion;

    @FXML
    public void initialize() {
        boutonTableauDeBord.setOnAction(event -> afficher("dashboard-view.fxml"));
        boutonUtilisateurs.setOnAction(event -> afficher("utilisateurs-view.fxml"));
        boutonEquipements.setOnAction(event -> afficher("equipements-view.fxml"));
        boutonToutesPannes.setOnAction(event -> afficher("pannes-view.fxml"));
        boutonATraiter.setOnAction(event -> afficher("a-traiter-view.fxml"));
        boutonDeclarer.setOnAction(event -> afficher("declarer-view.fxml"));
        boutonMesDeclarations.setOnAction(event -> afficher("mes-declarations-view.fxml"));
        boutonDeconnexion.setOnAction(event -> seDeconnecter());

        Utilisateur utilisateur = Session.getUtilisateur();
        labelUtilisateur.setText(utilisateur.toString());

        // On enleve les boutons qui ne sont pas pour ce role, puis on ouvre le premier ecran
        if (utilisateur.getRole() == Role.ADMIN) {
            menu.getChildren().removeAll(boutonATraiter, boutonDeclarer, boutonMesDeclarations);
            afficher("dashboard-view.fxml");
        } else if (utilisateur.getRole() == Role.TECHNICIEN) {
            menu.getChildren().removeAll(boutonUtilisateurs, boutonEquipements, boutonToutesPannes,
                    boutonDeclarer, boutonMesDeclarations);
            afficher("dashboard-view.fxml");
        } else {
            menu.getChildren().removeAll(boutonTableauDeBord, boutonUtilisateurs, boutonEquipements,
                    boutonToutesPannes, boutonATraiter);
            afficher("declarer-view.fxml");
        }
    }

    /** Affiche un ecran au centre de la fenetre. */
    private void afficher(String fichier) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fichier));
            fenetre.setCenter(loader.load());
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir cet écran").showAndWait();
        }
    }

    private void seDeconnecter() {
        try {
            Session.setUtilisateur(null);
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("login-view.fxml"));
            Stage stage = (Stage) fenetre.getScene().getWindow();
            stage.setTitle("Connexion");
            stage.setScene(new Scene(loader.load(), 320, 240));
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Impossible de se déconnecter").showAndWait();
        }
    }
}
