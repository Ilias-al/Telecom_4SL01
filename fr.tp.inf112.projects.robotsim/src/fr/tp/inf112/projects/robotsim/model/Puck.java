package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;

public class Puck extends Component {

	@JsonProperty("serialVersionUID")
	private static final long serialVersionUID = -2194778403928041427L;

	public Puck() {this(null,null,null);}
	
	public Puck(final Factory factory,
				final CircularShape shape,
				final String name) {
		super(factory, shape, name);
	}

	@Override
	public String toString() {
		return super.toString() + "]";
	}
}
