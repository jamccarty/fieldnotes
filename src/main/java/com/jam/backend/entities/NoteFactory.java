package com.jam.backend.Entities;

public class NoteFactory implements DatabaseObjectFactory<Note> {
    @Override
    public Note create(String text) {
        return new Note(text);
    }
}
