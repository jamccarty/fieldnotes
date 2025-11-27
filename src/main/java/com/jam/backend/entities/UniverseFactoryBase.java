package com.jam.backend.Entities;

public interface UniverseFactoryBase <T extends Universe> {
    T create(String name);
}
