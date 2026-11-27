package fr.tp.inf112.projects.robotsim.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.tp.inf112.projects.canvas.controller.Observer;

public class FactoryModelChangedNotifierClass implements FactoryModelChangedNotifier, Serializable{

	@JsonProperty("serialVersionUID")
	private static final long serialVersionUID = 5591913523606668393L;
	
	@JsonIgnore
	private transient List<Observer> observers;
	
	public FactoryModelChangedNotifierClass()
	{
		super();
		observers = null;
	}
	
	@JsonIgnore
	public List<Observer> getObservers() {
		if (observers == null) {
			observers = new ArrayList<>();
		}
		
		return observers;
	}
	
	@Override
	public void notifyObservers() {
		for (final Observer observer : getObservers()) {
			observer.modelChanged();
		}
		
	}

	@Override
	public boolean addObserver(Observer observer) {
		return getObservers().add(observer);
	}

	@Override
	public boolean removeObserver(Observer observer) {
		return getObservers().remove(observer);
	}


}
