package jdbcfirstclass.gpanne;

import jdbcfirstclass.gpanne.dao.impl.EquipementDao;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.dao.impl.UtilisateurDao;
import jdbcfirstclass.gpanne.model.*;
import jdbcfirstclass.gpanne.util.DBConnection;

import java.sql.Connection;

/** Lance cette classe (clic droit > Run) pour verifier la connexion et la couche DAO. */
public class TestConnexion {
    public static void main(String[] args) throws Exception {
        Connection cnx = DBConnection.getConnection();
        System.out.println("Connecte a : " + cnx.getMetaData().getDatabaseProductName()
                + " " + cnx.getMetaData().getDatabaseProductVersion() + " / base " + cnx.getCatalog());

        UtilisateurDao utilisateurDao = new UtilisateurDao();
        System.out.println("\nUtilisateurs : " + utilisateurDao.listerTous());
        System.out.println("Techniciens  : " + utilisateurDao.listerParRole(Role.TECHNICIEN));
        System.out.println("Equipements  : " + new EquipementDao().listerTous());

        // Scenario : l'employe se connecte et declare une panne, puis le technicien la prend et la resout
        Utilisateur employe = utilisateurDao.authentifier("employe@gpanne.local", "employe123");
        Utilisateur technicien = utilisateurDao.authentifier("tech@gpanne.local", "tech123");
        System.out.println("\nConnexion employe    : " + employe);
        System.out.println("Connexion technicien : " + technicien);

        PanneDao panneDao = new PanneDao();
        Equipement imprimante = new EquipementDao().trouverParId(2);
        Panne p = panneDao.ajouter(new Panne("Ecran noir (test DAO)", Priorite.MOYENNE, imprimante, employe));
        System.out.println("\nPanne declaree : " + p);
        p.setTechnicien(technicien);
        p.setStatut(StatutPanne.RESOLUE);
        System.out.println("Prise et resolue : " + panneDao.modifier(p) + " -> " + panneDao.trouverParId(p.getId()));
        System.out.println("Mes pannes (technicien) : " + panneDao.listerParTechnicien(technicien.getId()));
        System.out.println("Supprimee (nettoyage) : " + panneDao.supprimer(p.getId()));

        System.out.println("\nPannes de l'employe :");
        panneDao.listerParEmploye(employe.getId()).forEach(x -> System.out.println("  " + x
                + " / technicien : " + (x.getTechnicien() != null ? x.getTechnicien().getPrenom() : "aucun")));

        DBConnection.close();
    }
}
