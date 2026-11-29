package fr.tp.inf112.projects.robotsim.model.path;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.tp.inf112.projects.robotsim.model.Position;

// Stores a lock for each graph node.
// Shared among all robots
// Assures that no robot are at same place
public class GraphLocks implements Serializable{
	
	@JsonProperty("serialVersionUID")
	private static final long serialVersionUID = 7768754867835584352L;

	@JsonIgnore
	private transient ArrayList<ArrayList<Lock>> lockMatrix;
	
	@JsonProperty("dimensionX")
	private final int dimensionX;
	
	@JsonProperty("dimensionY")
	private final int dimensionY;
	
	@JsonProperty("resolution")
	private final int resolution;
	
	public GraphLocks() { super();dimensionX = 0;dimensionY = 0;resolution = 0;}
	
	public GraphLocks(int dimensionX, int dimensionY,int resolution) {
		
		super();
		this.dimensionX = dimensionX;
		this.dimensionY = dimensionY;
		this.resolution = resolution;
	
		initLocks();
		
	}
	
	
	public Lock getLock(Position position)
	{
		if (lockMatrix == null)
		{
			initLocks();
		}
		int graphX = position.getxCoordinate() / resolution;
		int graphY = position.getyCoordinate() / resolution;
		return lockMatrix.get(graphY).get(graphX);
	}
	
	// init the lock Matrix
	private void initLocks()
	{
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
}

