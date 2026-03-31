package org.example.modele;

import java.util.ArrayList;

import org.example.agent.*;
import org.example.baseDeDonnee.BaseDeDonnee;
import org.example.comportement.*;
import org.example.serveur.ServeurEnvoi;
import org.example.serveur.ServeurReception;

public class PacmanGame extends Game {
    private Maze maze;
    private ArrayList<Pacman> list_pacman = new ArrayList<>();
    private ArrayList<Fantome> list_fantome = new ArrayList<>();
    private String filename;

    // Un DeplacementManuelPacman par joueur
    private ArrayList<DeplacementManuelPacman> deplacementManuelPacmans = new ArrayList<>();
    private ComportementAgent deplacementAleatoire;

    private int tempsInvincible, temps_pacman_invincible, score, nb_vie_pacman;
    private boolean ghostScare;
    private boolean pacmanManuel, fontomeManuel;
    private int choixPartie;

    private boolean scoreEnregistre = false; // pour enregistrer une seul fois

    public PacmanGame(int nb_tour_max, String filename){
        super(nb_tour_max);
        this.filename = filename;
        try {
            this.maze = new Maze(this.filename);
        } catch (Exception e) {
            e.printStackTrace();
        }

        deplacementAleatoire = new ComportementAleatoire();

        tempsInvincible = 90;
        temps_pacman_invincible = 0;
        score = 0;
        nb_vie_pacman = 2;
        ghostScare = false;
        choixPartie = 0;
        pacmanManuel = false;
        fontomeManuel = false;
    }

    public boolean isLegalMove(Agent agent, AgentAction agentAction) {
        PositionAgent positionAgent = agent.getPosition();
        int position_x = positionAgent.getX();
        int position_y = positionAgent.getY();

        switch (agentAction.getDirection()) {
            case Maze.NORTH: position_y--; break;
            case Maze.SOUTH: position_y++; break;
            case Maze.EAST:  position_x++; break;
            case Maze.WEST:  position_x--; break;
            case Maze.STOP:  break;
            default:         break;
        }
        return (!this.maze.isWall(position_x, position_y));
    }

    public void moveAgent(Agent agent, AgentAction agentAction) {
        if(this.isLegalMove(agent, agentAction)) {
            switch (agentAction.getDirection()) {
                case Maze.NORTH:
                    agent.getPosition().setY(agent.getPosition().getY()-1);
                    agent.getPosition().setDir(Maze.NORTH);
                    break;
                case Maze.SOUTH:
                    agent.getPosition().setY(agent.getPosition().getY()+1);
                    agent.getPosition().setDir(Maze.SOUTH);
                    break;
                case Maze.EAST:
                    agent.getPosition().setX(agent.getPosition().getX()+1);
                    agent.getPosition().setDir(Maze.EAST);
                    break;
                case Maze.WEST:
                    agent.getPosition().setX(agent.getPosition().getX()-1);
                    agent.getPosition().setDir(Maze.WEST);
                    break;
                case Maze.STOP: break;
                default:        break;
            }
        }
    }

    public void mortPacman() {
        for(int j = 0; j < list_fantome.size(); j++) {
            PositionAgent agent_fantome = list_fantome.get(j).getPosition();
            int x_f = agent_fantome.getX();
            int y_f = agent_fantome.getY();

            for(int i = 0; i < list_pacman.size(); i++) {
                PositionAgent agent_pacman = list_pacman.get(i).getPosition();
                int x_p = agent_pacman.getX();
                int y_p = agent_pacman.getY();

                if(x_p==x_f && y_p==y_f) {
                    list_pacman.remove(i);
                    this.maze.getPacman_start().remove(i);
                }
            }
        }
    }

    public void mortFantome() {
        for(int i = 0; i < list_pacman.size(); i++) {
            PositionAgent agent_pacman = list_pacman.get(i).getPosition();
            int x_p = agent_pacman.getX();
            int y_p = agent_pacman.getY();

            for(int j = 0; j < list_fantome.size(); j++) {
                PositionAgent agent_fantome = list_fantome.get(j).getPosition();
                int x_f = agent_fantome.getX();
                int y_f = agent_fantome.getY();

                if(x_p==x_f && y_p==y_f) {
                    list_fantome.remove(j);
                    this.maze.getGhosts_start().remove(j);
                    score += 10;
                }
            }
        }
    }

    public void choixPartie() {
        switch (choixPartie) {
            case 1:
                pacmanManuel = false;
                break;
            case 2:
                pacmanManuel = true;
                break;
            default:
                break;
        }
    }

    @Override
    public void initializeGame(){
        this.actualiser(filename);
        choixPartie();
        scoreEnregistre = false;
    }

