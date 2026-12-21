package jdbcfirstclass.gpanne.dao.impl;

import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.IDao;
import jdbcfirstclass.gpanne.model.Technicien;
import jdbcfirstclass.gpanne.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TechnicienDao implements IDao<Technicien> {

    @Override
    public Technicien ajouter(Technicien t) {
        String sql = "INSERT INTO Technicien(nom, prenom, telephone, email, specialite, disponible) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, t);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) t.setId(rs.getInt(1)); }
            return t;
        } catch (SQLException e) { throw new DaoException("Ajout technicien impossible", e); }
    }

    @Override
    public boolean modifier(Technicien t) {
        String sql = "UPDATE Technicien SET nom=?, prenom=?, telephone=?, email=?, specialite=?, disponible=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            remplir(ps, t);
            ps.setInt(7, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DaoException("Modification technicien impossible", e); }
    }

    @Override
    public boolean supprimer(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM Technicien WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DaoException("Suppression technicien impossible", e); }
    }

    @Override
    public Technicien trouverParId(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT * FROM Technicien WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("Recherche technicien impossible", e); }
    }

    @Override
    public List<Technicien> listerTous() {
        return lister("SELECT * FROM Technicien ORDER BY nom, prenom");
    }

    /** Techniciens libres, pour affecter une panne. */
    public List<Technicien> listerDisponibles() {
        return lister("SELECT * FROM Technicien WHERE disponible = 1 ORDER BY nom, prenom");
    }

    private List<Technicien> lister(String sql) {
        List<Technicien> liste = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(map(rs));
        } catch (SQLException e) { throw new DaoException("Liste techniciens impossible", e); }
        return liste;
    }

    private void remplir(PreparedStatement ps, Technicien t) throws SQLException {
        ps.setString(1, t.getNom());
        ps.setString(2, t.getPrenom());
        ps.setString(3, t.getTelephone());
        ps.setString(4, t.getEmail());
        ps.setString(5, t.getSpecialite());
        ps.setBoolean(6, t.isDisponible());
    }

    static Technicien map(ResultSet rs) throws SQLException {
        Technicien t = new Technicien();
        t.setId(rs.getInt("id"));
        t.setNom(rs.getString("nom"));
        t.setPrenom(rs.getString("prenom"));
        t.setTelephone(rs.getString("telephone"));
        t.setEmail(rs.getString("email"));
        t.setSpecialite(rs.getString("specialite"));
        t.setDisponible(rs.getBoolean("disponible"));
        return t;
    }
}
