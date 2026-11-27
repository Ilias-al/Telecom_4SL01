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
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.robotsim.app.SimulatorApplication;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryModelChangedNotifier;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("")
public class Controller {
	
	private ArrayList<Factory> factories;
	private final int portNumber;

	private InetAddress netAddr;
	private final ObjectMapper objectMapper;
	
	public static final Logger LOGGER = Logger.getLogger(SimulatorApplication.class.getName());
	
	@Autowired
	private KafkaTemplate<String, Factory> simulationEventTemplate;
	
	public Controller(
					@Qualifier("MonMapperQuiMarchePas") ObjectMapper objectMapper,
					@Qualifier("monKafkaTemplate") KafkaTemplate<String, Factory> kafkaTemplate) {
		
		this.objectMapper = objectMapper;
		this.simulationEventTemplate = kafkaTemplate;
		
		LOGGER.warning(kafkaTemplate.getProducerFactory().toString());
		
		LOGGER.config(objectMapper.getClass().getName());
		this.portNumber = 8800;
		
		
		try {
			netAddr = InetAddress.getByName("127.0.0.1");
		} catch (UnknownHostException e) {
			LOGGER.severe(e.toString());
		}
		
		factories = new ArrayList<Factory>(0);
		LOGGER.config("Controller built");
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
		LOGGER.info("SpringBoot: getFactory of " + factoryId);
		Factory factory = getFactoryFromId(factoryId);
		
		if (factory != null) { return objectMapper.writeValueAsString(factory);}
		// ask the persistence server
		try {
			addNewFactory(factoryId);
			return objectMapper.writeValueAsString(getFactoryFromId(factoryId));
		} catch (IOException e) {
			LOGGER.severe(e.toString());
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
			LOGGER.warning("SpringBoot: unknow action : " + action);
		}
	}
	
	@PostMapping("/persistenceManager/{factoryId}")
	public void persistenceManagerPostRequest(@PathVariable String factoryId,@RequestBody String action) {
		if (action.equals("persist")) {
			persist(factoryId);
		}
		else {
			LOGGER.warning("SpringBoot: unknow action : " + action);
		}
	}
	
	private void startAnimation(String factoryId) {
		LOGGER.info("SpringBoot: startAnimation of " + factoryId);
		
		Factory factory = getFactoryFromId(factoryId);
		
		final FactoryModelChangedNotifier notifier = new
				KafkaFactoryModelChangeNotifier(factory, simulationEventTemplate);
				factory.setNotifier(notifier);
				
		factory.startSimulation();
	}
	
	public void stopAnimation(String factoryId) {
		LOGGER.info("SpringBoot: stopAnimation of " + factoryId);
		getFactoryFromId(factoryId).stopSimulation();
	}
	
	public void persist(String factoryId) {
		LOGGER.info("SpringBoot :Persist of " + factoryId);
		
		SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);
		
		try (Socket socket = new Socket();)
		{
			socket.connect(sockAddr);
			OutputStream outputStream = socket.getOutputStream();
	        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
	        
	        Factory persistedFactory = getFactoryFromId(factoryId);
	        if (persistedFactory == null) {
	        	LOGGER.warning("SpringBoot : Cannot persist an unknow factory");
	        }
	        else {
	        	objOutStream.writeObject((Object)persistedFactory);
	        }
	        
	        objOutStream.flush();
		}
		catch (IOException e)
		{
			LOGGER.severe(e.toString());
		}

        
	}
	
	
	private void addNewFactory(String factoryId) throws IOException {
		Factory newFactory = read(factoryId);
		
		if (newFactory != null) {	
			factories.add(newFactory);
		}
	}
	
	private Factory read(String factoryId) throws IOException {
		LOGGER.info("SpringBoot:read :" + factoryId);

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
			LOGGER.severe(e.toString());
			return null;
		} 
	}
	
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
			LOGGER.severe(e.toString());
			return null;
		}
	}
	
}
