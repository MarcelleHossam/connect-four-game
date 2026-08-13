package com.connectfour.model;

import java.io.Serializable;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private GamePiece piece;
    
    public Player(String name, GamePiece piece) {
        this.name = name;
        this.piece = piece;
    }
    
    public String getName() { return name; }
    public GamePiece getPiece() { return piece; }
    
    @Override
    public String toString() {
        return name + " (" + piece + ")";
    }
}