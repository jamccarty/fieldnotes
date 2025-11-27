package com.jam.backend.Entities;

import java.util.HashMap;
import java.util.ArrayList;

public class UserPreferences {
    /*
     * TODO
     * "Marvel" : ["Peter Parker", "spiders", "Aunt May"]
     * "DC" : ["Cass Cain", "Batfam", "Superman mythos"]
     */

    public static final int NOT_SPECIFIED = -1;

    private HashMap<Integer, ArrayList<Integer>> favorite_tags;
    private int current_universe_id;
    private int current_continuity_id;

    public UserPreferences() {
        this.favorite_tags = new HashMap<>();
        this.current_universe_id = NOT_SPECIFIED;
        this.current_continuity_id = NOT_SPECIFIED;
    }

    public HashMap<Integer, ArrayList<Integer>> getFavoriteTags() {
        return this.favorite_tags;
    }

    public void setFavoriteTags(HashMap<Integer, ArrayList<Integer>> favorite_tags) {
        this.favorite_tags = favorite_tags;
    }

    public void addNewUniverse(int universe_id) {
        this.favorite_tags.put(universe_id, new ArrayList<>());
    }

    public boolean addFavoriteTag(int tag_id) {
        if (this.current_universe_id == NOT_SPECIFIED) {
            return false;
        }
        this.favorite_tags.get(this.current_universe_id).add(tag_id);
        return true;
    }

    public void setCurrentUniverse(int universe_id) {
        this.current_universe_id = universe_id;
    }

    public int getCurrentUniverse() {
        return this.current_universe_id;
    }

    public void setCurrentContinuity(int continuity_id) {
        this.current_continuity_id = continuity_id;
    }

    public int getCurrentContinuity() {
        return this.current_continuity_id;
    }
}