    @Override
    public void takeTurn(){
        if(this.getCompteurTour() <= this.temps_pacman_invincible)
            this.mortFantome();
        else {
            this.temps_pacman_invincible = 0;
            this.ghostScare = false;
            this.mortPacman();
        }

        choixPartie();

        if(!list_pacman.isEmpty()) {
            for(int i = 0; i < list_pacman.size(); i++) {
                if(pacmanManuel) {
                    // Chaque pacman est contrôlé par son propre DeplacementManuelPacman
                    if(i < deplacementManuelPacmans.size()) {
                        deplacementManuelPacmans.get(i).getAction(list_pacman.get(i), this.maze);
                    }
                } else {
                    deplacementAleatoire.getAction(list_pacman.get(i), this.maze);
                }

                // Mange les pacgommes
                if(this.maze.isFood(
                        list_pacman.get(i).getPosition().getX(),
                        list_pacman.get(i).getPosition().getY())) {
                    this.maze.setFood(
                            list_pacman.get(i).getPosition().getX(),
                            list_pacman.get(i).getPosition().getY(), false);
                    score += 1;
                }

                // Mange les capsules
                if(this.maze.isCapsule(
                        list_pacman.get(i).getPosition().getX(),
                        list_pacman.get(i).getPosition().getY())) {
                    this.maze.setCapsule(
                            list_pacman.get(i).getPosition().getX(),
                            list_pacman.get(i).getPosition().getY(), false);
                    this.ghostScare = true;
                    this.temps_pacman_invincible = this.getCompteurTour() + tempsInvincible;
                }
            }
        } else {
            this.nb_vie_pacman -= 1;
        }

        if(!list_fantome.isEmpty()) {
            for(int i = 0; i < list_fantome.size(); i++) {
                if(deplacementAleatoire.getAction(list_fantome.get(i), this.maze))
                    System.out.print("");
            }
        }

        ServeurEnvoi.setMessage(this.donneesAuClient());
    }

    public boolean touteMangee() {
        for(int x = 0; x < maze.getSizeX(); x++) {
            for(int y = 0; y < maze.getSizeY(); y++) {
                if(maze.isFood(x, y)) return false;
            }
        }
        return true;
    }
    @Override
    public void gameOver(){
        // ✅ N'enregistrer qu'une seule fois
        if(scoreEnregistre) return;

        int scoreFinal = this.score;

        if(this.nb_vie_pacman == 0) {
            this.setCompteurTour(this.getNbTourMax());
            //BaseDeDonnee.enregistrerScore(Game.getIdentifiantUser(), scoreFinal);
            for(String pseudo : ServeurReception.getPseudosJoueurs()) {
                if(pseudo != null) {
                    BaseDeDonnee.enregistrerScoreParPseudo(pseudo, scoreFinal);
                }
            }
            scoreEnregistre = true;
        }
        else if(this.getCompteurTour() >= this.getNbTourMax()) {
            //BaseDeDonnee.enregistrerScore(Game.getIdentifiantUser(), scoreFinal);
            for(String pseudo : ServeurReception.getPseudosJoueurs()) {
                if(pseudo != null) {
                    BaseDeDonnee.enregistrerScoreParPseudo(pseudo, scoreFinal);
                }
            }
            scoreEnregistre = true;
        }
        else if(touteMangee()) {
            //BaseDeDonnee.enregistrerScore(Game.getIdentifiantUser(), scoreFinal);
            for(String pseudo : ServeurReception.getPseudosJoueurs()) {
                if(pseudo != null) {
                    BaseDeDonnee.enregistrerScoreParPseudo(pseudo, scoreFinal);
                }
            }
            scoreEnregistre = true;
        }
    }

    @Override
    public void actualiser(String file) {
        this.filename = file;
        try {
            this.maze = new Maze(filename);
            list_pacman.clear();
            list_fantome.clear();
            // ✅ Vider et recréer les déplacements manuels
            deplacementManuelPacmans.clear();

            for(int i = 0; i < this.maze.getInitNumberOfPacmans(); i++) {
                if(!this.maze.isWall(
                        maze.getPacman_start().get(i).getX(),
                        maze.getPacman_start().get(i).getY())) {
                    Pacman pacman_temp = new Pacman(maze.getPacman_start().get(i));
                    list_pacman.add(pacman_temp);
                    // ✅ Un DeplacementManuelPacman par joueur avec son index
                    deplacementManuelPacmans.add(new DeplacementManuelPacman(i));
                }
            }

            for(int i = 0; i < this.maze.getInitNumberOfGhosts(); i++) {
                if(!this.maze.isWall(
                        maze.getGhosts_start().get(i).getX(),
                        maze.getGhosts_start().get(i).getY())) {
                    Fantome fantome_temp = new Fantome(maze.getGhosts_start().get(i));
                    list_fantome.add(fantome_temp);
                }
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Maze getMaze(){ return this.maze; }

    @Override
    public void setMaze(Maze maze) { this.maze = maze; }

    @Override
    public ArrayList<Pacman> getListPacman(){ return this.list_pacman; }

    @Override
    public ArrayList<Fantome> getListFantome(){ return this.list_fantome; }

    @Override
    public int getScore() { return this.score; }

    @Override
    public int getViePacman() { return this.nb_vie_pacman; }

    @Override
    public boolean getGhostScare() { return this.ghostScare; }

    @Override
    public void choiceUser(int choice) { this.choixPartie = choice; }
}
