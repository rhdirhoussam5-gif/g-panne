package jdbcfirstclass.gpanne.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.impl.UtilisateurDao;
import jdbcfirstclass.gpanne.model.Role;
import jdbcfirstclass.gpanne.model.Utilisateur;
import jdbcfirstclass.gpanne.util.Session;

public class UtilisateursController {

    @FXML
    private TableView<Utilisateur> table;
    @FXML
    private TextField champNom;
    @FXML
    private TextField champPrenom;
    @FXML
    private TextField champEmail;
    @FXML
    private PasswordField champMotDePasse;
    @FXML
    private ComboBox<Role> comboRole;
    @FXML
    private Button boutonAjouter;
    @FXML
    private Button boutonModifier;
    @FXML
    private Button boutonSupprimer;

    private UtilisateurDao utilisateurDao = new UtilisateurDao();

    @FXML
    public void initialize() {
        comboRole.getItems().addAll(Role.values());

        boutonAjouter.setOnAction(event -> ajouter());
        boutonModifier.setOnAction(event -> modifier());
        boutonSupprimer.setOnAction(event -> supprimer());

        // Quand on choisit un utilisateur, on remplit le formulaire (sans le mot de passe)
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, u) -> {
            if (u == null) {
                vider();
            } else {
                champNom.setText(u.getNom());
                champPrenom.setText(u.getPrenom());
                champEmail.setText(u.getEmail());
                champMotDePasse.clear();
                comboRole.setValue(u.getRole());
            }
        });
        charger();
    }

    private void charger() {
        table.getSelectionModel().clearSelection();
        table.getItems().setAll(utilisateurDao.listerTous());
        vider();
    }

    private void vider() {
        champNom.clear();
        champPrenom.clear();
        champEmail.clear();
        champMotDePasse.clear();
        comboRole.setValue(null);
    }

    /** Cree un utilisateur avec les champs du formulaire, ou retourne null si un champ manque. */
    private Utilisateur lireFormulaire() {
        String nom = champNom.getText().trim();
        String prenom = champPrenom.getText().trim();
        String email = champEmail.getText().trim();
        Role role = comboRole.getValue();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || role == null) {
            new Alert(Alert.AlertType.ERROR, "Nom, prénom, email et rôle sont obligatoires").showAndWait();
            return null;
        }
        return new Utilisateur(nom, prenom, email, champMotDePasse.getText(), role);
    }

    private void ajouter() {
        Utilisateur u = lireFormulaire();
        if (u == null) {
            return;
        }
        if (u.getMotDePasse().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Le mot de passe est obligatoire").showAndWait();
            return;
        }
        try {
            utilisateurDao.ajouter(u);
            charger();
        } catch (DaoException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage() + " (email déjà utilisé ?)").showAndWait();
        }
    }

    private void modifier() {
        Utilisateur choisi = table.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis un utilisateur dans le tableau").showAndWait();
            return;
        }
        Utilisateur u = lireFormulaire();
        if (u == null) {
            return;
        }
        if (choisi.getId() == Session.getUtilisateur().getId() && u.getRole() != Role.ADMIN) {
            new Alert(Alert.AlertType.ERROR, "Tu ne peux pas changer ton propre rôle").showAndWait();
            return;
        }
        u.setId(choisi.getId());
        // Mot de passe vide = on garde l'ancien
        if (u.getMotDePasse().isEmpty()) {
            u.setMotDePasse(choisi.getMotDePasse());
        }
        try {
            utilisateurDao.modifier(u);
            charger();
        } catch (DaoException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage() + " (email déjà utilisé ?)").showAndWait();
        }
    }

    private void supprimer() {
        Utilisateur u = table.getSelectionModel().getSelectedItem();
        if (u == null) {
            new Alert(Alert.AlertType.ERROR, "Choisis un utilisateur dans le tableau").showAndWait();
            return;
        }
        if (u.getId() == Session.getUtilisateur().getId()) {
            new Alert(Alert.AlertType.ERROR, "Tu ne peux pas supprimer ton propre compte").showAndWait();
            return;
        }
        try {
            utilisateurDao.supprimer(u.getId());
            charger();
        } catch (DaoException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage() + " (a-t-il des pannes ?)").showAndWait();
        }
    }
}
