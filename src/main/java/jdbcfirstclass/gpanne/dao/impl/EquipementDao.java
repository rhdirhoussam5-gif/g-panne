package jdbcfirstclass.gpanne.dao.impl;

import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.IDao;
import jdbcfirstclass.gpanne.model.Equipement;
import jdbcfirstclass.gpanne.model.EtatEquipement;
import jdbcfirstclass.gpanne.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipementDao implements IDao<Equipement> {

    @Override
    public Equipement ajouter(Equipement e) {
        String sql = "INSERT INTO Equipement(reference, nom, type, localisation, date_acquisition, etat) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, e);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) e.setId(rs.getInt(1)); }
            return e;
        } catch (SQLException ex) { throw new DaoException("Ajout equipement impossible", ex); }
    }

    @Override
    public boolean modifier(Equipement e) {
        String sql = "UPDATE Equipement SET reference=?, nom=?, type=?, localisation=?, date_acquisition=?, etat=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            remplir(ps, e);
            ps.setInt(7, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { throw new DaoException("Modification equipement impossible", ex); }
    }

    @Override
    public boolean supprimer(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM Equipement WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { throw new DaoException("Suppression equipement impossible (a-t-il des pannes ?)", ex); }
    }

    @Override
    public Equipement trouverParId(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT * FROM Equipement WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException ex) { throw new DaoException("Recherche equipement impossible", ex); }
    }

    @Override
    public List<Equipement> listerTous() {
        List<Equipement> liste = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Equipement ORDER BY reference")) {
            while (rs.next()) liste.add(map(rs));
        } catch (SQLException ex) { throw new DaoException("Liste equipements impossible", ex); }
        return liste;
    }

    /** Change uniquement l'etat (ex. EN_PANNE quand une panne est declaree). */
    public boolean changerEtat(int id, EtatEquipement etat) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("UPDATE Equipement SET etat=? WHERE id=?")) {
            ps.setString(1, etat.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { throw new DaoException("Changement d'etat impossible", ex); }
    }

    private void remplir(PreparedStatement ps, Equipement e) throws SQLException {
        ps.setString(1, e.getReference());
        ps.setString(2, e.getNom());
        ps.setString(3, e.getType());
        ps.setString(4, e.getLocalisation());
        ps.setDate(5, e.getDateAcquisition() != null ? Date.valueOf(e.getDateAcquisition()) : null);
        ps.setString(6, e.getEtat().name());
    }

    static Equipement map(ResultSet rs) throws SQLException {
        Equipement e = new Equipement();
        e.setId(rs.getInt("id"));
        e.setReference(rs.getString("reference"));
        e.setNom(rs.getString("nom"));
        e.setType(rs.getString("type"));
        e.setLocalisation(rs.getString("localisation"));
        Date d = rs.getDate("date_acquisition");
        e.setDateAcquisition(d != null ? d.toLocalDate() : null);
        e.setEtat(EtatEquipement.valueOf(rs.getString("etat")));
        return e;
    }
}
