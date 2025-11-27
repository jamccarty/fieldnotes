package com.jam.backend.Entities;

public abstract class DatabaseObject implements Comparable<DatabaseObject> {
    protected Integer id;
    protected String text;

    public DatabaseObject(String text) {
        this.text = text;
        this.id = null;
    }

    public boolean validateData() {
        if (this.text == null) return false;

        if (this.text.equals("")) return false;

        if (this.id != null) {
            if (this.id < 0) return false;
        }

        return true;
    }

    public Integer getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public int compareTo(DatabaseObject other) {
        if (other == null) {
            throw new IllegalArgumentException("Expected Note but received null");
        }
        if (!(other instanceof Note)) {
            throw new IllegalArgumentException("Expected Note but received type " + other.getClass());
        }
        Note other_note = (Note)other;
        if (this.getId() == null || other.getId() == null) {
            return this.getText().compareTo(other_note.getText());
        }
        return Integer.compare(this.getId(), other.getId());
    }
}