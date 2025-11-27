package com.jam.backend.Service;

import java.util.ArrayList;

import com.jam.backend.DAO.CategoricalDAO;
import com.jam.backend.Entities.DatabaseObject;
import com.jam.backend.Exceptions.BlankTextException;
import com.jam.backend.Exceptions.DMLException;
import com.jam.backend.Exceptions.DQLException;

public abstract class CategoricalService<T extends DatabaseObject, D extends CategoricalDAO<T>> extends DatabaseObjectService<T, D> {
    public CategoricalService(D dao) {
        super(dao);
    }

    /**
     * if exists in database, returns that instance
     * if does not exist, returns new instance that has
     * not been inserted
     * @param text
     * @param insert whether or not to insert into database upon creation
     * @return T instance
     */
    public T getOrCreate(String text, boolean insert) throws BlankTextException{
        try {
            T instance = this.DAO.getByText(text);
            if (instance == null) {
                if (!validateText(text)) throw new BlankTextException("text cannot be blank");

                instance = this.DAO.create(text);

                if (insert) {
                    this.DAO.insert(instance);
                }

                return instance;
            }
            return instance;
        } catch (DQLException | DMLException e) {
            return null;
        }
    }

    /**
     * find all elements containing partial substring
     * @param substring
     * @return ArrayList<T>
     */
    public ArrayList<T> searchBySubstring(String substring) {
        return this.DAO.getBySubstring(substring);
    }

    /**
     * find element with matching text
     * @param text
     * @return T
     */
    public T getByText(String text) {
        return this.DAO.getByText(text);
    }

    /**
     * get all elements in database
     * @return ArrayList<T>
     */
    public ArrayList<T> getAll() {
        return this.searchBySubstring("");
    }
}
