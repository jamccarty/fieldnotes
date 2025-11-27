package com.jam.backend.Entities;
import java.util.ArrayList;

public class Universe extends DatabaseObject {
    private ArrayList<Universe> child_continuities;

    Universe(String text) {
        super(text);
        this.child_continuities = null;
    }

    @Override
    public String toString() {
        if (this.child_continuities == null) {
            return "UNIVERSE -\n\tid: " + this.id +
                        "\n\tname: " + this.text +
                        "\n\tNumber child universes: UNINITIALIZED";
        }
        return "UNIVERSE -\n\tid: " + this.id +
                        "\n\tname: " + this.text +
                        "\n\tNumber child universes: " + this.child_continuities.size();
    }

    public ArrayList<Universe> getChildContinuities() {
        return this.child_continuities;
    }

    public void setChildContinuities(ArrayList<Universe> child_continuities) {
        this.child_continuities = child_continuities;
    }

    /**
     * 
     * @param child_continuity
     */
    public void addChildContinuity(Universe child_continuity) {
        if (this.child_continuities == null) {
            this.child_continuities = new ArrayList<>();
        }
        this.child_continuities.add(child_continuity);
    }

    public void addMultipleChildContinuities(ArrayList<Universe> child_continuities) {
        if (this.child_continuities == null) {
            this.child_continuities = new ArrayList<>();
        }
        this.child_continuities.addAll(child_continuities);
    }
}
