package client;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.view.CanvasViewer;
import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.app.SimulatorApplication;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

// Main application for the clients
public class ClientApplication {

	public static final Logger LOGGER = Logger.getLogger(SimulatorApplication.class.getName());
	
	public static void main(String[] args) {
		
		try {
			
			PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
					.allowIfSubType(PositionedShape.class.getPackageName())
					.allowIfSubType(Component.class.getPackageName())
					.allowIfSubType(BasicVertex.class.getPackageName())
					.allowIfSubType(ArrayList.class.getName())
					.allowIfSubType(LinkedHashSet.class.getName())
					.build();
			
			ObjectMapper objectMapper = JsonMapper.builder()
				    .activateDefaultTyping(typeValidator, DefaultTyping.NON_FINAL)
				    .build();	
			
			
			final RemoteFileCanvasChooserClient canvasChooser = new RemoteFileCanvasChooserClient(objectMapper,"factory", "Puck Factory");
			final RemotePersistenceManagerClient persistenceManager = new RemotePersistenceManagerClient(objectMapper, canvasChooser);
			final RemoteSimulatorController client = new RemoteSimulatorController(objectMapper,persistenceManager);
			
			LOGGER.info("Client ready");
			
			final CanvasViewer factoryViewer = new CanvasViewer(client);
			client.addViewer(factoryViewer);
			
			while (true) {
				client.updateViewer();
				Thread.sleep(1000);
			}
			
			
			
			
			
		} catch (URISyntaxException | IOException | InterruptedException e) {
			LOGGER.severe(e.toString());
		}
		
	}
	
}
