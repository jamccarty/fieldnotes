package com.jam.backend.Service;

import com.jam.backend.DAO.ContinuityDAO;
import com.jam.backend.DAO.UniverseDAO;
import com.jam.backend.Entities.Universe;
import com.jam.backend.Entities.Continuity;

public class UniverseService extends CategoricalService<Universe, UniverseDAO> {
    public UniverseService() {
        super(new UniverseDAO());
    }
}
