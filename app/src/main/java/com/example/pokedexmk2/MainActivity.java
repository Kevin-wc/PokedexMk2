package com.example.pokedexmk2;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.widget.*;

import com.squareup.picasso.Picasso;

import org.json.JSONObject;
import org.json.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    // UI
    EditText inputET;
    Button addBtn;
    ListView listView;

    TextView nameTV, idTV, heightTV, weightTV, xpTV, abilityTV, moveTV;
    ImageView pokemonImage;

    ArrayList<String> watchlist = new ArrayList<>();
    ArrayAdapter<String> adapter;
    // list of invalid characters provided by the instructions
    String invalidChars = "%&*(@)!;:<>[";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        StrictMode.setThreadPolicy(
                new StrictMode.ThreadPolicy.Builder().permitAll().build()
        );

        //bind UI elements
        inputET = findViewById(R.id.input);
        addBtn = findViewById(R.id.addB);
        listView = findViewById(R.id.listView);

        nameTV = findViewById(R.id.nameTV);
        idTV = findViewById(R.id.idTV);
        heightTV = findViewById(R.id.heightTV);
        weightTV = findViewById(R.id.weightTV);
        xpTV = findViewById(R.id.xpTV);
        abilityTV = findViewById(R.id.abilityTV);
        moveTV = findViewById(R.id.moveTV);
        pokemonImage = findViewById(R.id.pokemonImage);
        // Adapter for the watchlist listview
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                watchlist);
        listView.setAdapter(adapter);


        addBtn.setOnClickListener(v -> searchPokemon());
        // If user clicks Pokemon in the list, it shows the info related to that pokemon
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String entry = watchlist.get(position);
            String pokeId = entry.split(":")[0];
            fetchPokemon(pokeId);
        });
    }

    private void searchPokemon() {
        String value = inputET.getText().toString().trim().toLowerCase();
        inputET.setText("");
        // Must validate the pokemon
        if (!validateInput(value)) {
            Toast.makeText(this, "Invalid Pokémon", Toast.LENGTH_SHORT).show();
            return;
        }

        fetchPokemon(value);
    }
    // Checks for corrent validation. It must not be empty, have invalid characters. If numeric,
    // it must be within the valid range
    private boolean validateInput(String text) {
        if (text.isEmpty()) return false;

        // Restricts invalid charaters by comparing to the char array from the invalid chars.
        for (char c : invalidChars.toCharArray()) {
            if (text.contains(String.valueOf(c))) return false;
        }

        // If the user uses a number, make sure it is within limits.
        if (text.matches("\\d+")) {
            int num = Integer.parseInt(text);
            if (num < 1 || num > 1010) return false;
        }

        return true;
    }


    // Request the information from PokeAPI. Parses JSON and updates the UI accordingly
    private void fetchPokemon(String nameOrId) {

        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + nameOrId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.connect();

            // API returns non-200 if the pokemon doesn exist
            if (conn.getResponseCode() != 200) {
                Toast.makeText(this, "Invalid Pokémon", Toast.LENGTH_LONG).show();
                return;
            }

            // Read JSON
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );
            StringBuilder json = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                json.append(line);
            }

            br.close();
            conn.disconnect();

            JSONObject obj = new JSONObject(json.toString());


            String name = obj.getString("name");
            int id = obj.getInt("id");
            int height = obj.getInt("height");
            int weight = obj.getInt("weight");
            int baseXP = obj.getInt("base_experience");

            String spriteURL = obj.getJSONObject("sprites")
                    .getString("front_default");

            String ability = obj.getJSONArray("abilities")
                    .getJSONObject(0)
                    .getJSONObject("ability")
                    .getString("name");

            String move = obj.getJSONArray("moves")
                    .getJSONObject(0)
                    .getJSONObject("move")
                    .getString("name");

            // Create a pokemon object to store data and then add it to watchlist
            Pokemon p = new Pokemon(name, id, height, weight, baseXP,
                    spriteURL, ability, move);

            updateUI(p);


            String entry = id + ": " + name;
            if (!watchlist.contains(entry)) {
                watchlist.add(entry);
                adapter.notifyDataSetChanged();
            }

        } catch (Exception e) {
            Log.e("PokeError", "Failed to load Pokémon", e);
            Toast.makeText(this, "Error loading Pokémon", Toast.LENGTH_SHORT).show();
        }
    }

    //update all UI.
    private void updateUI(Pokemon p) {

        nameTV.setText(p.name.toUpperCase());
        idTV.setText(String.valueOf(p.id));
        heightTV.setText(String.valueOf(p.height));
        weightTV.setText(String.valueOf(p.weight));
        xpTV.setText(String.valueOf(p.baseXP));
        abilityTV.setText(p.ability);
        moveTV.setText(p.move);

        //Loads the pokemon sprite using Picasso
        Picasso.get().load(p.spriteURL).into(pokemonImage);
    }
}
