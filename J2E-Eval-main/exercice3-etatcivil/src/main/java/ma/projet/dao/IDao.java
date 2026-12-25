package ma.projet.dao;

import java.util.List;

/**
 * Generic CRUD contract reused by every entity of the project.
 */
public interface IDao<T> {

    boolean create(T o);

    boolean update(T o);

    boolean delete(T o);

    T findById(int id);

    List<T> findAll();
}
