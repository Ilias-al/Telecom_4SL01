package fr.tp.inf112.projects.robotsim.model.path;

import java.util.ArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import fr.tp.inf112.projects.robotsim.model.Position;

// Stores a lock for each graph node.
// Used for robots synchronization
// TODO serializable ??
public class GraphLocks {
	
	private ArrayList<ArrayList<Lock>> lockMatrix;
	
	private final int dimensionX,dimensionY,resolution;
	
	public GraphLocks(int dimensionX, int dimensionY,int resolution) {
		
		this.dimensionX = dimensionX;
		this.dimensionY = dimensionY;
		this.resolution = resolution;
	
		// init the lock Matrix
		lockMatrix = new ArrayList<ArrayList<Lock>>();
		for (int y =0; y < dimensionY;y++)
		{
			lockMatrix.add(new ArrayList<Lock>());
			
			for (int x = 0; x < dimensionX;x++)
			{
				lockMatrix.get(y).add(new ReentrantLock());
			}
		}
		
	}
	
	
	public Lock getLock(Position position)
	{
		int graphX = position.getxCoordinate() / resolution;
		int graphY = position.getyCoordinate() / resolution;
		return lockMatrix.get(graphY).get(graphX);
	}
}

