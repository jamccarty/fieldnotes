package com.jam.backend.DAO;

import java.util.ArrayList;

import com.jam.backend.Entities.DatabaseObject;

public interface ChildDAO<T extends DatabaseObject> {
    public ArrayList<T> getByParentId(int id);
    public ArrayList<T> getByParentId(int id, boolean closeConnection);

}
