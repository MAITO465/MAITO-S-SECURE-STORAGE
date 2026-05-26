package com.maito.securestorage.models;

public class SecureUser {
    public final String id;
    public final String pseudo;
    public final int securityLevel;

    public SecureUser(String id, String pseudo, int securityLevel) {
        this.id = id;
        this.pseudo = pseudo;
        this.securityLevel = securityLevel;
    }
}
