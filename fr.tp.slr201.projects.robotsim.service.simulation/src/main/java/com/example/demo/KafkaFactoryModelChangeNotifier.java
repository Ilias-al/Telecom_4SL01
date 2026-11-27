package com.example.demo;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.robotsim.app.SimulatorApplication;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryModelChangedNotifier;

public class KafkaFactoryModelChangeNotifier implements FactoryModelChangedNotifier {
	
	private Factory factoryModel;
	
	private KafkaTemplate<String, Factory> simulationEventTemplate;
	
	public static final Logger LOGGER = Logger.getLogger(SimulatorApplication.class.getName());
	
	public KafkaFactoryModelChangeNotifier(Factory factoryModel,
			KafkaTemplate<String, Factory> simulationEventTemplate)
	{
		super();
		this.factoryModel = factoryModel;
		this.simulationEventTemplate = simulationEventTemplate;
		
		TopicBuilder.name("simulation-" + this.factoryModel.getId()).build();
	}
	
	
		
	@Override
	public void notifyObservers() {
		
		try
		{
			final Message<Factory> factoryMessage =
				MessageBuilder.withPayload(factoryModel)
				.setHeader(KafkaHeaders.TOPIC, "simulation-" + factoryModel.getId())
				.build();
			
			final CompletableFuture<SendResult<String, Factory>> sendResult =
				simulationEventTemplate.send(factoryMessage);
			sendResult.whenComplete((result, ex) -> {
				if (ex != null) {
					throw new RuntimeException(ex);
				}
			});
		}
		catch (RuntimeException e)
		{
			LOGGER.severe(e.toString());
			e.printStackTrace();
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
		
	}

	@Override
	public boolean addObserver(Observer observer) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean removeObserver(Observer observer) {
		// TODO Auto-generated method stub
		return false;
	}
	
	

}