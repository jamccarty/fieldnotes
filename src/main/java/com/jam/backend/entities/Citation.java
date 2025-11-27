package com.jam.backend.Entities;

public class Citation {
    private int id;
    private String title;
    private String author;
    private int publication_year;
    private int issue_number;
    private String media_type;

    Citation() {
        
    }

    // TODO implement
    public boolean addNote(Note note) {
        return true;
    }

    //TODO implement
    public Note removeNote(Note note) {
        return new Note("");
    }

    //TODO implement
    public void delete() {
        
    }

    //TODO implement
    // @Override
    public void setText(String text) {

    }
    //TODO implement
    // @Override
    public String getText() {
        return null;
    }
}
