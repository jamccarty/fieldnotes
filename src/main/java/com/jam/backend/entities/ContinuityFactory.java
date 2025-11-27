package com.jam.backend.Entities;

public class ContinuityFactory implements DatabaseObjectFactory<Continuity> {
    @Override
    public Continuity create(String text) {
        return new Continuity(text);
    }
}
