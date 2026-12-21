package jdbcfirstclass.gpanne.dao;

import java.util.List;

/** Interface generique CRUD, implementee par chaque DAO. */
public interface IDao<T> {
    /** Insere l'objet et lui affecte l'id genere par la base. */
    T ajouter(T t);
    boolean modifier(T t);
    boolean supprimer(int id);
    T trouverParId(int id);
    List<T> listerTous();
}
