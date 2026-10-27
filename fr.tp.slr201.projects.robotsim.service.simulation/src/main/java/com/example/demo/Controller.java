package com.example.demo;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.ArrayList;

import fr.tp.inf112.projects.robotsim.model.Factory;

public class Controller {
	
	private ArrayList<Factory> modelSimulatedList;
	private final int portNumber;
	
	public Controller(int portNumber) {
		this.portNumber = portNumber;
		modelSimulatedList = new ArrayList<Factory>(0);
		System.out.println("Controller built");
	}
	
	// Returns a canvas currently simulated
	public final Factory getFactoryModel(String factoryId) {
		System.out.println("Call to getFactoryModel");
		
		for (Factory factory : modelSimulatedList) {
			if (factory.getId().equals(factoryId)) {
				System.out.println("Factory found");
				return factory;
			}
		}
		
		System.out.println("Factory not found");
		return null;
	}
	
	// Finds in the server the canvas, and starts the simulation
	public Boolean startSimulationOf(String factoryId) {
		System.out.println("Call to startSimulationOf");
		
		try {

			Factory factory = read(factoryId);
			factory.startSimulation();
			modelSimulatedList.add(factory);
			System.out.println("Simulation of a factory started");
			
		} catch(IOException e) {
			System.out.println(e);
			return false;
		}
		return true;
	}	
	
	// Stops the simulation
	public void stopSimulationOf(String factoryId) {
		System.out.println("Call to stopSimulationOf");
		
		Factory factory = getFactoryModel(factoryId);
		factory.stopSimulation();
		modelSimulatedList.remove(factory);
		
		System.out.println("Factory removed");
	}
	
	
	
	
	private Factory read(String factoryId) throws IOException {
		System.out.println("SpringClient :read");
		InetAddress netAddr = InetAddress.getByName("127.0.0.0");

        SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        objOutStream.writeObject(factoryId); // send request to server
        
        objOutStream.flush();
        
        // read answer from server (must be factory object)
        
        try {
        	
	        final InputStream inputStream = socket.getInputStream();
	        final InputStream bufInputStream = new BufferedInputStream(inputStream);
	        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
        
			Object objectRead = objectInputStream.readObject();
			objectInputStream.close();
			
			return (Factory) objectRead;
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		}
       
	}
	
}
