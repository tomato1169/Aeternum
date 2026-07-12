package aeternum.players;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import lombok.Data;

@Data
public class statsPlayer
{
    private int agility = 0;
    private int intelligence = 0;
    private int strength = 0;
    private int luck = 0;


    private String toJson() {
        return new Gson().toJson(this);
    }

    double getLuckMultiplier() {
        int luck = this.luck;
        if (luck <= 10) return 1.0 + luck * 0.025;
        if (luck <= 20) return 1.25 + (luck - 10) * 0.02;
        if (luck <= 40) return 1.45 + (luck - 20) * 0.015;
        if (luck <= 80) return 1.75 + (luck - 40) * 0.01;
        return 2.15 + (luck - 80) * 0.005;
    }

    private void addStrength(){
        this.strength++;
    }
    private void addAgility(){
        this.agility++;
    }
    private void addIntelligence(){
        this.intelligence++;
    }
    private void addLuck(){
        this.luck++;
    }

    public static statsPlayer fromJson(String json) {
        try {
            return new Gson().fromJson(json, statsPlayer.class);
        } catch (JsonSyntaxException e) {

            return new statsPlayer();
        }
    }

}
