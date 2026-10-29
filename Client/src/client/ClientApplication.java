package client;

import java.awt.Component;
import java.io.IOException;
import java.net.URISyntaxException;

import fr.tp.inf112.projects.canvas.view.CanvasViewer;
import fr.tp.inf112.projects.robotsim.app.SimulatorController;
import fr.tp.inf112.projects.robotsim.model.FactoryPersistenceManagerClient;
import fr.tp.inf112.projects.robotsim.model.RemoteFileCanvasChooser;

public class ClientApplication {

	public static void main(String[] args) {
		
		try {
		
			final RemoteSimulatorController client = new RemoteSimulatorController();
			client.updateViewer();
			final CanvasViewer factoryViewer = new CanvasViewer(client);
			client.addViewer(factoryViewer);
			client.updateViewerInfinity();
			
			
			
			
		} catch (URISyntaxException | IOException | InterruptedException e) {
			System.out.println(e);
		}
		
	}
	
}
