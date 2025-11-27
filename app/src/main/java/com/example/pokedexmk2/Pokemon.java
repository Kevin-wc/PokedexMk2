package com.example.pokedexmk2;


public class Pokemon {

    public String name;
    public int id;
    public int height;
    public int weight;
    public int baseXP;
    public String spriteURL;
    public String ability;
    public String move;

    public Pokemon(String name, int id, int height, int weight,
                   int baseXP, String spriteURL, String ability, String move) {

        this.name = name;
        this.id = id;
        this.height = height;
        this.weight = weight;
        this.baseXP = baseXP;
        this.spriteURL = spriteURL;
        this.ability = ability;
        this.move = move;
    }
}
