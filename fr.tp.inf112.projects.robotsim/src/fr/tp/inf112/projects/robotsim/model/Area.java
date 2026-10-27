package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Area extends Component {
	
	@JsonProperty("serialVersionUID")
	private static final long serialVersionUID = 5022214804847296168L;

	@JsonProperty("STYLE")
	private static final Style STYLE = new ComponentStyle( ComponentStyle.DEFAULT_DASH_PATTERN );
	
	@JsonProperty("machine")
	private Machine machine;
	
	public Area() {this(null,null,null);}
	
	public Area(final Room room,
				final RectangularShape shape,
				final String name) {
		super(room == null ? null : room.getFactory(), shape, name);
		
		if (room != null) { room.addArea(this);}
		
		machine = null;
	}
	
	public Machine getMachine() {
		return machine;
	}
	
	protected void setMachine( final Machine machine ) {
		this.machine = machine;
	}
	
	@Override
	public boolean canBeOverlayed(final PositionedShape shape) {
		return true;
	}

	@Override
	public String toString() {
		return super.toString() + " machine=" + machine + "]";
	}
	
	@Override
	public Style getStyle() {
		return STYLE;
	}
}
