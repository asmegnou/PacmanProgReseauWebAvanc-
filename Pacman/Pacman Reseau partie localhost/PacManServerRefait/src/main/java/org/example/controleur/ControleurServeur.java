package org.example.controleur;

import com.google.gson.Gson;
import org.example.modele.Game;

public class ControleurServeur implements ControleurGame {
    private Game game;
    private static int touchePacman;
    // ✅ Tableau de directions pour chaque pacman
    private static int[] toucheParPacman = new int[10];

    public ControleurServeur(Game game) {
        this.game = game;
    }

    public void init() { game.init(); }
    public void start() { game.start(); }
    public void step() { game.step(); }
    public void stop() { game.stop(); }
    public void nb_tour_sec(int nb) { game.nb_tour_sec(nb); }
    public void chargement(String filename) { game.actualiser(filename); }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public int getScore() { return game.getScore(); }

    public String maze() {
        Gson gson = new Gson();
        return gson.toJson(game.getMaze());
    }

    public static int getTouchePacman() { return touchePacman; }

    public static void setTouchePacman(int touchePacman) {
        ControleurServeur.touchePacman = touchePacman;
    }


    public static void setTouchePacmanIndex(int index, int touche) {
        if (index >= 0 && index < toucheParPacman.length) {
            toucheParPacman[index] = touche;
            touchePacman = touche; // compatibilité ancienne
        }
    }


    public static int getTouchePacmanIndex(int index) {
        if (index >= 0 && index < toucheParPacman.length) {
            return toucheParPacman[index];
        }
        return 0;
    }
}