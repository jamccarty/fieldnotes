package com.jam.backend.Entities;

import java.util.ArrayList;

import com.jam.backend.Exceptions.BlankTextException;

public class Note extends DatabaseObject {
    private Integer universe_id;
    private Integer continuity_id;

    private ArrayList<Tag> tags; //in NoteTags

    Note(String body_text) {
        super(body_text);
        this.universe_id = null;
        this.continuity_id = null;

        this.tags = new ArrayList<>();
    }

    @Override
    public boolean validateData(){
        if (!super.validateData()) return false;

        if (this.universe_id == null || this.continuity_id == null) return false;

        if (this.universe_id < 0 || this.continuity_id < 0) return false;

        return true;
    }


    @Override
    public String toString() {
        return "NOTE -" +
                "\n\tid: " + this.id +
                "\n\tbody_text: " + this.text +
                "\n\tuniverse_id: " + this.universe_id +
                "\n\tcontinuity_id: " + this.continuity_id +
                "\n\tNumber tags: " + this.tags.size();
    }

    public Integer getUniverseId() {
        return this.universe_id;
    }

    public void setUniverseId(int universe_id) {
        this.universe_id = universe_id;
    }

    public void setContinuityId(int continuity_id) {
        this.continuity_id = continuity_id;
    }

    public Integer getContinuityId() {
        return this.continuity_id;
    }

    public void setTags(ArrayList<Tag> tags) {
        this.tags = tags;
    }

    public ArrayList<Tag> getTags() {
        return this.tags;
    }

    public void addTag(Tag tag) throws BlankTextException {
        if (tag == null) {
            return;
        }
        if (tag.getText().equals("") || tag.getText() == null) {
            throw new BlankTextException("added Tag name cannot be null");
        }
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        this.tags.add(tag);
    }

    public void addMultipleTags(ArrayList<Tag> additional_tags) {
        if (additional_tags == null) {
            return;
        }
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        this.tags.addAll(additional_tags);
    }

    public boolean removeTag(Tag tag) {
        if (this.tags == null) {
            return false;
        }
        if (tag == null) {
            return false;
        }
        return this.tags.remove(tag);
    }
}
