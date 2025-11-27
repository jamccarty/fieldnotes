package com.jam.backend.Entities;

public interface DatabaseObjectFactory <T extends DatabaseObject> {
    public T create(String text);
}
