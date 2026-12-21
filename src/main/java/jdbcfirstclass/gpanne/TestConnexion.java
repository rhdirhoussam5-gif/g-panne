package jdbcfirstclass.gpanne;

import jdbcfirstclass.gpanne.dao.impl.EquipementDao;
import jdbcfirstclass.gpanne.dao.impl.PanneDao;
import jdbcfirstclass.gpanne.dao.impl.TechnicienDao;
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

        System.out.println("\nUtilisateurs : " + new UtilisateurDao().listerTous());
        System.out.println("Techniciens  : " + new TechnicienDao().listerTous());
        System.out.println("Equipements  : " + new EquipementDao().listerTous());

        PanneDao panneDao = new PanneDao();
        Equipement imprimante = new EquipementDao().trouverParId(2);
        Panne p = panneDao.ajouter(new Panne("Bourrage papier (test DAO)", Priorite.BASSE, imprimante, null));
        System.out.println("\nPanne ajoutee : " + p);
        p.setStatut(StatutPanne.RESOLUE);
        System.out.println("Modifiee      : " + panneDao.modifier(p) + " -> " + panneDao.trouverParId(p.getId()));
        System.out.println("Supprimee     : " + panneDao.supprimer(p.getId()));

        System.out.println("\nPannes : ");
        panneDao.listerTous().forEach(x -> System.out.println("  " + x + " / technicien : " + x.getTechnicien()));

        DBConnection.close();
    }
}
