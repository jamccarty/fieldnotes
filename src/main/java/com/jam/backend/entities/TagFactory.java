package com.jam.backend.Entities;

public class TagFactory implements DatabaseObjectFactory<Tag>{
    public Tag create(String text) {
        return new Tag(text);
    }
}
