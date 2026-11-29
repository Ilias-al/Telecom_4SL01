package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.locks.Lock;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.canvas.model.impl.RGBColor;
import fr.tp.inf112.projects.robotsim.model.motion.Motion;
import fr.tp.inf112.projects.robotsim.model.path.FactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.path.GraphLocks;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Robot extends Component {
	
	@JsonProperty("serialVersionUID")
	private static final long serialVersionUID = -1218857231970296747L;

	@JsonProperty("STYLE")
	private static final Style STYLE = new ComponentStyle(RGBColor.GREEN, RGBColor.BLACK, 3.0f, null);

	@JsonProperty("BLOCKED_STYLE ")
	private static final Style BLOCKED_STYLE = new ComponentStyle(RGBColor.RED, RGBColor.BLACK, 3.0f, new float[]{4.0f});

	@JsonProperty("battery")
	private final Battery battery;
	
	@JsonProperty("speed")
	private int speed;
	
	@JsonProperty("targetComponents")
	private List<Component> targetComponents;
	
	@JsonIgnore
	private transient Iterator<Component> targetComponentsIterator;
	
	@JsonProperty("currTargetComponent")
	private Component currTargetComponent;
	
	@JsonIgnore
	private transient Iterator<Position> currentPathPositionsIter;
	
	@JsonIgnore
	private transient boolean blocked;
	
	@JsonProperty("blockedTargetPosition")
	private Position blockedTargetPosition;
	
	@JsonIgnore
	private FactoryPathFinder pathFinder;
	
	@JsonProperty("graphLocks")
	private GraphLocks graphLocks;
	
	public Robot() { this(null,null,null,null,null,"null");}
	
	public Robot(final Factory factory,
				 final FactoryPathFinder pathFinder,
				 final GraphLocks graphLocks,
				 final CircularShape shape,
				 final Battery battery,
				 final String name ) {
		super(factory, shape, name);
		
		this.pathFinder = pathFinder;
		
		this.graphLocks = graphLocks;
		
		this.battery = battery;
		
		targetComponents = new ArrayList<>();
		currTargetComponent = null;
		currentPathPositionsIter = null;
		speed = 5;
		blocked = false;
		blockedTargetPosition = null;
		
	}

	@Override
	public String toString() {
		return super.toString() + " battery=" + battery + "]";
	}

	protected int getSpeed() {
		return speed;
	}

	protected void setSpeed(final int speed) {
		this.speed = speed;
	}
	
	public Position getBlockedTargetPosition() {
		return blockedTargetPosition;
	}
	
	private List<Component> getTargetComponents() {
		if (targetComponents == null) {
			targetComponents = new ArrayList<>();
		}
		
		return targetComponents;
	}
	
	public boolean addTargetComponent(final Component targetComponent) {
		return getTargetComponents().add(targetComponent);
	}
	
	public boolean removeTargetComponent(final Component targetComponent) {
		return getTargetComponents().remove(targetComponent);
	}
	
	@JsonIgnore
	@Override
	public boolean isMobile() {
		return true;
	}

	@Override
	public boolean behave() {
		
		if (getTargetComponents().isEmpty()) {
			return false;
		}
		
		if (currTargetComponent == null || hasReachedCurrentTarget()) {
			currTargetComponent = nextTargetComponentToVisit();
			
			computePathToCurrentTargetComponent();
		}

		return moveToNextPathPosition() != 0;	
	}
		
	private Component nextTargetComponentToVisit() {
		if (targetComponentsIterator == null || !targetComponentsIterator.hasNext()) {
			targetComponentsIterator = getTargetComponents().iterator();
		}
		
		return targetComponentsIterator.hasNext() ? targetComponentsIterator.next() : null;
	}
	
	private Position findFreeNeighbouringPosition() {
		
		int pathResolution = getFactory().getPathResolution();
		
		int x = getPosition().getxCoordinate();
		int y = getPosition().getyCoordinate();
		
		
		// tries to find the first free position around the 4 surronding cases (in random order)
		
		ArrayList<Position> surrondingPositions = new ArrayList<Position>();
		surrondingPositions.add(new Position(x,					y - pathResolution));
		surrondingPositions.add(new Position(x,					y + pathResolution));
		surrondingPositions.add(new Position(x + pathResolution,y				  ));
		surrondingPositions.add(new Position(x - pathResolution,y				  ));
		Collections.shuffle(surrondingPositions);
		
		for (Position position : surrondingPositions)
		{
			
			// If a robot is on this position we skip it
			if (getFactory().getMobileComponentAt(position,this) instanceof Robot)  {
				continue;
			}
						
			// Compute a path to this newPosition
			// (We need a component at this position for the computation)
			Component dummyComponent = new Puck(null,
								new CircularShape(position.getxCoordinate(),position.getyCoordinate(),1),
								"dummy Component");
			
			final List<Position> newPath = pathFinder.findPath(this, dummyComponent);
			
			LOGGER.fine(getName() + " found new path of size : " + newPath.size());
			
			// If no paths found, or the path is too long(e.g. go through a wall) we skip this position
			if (newPath == null || newPath.size() == 0 || newPath.size() > 2) {
				continue;
			}
			
			// Position found
			return position;
		}
		
		return null;
	}
	
	private int moveToNextPathPosition() {
		final Motion motion = computeMotion();
		
		int displacement = motion == null ? 0 : moveToTarget(motion);
		
		if (displacement != 0) {
			blocked = false;
			notifyObservers();
		}
		else if (isLivelyLocked()) {
			final Position freeNeighbouringPosition = findFreeNeighbouringPosition();
			if (freeNeighbouringPosition != null) {
				blocked = false;
				blockedTargetPosition = freeNeighbouringPosition;
				displacement = moveToNextPathPosition();
				computePathToCurrentTargetComponent();
			}
			
		}
		
		return displacement;
			
	}
	

	private int moveToTarget(Motion motion) {
		Position nextPosition = motion.getTargetPosition();
		Position currentPosition = getPosition();
			
		Lock nextLock = graphLocks.getLock(nextPosition);
		Lock currentLock = graphLocks.getLock(currentPosition);
		// Locks the next position
		nextLock.lock();
		// Frees the old position if locked
		try {
			currentLock.unlock();
		}
		catch(IllegalMonitorStateException e) {
			// don't care if we unlock an already unlocked lock
		}
		
		return motion.moveToTarget();
	}
	
	@JsonIgnore
	@Override
	public Position getPosition() {
		return super.getPosition();
	}
	
	private void computePathToCurrentTargetComponent() {
		final List<Position> currentPathPositions = pathFinder.findPath(this, currTargetComponent);
		currentPathPositionsIter = currentPathPositions.iterator();
	}
	
	private Motion computeMotion() {
		if (currentPathPositionsIter == null) {
			computePathToCurrentTargetComponent();
		}
		if (!currentPathPositionsIter.hasNext()) {
			// There is no free path to the target
			blocked = true;
			
			return null;
		}
		
		
		final Position targetPosition = getTargetPosition();
		final PositionedShape shape = new RectangularShape(targetPosition.getxCoordinate(),
														   targetPosition.getyCoordinate(),
				   										   2,
				   										   2);
		
		// If there is another robot, memorize the blocked target position for the next run
		if (getFactory().hasMobileComponentAt(shape, this)) {
			this.blockedTargetPosition = targetPosition;
			blocked = true;
			
			return null;
		}

		// Reset the memorized position
		this.blockedTargetPosition = null;
			
		return new Motion(getPosition(), targetPosition);
	}
	
	@JsonIgnore
	private Position getTargetPosition() {
		if (currentPathPositionsIter == null) {
			computePathToCurrentTargetComponent();
		}
		// If a target position was memorized, it means that the robot was blocked during the last iteration 
		// so it waited for another robot to pass. Now it can move to this position
		return this.blockedTargetPosition == null ? currentPathPositionsIter.next() : this.blockedTargetPosition;
	}
	
	@JsonIgnore
	public boolean isLivelyLocked() {
	    if (blockedTargetPosition == null) {
	        return false;
	    }
			
	    final Component otherComponent = getFactory().getMobileComponentAt(blockedTargetPosition,     
	                                                                   this);

	    if (otherComponent instanceof Robot)  {
	    	blocked = true;
	    	return true;
	    }
	    
	    return false;
	}

	@JsonIgnore
	private boolean hasReachedCurrentTarget() {
		return getPositionedShape().overlays(currTargetComponent.getPositionedShape());
	}
	
	@Override
	public boolean canBeOverlayed(final PositionedShape shape) {
		return true;
	}
	
	@JsonIgnore
	@Override
	public Style getStyle() {
		return blocked ? BLOCKED_STYLE : STYLE;
	}
}
