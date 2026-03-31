package org.example.comportement;

import org.example.agent.Agent;
import org.example.agent.PositionAgent;
import org.example.controleur.ControleurServeur;
import org.example.modele.Maze;

public class DeplacementManuelPacman extends ComportementAgent {

    // ✅ Index du joueur qui contrôle ce pacman
    private int indexJoueur;

    public DeplacementManuelPacman(int indexJoueur) {
        this.indexJoueur = indexJoueur;
    }

    // ✅ Constructeur par défaut pour compatibilité
    public DeplacementManuelPacman() {
        this.indexJoueur = 0;
    }

    @Override
    public boolean getAction(Agent agent, Maze maze) {
        // ✅ Lit la direction du BON joueur
        int direction = ControleurServeur.getTouchePacmanIndex(indexJoueur);

        PositionAgent positionAgent = agent.getPosition();
        int position_x = positionAgent.getX();
        int position_y = positionAgent.getY();

        switch(direction) {
            case Maze.NORTH: position_y--; break;
            case Maze.SOUTH: position_y++; break;
            case Maze.EAST:  position_x++; break;
            case Maze.WEST:  position_x--; break;
            default: break;
        }

        if(!maze.isWall(position_x, position_y)) {
            switch (direction){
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
                default: break;
            }
            return true;
        }
        return false;
    }
}