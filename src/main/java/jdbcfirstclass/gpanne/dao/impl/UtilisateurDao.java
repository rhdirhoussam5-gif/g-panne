package jdbcfirstclass.gpanne.dao.impl;

import jdbcfirstclass.gpanne.dao.DaoException;
import jdbcfirstclass.gpanne.dao.IDao;
import jdbcfirstclass.gpanne.model.Role;
import jdbcfirstclass.gpanne.model.Utilisateur;
import jdbcfirstclass.gpanne.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDao implements IDao<Utilisateur> {

    @Override
    public Utilisateur ajouter(Utilisateur u) {
        String sql = "INSERT INTO Utilisateur(nom, prenom, email, mot_de_passe, role) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, u);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) u.setId(rs.getInt(1)); }
            return u;
        } catch (SQLException e) { throw new DaoException("Ajout utilisateur impossible", e); }
    }

    @Override
    public boolean modifier(Utilisateur u) {
        String sql = "UPDATE Utilisateur SET nom=?, prenom=?, email=?, mot_de_passe=?, role=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            remplir(ps, u);
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DaoException("Modification utilisateur impossible", e); }
    }

    @Override
    public boolean supprimer(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM Utilisateur WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DaoException("Suppression utilisateur impossible", e); }
    }

    @Override
    public Utilisateur trouverParId(int id) {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT * FROM Utilisateur WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("Recherche utilisateur impossible", e); }
    }

    @Override
    public List<Utilisateur> listerTous() {
        List<Utilisateur> liste = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Utilisateur ORDER BY nom, prenom")) {
            while (rs.next()) liste.add(map(rs));
        } catch (SQLException e) { throw new DaoException("Liste utilisateurs impossible", e); }
        return liste;
    }

    /** Ex. listerParRole(Role.TECHNICIEN) pour la liste des techniciens. */
    public List<Utilisateur> listerParRole(Role role) {
        List<Utilisateur> liste = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "SELECT * FROM Utilisateur WHERE role=? ORDER BY nom, prenom")) {
            ps.setString(1, role.name());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        } catch (SQLException e) { throw new DaoException("Liste par role impossible", e); }
        return liste;
    }

    /** Utile pour l'ecran de connexion : retourne l'utilisateur si email + mot de passe sont corrects. */
    public Utilisateur authentifier(String email, String motDePasse) {
        String sql = "SELECT * FROM Utilisateur WHERE email=? AND mot_de_passe=? COLLATE Latin1_General_CS_AS";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, motDePasse);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("Authentification impossible", e); }
    }

    private void remplir(PreparedStatement ps, Utilisateur u) throws SQLException {
        ps.setString(1, u.getNom());
        ps.setString(2, u.getPrenom());
        ps.setString(3, u.getEmail());
        ps.setString(4, u.getMotDePasse());
        ps.setString(5, u.getRole().name());
    }

    static Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(Role.valueOf(rs.getString("role")));
        return u;
    }
}
