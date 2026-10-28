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

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.tp.inf112.projects.robotsim.model.Factory;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/simulation")
public class Controller {
	
	private ArrayList<Factory> factories;
	private final int portNumber;
	
	private final String idPrefix = "./ServerFileSystem/"; // à supprimer
	
	private final ObjectMapper objectMapper;
	
	public Controller(@Qualifier("monMapperQuiAInteretAMarcher") ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
		System.out.println(objectMapper.getClass().getName());
		this.portNumber = 8800;
		
		factories = new ArrayList<Factory>(0);
		System.out.println("Controller built");
	}
	
	private final Factory getFactoryFromId(String factoryId)
	{
		for (Factory factory : factories) {
			System.out.println(factory.getId());
			if (factory.getId().equals(idPrefix + factoryId)) {
				System.out.println("ouiouioiuio");
				return factory;
			}
		}
		System.out.println("nonononno");
		return null;
	}
	
	// Returns a canvas currently simulated
	@GetMapping("/{factoryId}")
	public final String clientGet(@PathVariable String factoryId) {
		System.out.println("SpringBoot: getFactory of " + factoryId);
		Factory factory = getFactoryFromId(factoryId);
		
		if (factory != null) { return objectMapper.writeValueAsString(factory);}
		// ask the persistence server
		try {
			addNewFactory(factoryId);
			return objectMapper.writeValueAsString(getFactoryFromId(factoryId));
		} catch (IOException e) {
			System.out.println(e);
		}
		
		return null;
	}
	
	@PostMapping("/{factoryId}/startAnimation")
	public void startAnimation(@PathVariable String factoryId) {
		System.out.println("SpringBoot: startAnimation of " + factoryId);
		getFactoryFromId(factoryId).startSimulation();
	}
	
	@PostMapping("/{factoryId}/stopAnimation")
	public void stopAnimation(@PathVariable String factoryId) {
		System.out.println("SpringBoot: stopAnimation of " + factoryId);
		getFactoryFromId(factoryId).stopSimulation();
	}
	
	// Finds in the server the canvas, and starts the simulation
	public Boolean startSimulationOf(String factoryId) {
		System.out.println("Call to startSimulationOf");
		
		Factory factory = getFactoryFromId(factoryId);
		if (factory == null) { return false;}
		
		factory.startSimulation();
		
		System.out.println("SpringBoot: Simulation of :" + factoryId + "started");
		return true;
	}	
	
	// Stops the simulation
	public void stopSimulationOf(String factoryId) {
		System.out.println("Call to stopSimulationOf");
		
		Factory factory = getFactoryFromId(factoryId);
		if (factory == null) { return;}
		
		factory.stopSimulation();
		
		System.out.println("SpringBoot: Simulation of :" + factoryId + "stopped");
	}
	
	
	private void addNewFactory(String factoryId) throws IOException {
		Factory newFactory = read(factoryId);
		
		System.out.println(newFactory);
		if (newFactory != null) {	
			factories.add(newFactory);
		}
	}
	
	private Factory read(String factoryId) throws IOException {
		System.out.println("SpringBoot :read :" + factoryId);
		InetAddress netAddr = InetAddress.getByName("127.0.0.1");

        SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        objOutStream.writeObject(idPrefix + factoryId); // send request to server
        
        objOutStream.flush();
        
        // read answer from server (must be factory object)
        System.out.println("SpringBoot : reading response from persistence server");
        try {
        	
	        final InputStream inputStream = socket.getInputStream();
	        final InputStream bufInputStream = new BufferedInputStream(inputStream);
	        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
        
			Object objectRead = objectInputStream.readObject();
			objectInputStream.close();
			System.out.println("SpringBoot : reponse from persistence server read");
			
			return (Factory) objectRead;
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		}
       
	}
	
}
