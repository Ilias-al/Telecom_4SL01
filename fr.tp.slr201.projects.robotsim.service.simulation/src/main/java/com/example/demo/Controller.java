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
import java.net.UnknownHostException;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.robotsim.model.Factory;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("")
public class Controller {
	
	private ArrayList<Factory> factories;
	private final int portNumber;

	private InetAddress netAddr;
	private final ObjectMapper objectMapper;
	
	public Controller(@Qualifier("MonMapperQuiMarchePas") ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
		System.out.println(objectMapper.getClass().getName());
		this.portNumber = 8800;
		
		
		try {
			netAddr = InetAddress.getByName("127.0.0.1");
		} catch (UnknownHostException e) {
			System.out.println(e);
		}
		
		factories = new ArrayList<Factory>(0);
		System.out.println("Controller built");
	}
	
	private Factory getFactoryFromId(String factoryId)
	{
		for (Factory factory : factories) {
			if (factory.getId().equals(factoryId)) {
				return factory;
			}
		}
		return null;
	}
	
	// Returns a canvas currently simulated
	//@GetMapping("/simulation/{factoryId}")
	@GetMapping("/persistenceManager/{factoryId}")
	public final String clientGetSimulation(@PathVariable String factoryId) {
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

	
	
	
	
	
	
	
	@PostMapping("/simulation/{factoryId}")
	public void postRequest(@PathVariable String factoryId,@RequestBody String action) {
		if (action.equals("startAnimation")) {
			startAnimation(factoryId);
		}
		else if (action.equals("stopAnimation")) {
			stopAnimation(factoryId);
		}
		else {
			System.out.println("SpringBoot: Error unknow action : " + action);
		}
	}
	
	@PostMapping("/persistenceManager/{factoryId}")
	public void persistenceManagerPostRequest(@PathVariable String factoryId,@RequestBody String action) {
		if (action.equals("persist")) {
			persist(factoryId);
		}
		else {
			System.out.println("SpringBoot: Error unknow action : " + action);
		}
	}
	
	private void startAnimation(String factoryId) {
		System.out.println("SpringBoot: startAnimation of " + factoryId);
		getFactoryFromId(factoryId).startSimulation();
	}
	
	public void stopAnimation(String factoryId) {
		System.out.println("SpringBoot: stopAnimation of " + factoryId);
		getFactoryFromId(factoryId).stopSimulation();
	}
	
	public void persist(String factoryId) {
		System.out.println("SpringBoot :Persist of " + factoryId);
		
		SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);
		
		try (Socket socket = new Socket();)
		{
			socket.connect(sockAddr);
			OutputStream outputStream = socket.getOutputStream();
	        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
	        
	        Factory persistedFactory = getFactoryFromId(factoryId);
	        if (persistedFactory == null) {
	        	System.out.println("SpringBoot : Cannot persist an unknow factory");
	        }
	        else {
	        	objOutStream.writeObject((Object)persistedFactory);
	        }
	        
	        objOutStream.flush();
		}
		catch (IOException e)
		{
			System.out.println(e);
		}

        
	}
	
	/*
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
	*/
	
	
	private void addNewFactory(String factoryId) throws IOException {
		Factory newFactory = read(factoryId);
		
		if (newFactory != null) {	
			factories.add(newFactory);
		}
	}
	
	private Factory read(String factoryId) throws IOException {
		System.out.println("SpringBoot:read :" + factoryId);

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
			socket.close();
			
			return (Factory) objectRead;
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		} 
	}
	/*
	@GetMapping("/persistenceManager/{factoryId}")
	public final String clientGetPersistenceManager(@PathVariable String factoryId)
	throws IOException {
		System.out.println("SpringBoot :clientGetPersistenceManager");
        SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        objOutStream.writeObject(factoryId); // send request to server
        
        objOutStream.flush();
        
        System.out.println("SpringBoot : commandSent");
        
        // read answer from server (must be factory object)
        
        try {
        	
	        final InputStream inputStream = socket.getInputStream();
	        final InputStream bufInputStream = new BufferedInputStream(inputStream);
	        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
        
			Object objectRead = objectInputStream.readObject();
			objectInputStream.close();
			
			return objectMapper.writeValueAsString(objectRead);
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		}
	}
	*/
	
	@GetMapping("/canvasChooser")
	public final String clientGetCanvasChooser() throws IOException {
		// ask server's files
        SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        String request = "requestFiles";
        
        objOutStream.writeObject(request); // send request to server
        
        objOutStream.flush();
        
        // read answer from server
        try {
        	
	        final InputStream inputStream = socket.getInputStream();
	        final InputStream bufInputStream = new BufferedInputStream(inputStream);
	        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
        
	        String[] subFiles = (String[]) objectInputStream.readObject();
	        
			
			objectInputStream.close();
			socket.close();
			ArrayList<String> result = new ArrayList<String>();
			for (String s : subFiles) {
				result.add(s);
			}
			return objectMapper.writeValueAsString(result);
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		}
	}
	
}
