package jdbcfirstclass.gpanne.dao.impl;

import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.IDao;
import jdbcfirstclass.gpanne.model.*;
import jdbcfirstclass.gpanne.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PanneDao implements IDao<Panne> {

    /** Une seule requete : chaque Panne revient avec son equipement, son employe et son technicien. */
    private static final String SELECT =
            "SELECT p.id, p.description, p.date_declaration, p.date_resolution, p.priorite, p.statut, " +
            "       e.id AS e_id, e.reference, e.nom AS e_nom, e.type, e.localisation, e.date_acquisition, e.etat, " +
            "       emp.id AS emp_id, emp.nom AS emp_nom, emp.prenom AS emp_prenom, emp.email AS emp_email, emp.role AS emp_role, " +
            "       tec.id AS tec_id, tec.nom AS tec_nom, tec.prenom AS tec_prenom, tec.email AS tec_email, tec.role AS tec_role " +
            "FROM Panne p " +
            "JOIN Equipement e ON e.id = p.id_equipement " +
            "JOIN Utilisateur emp ON emp.id = p.id_employe " +
            "LEFT JOIN Utilisateur tec ON tec.id = p.id_technicien ";

    @Override
    public Panne ajouter(Panne p) {
        String sql = "INSERT INTO Panne(description, date_declaration, date_resolution, priorite, statut, " +
                     "id_equipement, id_employe, id_technicien) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) p.setId(rs.getInt(1)); }
            return p;
        } catch (SQLException e) { throw new DaoException("Ajout panne impossible", e); }
    }

    @Override
    public boolean modifier(Panne p) {
        String sql = "UPDATE Panne SET description=?, date_declaration=?, date_resolution=?, priorite=?, statut=?, " +
                     "id_equipement=?, id_employe=?, id_technicien=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            remplir(ps, p);
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DaoException("Modification panne impossible", e); }
    }

    @Override
    public boolean supprimer(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM Panne WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DaoException("Suppression panne impossible", e); }
    }

    @Override
    public Panne trouverParId(int id) {
        List<Panne> r = lister(SELECT + "WHERE p.id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override
    public List<Panne> listerTous() {
        return lister(SELECT + "ORDER BY p.date_declaration DESC, p.id DESC");
    }

    public List<Panne> listerParStatut(StatutPanne statut) {
        return lister(SELECT + "WHERE p.statut = ? ORDER BY p.date_declaration DESC", statut.name());
    }

    /** Historique d'un equipement. */
    public List<Panne> listerParEquipement(int idEquipement) {
        return lister(SELECT + "WHERE p.id_equipement = ? ORDER BY p.date_declaration DESC", idEquipement);
    }

    /** Pannes declarees par un employe ("mes declarations"). */
    public List<Panne> listerParEmploye(int idEmploye) {
        return lister(SELECT + "WHERE p.id_employe = ? ORDER BY p.date_declaration DESC", idEmploye);
    }

    /** Pannes prises en charge par un technicien ("mes pannes"). */
    public List<Panne> listerParTechnicien(int idTechnicien) {
        return lister(SELECT + "WHERE p.id_technicien = ? ORDER BY p.date_declaration DESC", idTechnicien);
    }

    /** Met l'etat de l'equipement a jour selon ses pannes. HORS_SERVICE est choisi a la main, on n'y touche pas. */
    public void mettreAJourEquipement(int idEquipement) {
        EquipementDao equipementDao = new EquipementDao();
        if (equipementDao.trouverParId(idEquipement).getEtat() == EtatEquipement.HORS_SERVICE) {
            return;
        }

        EtatEquipement etat = EtatEquipement.EN_SERVICE;
        for (Panne p : listerParEquipement(idEquipement)) {
            if (p.getStatut() == StatutPanne.EN_COURS) {
                etat = EtatEquipement.EN_REPARATION;
            } else if (p.getStatut() == StatutPanne.DECLAREE && etat == EtatEquipement.EN_SERVICE) {
                etat = EtatEquipement.EN_PANNE;
            }
        }
        equipementDao.changerEtat(idEquipement, etat);
    }

    private List<Panne> lister(String sql, Object... params) {
        List<Panne> liste = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(map(rs));
            }
        } catch (SQLException e) { throw new DaoException("Lecture des pannes impossible", e); }
        return liste;
    }

    private void remplir(PreparedStatement ps, Panne p) throws SQLException {
        ps.setString(1, p.getDescription());
        ps.setDate(2, Date.valueOf(p.getDateDeclaration()));
        ps.setDate(3, p.getDateResolution() != null ? Date.valueOf(p.getDateResolution()) : null);
        ps.setString(4, p.getPriorite().name());
        ps.setString(5, p.getStatut().name());
        ps.setInt(6, p.getEquipement().getId());
        ps.setInt(7, p.getEmploye().getId());
        if (p.getTechnicien() != null) ps.setInt(8, p.getTechnicien().getId()); else ps.setNull(8, Types.INTEGER);
    }

    private Panne map(ResultSet rs) throws SQLException {
        Panne p = new Panne();
        p.setId(rs.getInt("id"));
        p.setDescription(rs.getString("description"));
        p.setDateDeclaration(rs.getDate("date_declaration").toLocalDate());
        Date res = rs.getDate("date_resolution");
        p.setDateResolution(res != null ? res.toLocalDate() : null);
        p.setPriorite(Priorite.valueOf(rs.getString("priorite")));
        p.setStatut(StatutPanne.valueOf(rs.getString("statut")));

        Equipement e = new Equipement();
        e.setId(rs.getInt("e_id"));
        e.setReference(rs.getString("reference"));
        e.setNom(rs.getString("e_nom"));
        e.setType(rs.getString("type"));
        e.setLocalisation(rs.getString("localisation"));
        Date acq = rs.getDate("date_acquisition");
        e.setDateAcquisition(acq != null ? acq.toLocalDate() : null);
        e.setEtat(EtatEquipement.valueOf(rs.getString("etat")));
        p.setEquipement(e);

        p.setEmploye(utilisateur(rs, "emp_"));
        rs.getInt("tec_id");
        if (!rs.wasNull()) p.setTechnicien(utilisateur(rs, "tec_"));
        return p;
    }

    /** Lit un utilisateur joint (sans son mot de passe). */
    private Utilisateur utilisateur(ResultSet rs, String prefixe) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt(prefixe + "id"));
        u.setNom(rs.getString(prefixe + "nom"));
        u.setPrenom(rs.getString(prefixe + "prenom"));
        u.setEmail(rs.getString(prefixe + "email"));
        u.setRole(Role.valueOf(rs.getString(prefixe + "role")));
        return u;
    }
}
