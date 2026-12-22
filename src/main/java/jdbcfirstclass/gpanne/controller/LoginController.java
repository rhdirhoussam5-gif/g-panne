package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import jdbcfirstclass.gpanne.HelloApplication;
import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.impl.UtilisateurDao;
import jdbcfirstclass.gpanne.model.Utilisateur;
import jdbcfirstclass.gpanne.util.Session;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField champEmail;

    @FXML
    private PasswordField champMotDePasse;

    @FXML
    private Button boutonConnexion;

    @FXML
    private Label message;

    private UtilisateurDao utilisateurDao = new UtilisateurDao();

    @FXML
    public void initialize() {
        boutonConnexion.setOnAction(event -> {
            seConnecter();
        });
    }

    private void seConnecter() {
        String email = champEmail.getText().trim();
        String motDePasse = champMotDePasse.getText();

        if (email.isEmpty() || motDePasse.isEmpty()) {
            message.setText("Remplis l'email et le mot de passe");
            return;
        }

        try {
            Utilisateur utilisateur = utilisateurDao.authentifier(email, motDePasse);
            if (utilisateur == null) {
                message.setText("Email ou mot de passe incorrect");
            } else {
                Session.setUtilisateur(utilisateur);
                ouvrirMenu();
            }
        } catch (DaoException e) {
            e.printStackTrace();
            message.setText("Connexion à la base impossible");
        } catch (IOException e) {
            e.printStackTrace();
            message.setText("Impossible d'ouvrir le menu");
        }
    }

    private void ouvrirMenu() throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("menu-view.fxml"));
        Scene scene = new Scene(loader.load(), 1300, 650);
        Stage stage = (Stage) boutonConnexion.getScene().getWindow();
        stage.setTitle("Gestion des pannes");
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
