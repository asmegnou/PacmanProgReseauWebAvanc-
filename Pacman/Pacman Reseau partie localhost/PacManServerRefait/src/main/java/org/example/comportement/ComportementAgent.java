package org.example.comportement;

import org.example.agent.Agent;
import org.example.modele.Maze;

public abstract class ComportementAgent {
    public abstract boolean getAction(Agent agent,Maze maze);
}
