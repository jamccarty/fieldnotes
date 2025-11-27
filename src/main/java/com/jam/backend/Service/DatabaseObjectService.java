package com.jam.backend.Service;

import com.jam.backend.DAO.DatabaseObjectDAO;
import com.jam.backend.Entities.DatabaseObject;

public abstract class DatabaseObjectService<T extends DatabaseObject, D extends DatabaseObjectDAO<T>> {
    protected final D DAO;

    public DatabaseObjectService(D dao) {
        this.DAO = dao;
    }

    /**
     * validate that text is valid to be inserted
     * @param text
     * @return true if valid, false if not
     */
    protected boolean validateText(String text) {
        if (text == null) return false;
        if (text.equals("")) return false;
        return true;
    }
    
    /**
     * remove element of id id from database
     * @param id
     * @return true if successful, false if not
     */
    public boolean remove(int id) {
        return this.DAO.delete(id);
    }

    /**
     * edit existing element in database
     * @param id id of element to edit
     * @param instance instance with desired changes
     * @return true if successful, false if not
     */
    public boolean edit(int id, T instance) {
        return this.DAO.update(id, instance);
    }
}
