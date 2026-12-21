package jdbcfirstclass.gpanne.dao.impl;

import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.IDao;
import jdbcfirstclass.gpanne.model.*;
import jdbcfirstclass.gpanne.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PanneDao implements IDao<Panne> {

    /** Une seule requete avec jointures : chaque Panne revient avec son equipement, technicien et declarant. */
    private static final String SELECT =
            "SELECT p.id, p.description, p.date_declaration, p.date_resolution, p.priorite, p.statut, " +
            "       e.id AS e_id, e.reference, e.nom AS e_nom, e.type, e.localisation, e.date_acquisition, e.etat, " +
            "       t.id AS t_id, t.nom AS t_nom, t.prenom AS t_prenom, t.telephone, t.email AS t_email, t.specialite, t.disponible, " +
            "       u.id AS u_id, u.nom AS u_nom, u.prenom AS u_prenom, u.email AS u_email, u.role " +
            "FROM Panne p " +
            "JOIN Equipement e ON e.id = p.id_equipement " +
            "LEFT JOIN Technicien t ON t.id = p.id_technicien " +
            "LEFT JOIN Utilisateur u ON u.id = p.id_utilisateur ";

    @Override
    public Panne ajouter(Panne p) {
        String sql = "INSERT INTO Panne(description, date_declaration, date_resolution, priorite, statut, " +
                     "id_equipement, id_technicien, id_utilisateur) VALUES (?,?,?,?,?,?,?,?)";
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
                     "id_equipement=?, id_technicien=?, id_utilisateur=? WHERE id=?";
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

    public List<Panne> listerParEquipement(int idEquipement) {
        return lister(SELECT + "WHERE p.id_equipement = ? ORDER BY p.date_declaration DESC", idEquipement);
    }

    public List<Panne> listerParTechnicien(int idTechnicien) {
        return lister(SELECT + "WHERE p.id_technicien = ? ORDER BY p.date_declaration DESC", idTechnicien);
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
        if (p.getTechnicien() != null) ps.setInt(7, p.getTechnicien().getId()); else ps.setNull(7, Types.INTEGER);
        if (p.getUtilisateur() != null) ps.setInt(8, p.getUtilisateur().getId()); else ps.setNull(8, Types.INTEGER);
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

        int idTech = rs.getInt("t_id");
        if (!rs.wasNull()) {
            Technicien t = new Technicien();
            t.setId(idTech);
            t.setNom(rs.getString("t_nom"));
            t.setPrenom(rs.getString("t_prenom"));
            t.setTelephone(rs.getString("telephone"));
            t.setEmail(rs.getString("t_email"));
            t.setSpecialite(rs.getString("specialite"));
            t.setDisponible(rs.getBoolean("disponible"));
            p.setTechnicien(t);
        }

        int idUser = rs.getInt("u_id");
        if (!rs.wasNull()) {
            Utilisateur u = new Utilisateur();
            u.setId(idUser);
            u.setNom(rs.getString("u_nom"));
            u.setPrenom(rs.getString("u_prenom"));
            u.setEmail(rs.getString("u_email"));
            u.setRole(Role.valueOf(rs.getString("role")));
            p.setUtilisateur(u);
        }
        return p;
    }
}
