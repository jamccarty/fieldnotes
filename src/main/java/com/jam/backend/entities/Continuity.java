package com.jam.backend.Entities;

import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Exceptions.BlankTextException;

public class Continuity extends DatabaseObject {
    public final static int ALL_CONTINUITIES = -1;
    private Integer parent_id;

    public Continuity(String name) {
        super(name);
        this.parent_id = null;
    }

    @Override
    public boolean validateData() {
        if (!super.validateData()) return false;

        if (this.parent_id == null) return false;

        if (this.parent_id < 0) return false;

        return true;
    }

    public Integer getParentId() {
        return this.parent_id;
    }

    public void setParentId(int parent_universe_id) {
        this.parent_id = parent_universe_id;
    }

    @Override
    public String toString() {
        return "UNIVERSE -\n\tid: " + this.id +
                        "\n\tname: " + this.text +
                        "\n\tparent_universe_id: " + this.parent_id;
    }
}
