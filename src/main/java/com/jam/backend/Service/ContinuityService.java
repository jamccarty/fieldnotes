package com.jam.backend.Service;

import java.util.ArrayList;

import com.jam.backend.DAO.ContinuityDAO;
import com.jam.backend.Entities.Continuity;
import com.jam.backend.Exceptions.BlankTextException;
import com.jam.backend.Exceptions.DMLException;
import com.jam.backend.Exceptions.DQLException;

public class ContinuityService extends CategoricalService<Continuity, ContinuityDAO>{
    public ContinuityService() {
        super(new ContinuityDAO());
    }

    /**
     * get existing continuity matching text and parent_id, or if none exists
     * create a new instance
     * @param text text of desired continuity
     * @param parent_id id of desired continuity's parent universe
     * @param insert whether or not to insert new instance into database upon creation
     * @return Continuity instance
     */
    public Continuity getOrCreate(String text, int parent_id, boolean insert) {
        try {
            Continuity continuity = this.DAO.getByText(text, parent_id);
            if (continuity == null) {
                if (!validateText(text)) throw new BlankTextException("text cannot be blank");

                continuity = this.DAO.create(text, parent_id);

                if (insert) {
                    this.DAO.insert(continuity);
                }
            }
            return continuity;
        } catch (DQLException | DMLException e) {
            return null;
        }
    }

    /**
     * gets all continuities whose parent universe's id = parent_universe_id
     * @param parent_universe_id id of parent universe
     * @return ArrayList<Continuity> of all continuities with that parent universe
     */
    public ArrayList<Continuity> getByParentUniverseId(int parent_universe_id) {
        return this.DAO.getByParentId(parent_universe_id);
    }
}
