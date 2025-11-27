package com.jam.backend.Entities;

public class UniverseFactory implements DatabaseObjectFactory<Universe>{
    @Override
    public Universe create(String text) {
        return new Universe(text);
    }
}
