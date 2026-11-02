package client;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.canvas.view.CanvasViewer;
import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.app.SimulatorController;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;
import tools.jackson.databind.ObjectMapper;


// Controller ~ Client
public class RemoteSimulatorController extends SimulatorController{

	private final URI uri;
	private final HttpClient httpClient;
	private final ObjectMapper objectMapper;
	
	
	private List<Observer> observers;
	
	public RemoteSimulatorController(ObjectMapper objectMapper, CanvasPersistenceManager persistenceManager) throws URISyntaxException
	{
		super(persistenceManager);
		this.objectMapper = objectMapper;
		
		observers = new ArrayList<Observer>(0);
		httpClient = HttpClient.newHttpClient();
		uri = new URI("http", null, "localhost", 8080, "/simulation/testSpring.factory",null, null);
		
	
	}
	
	public void addViewer(Observer observer) {
		observers.add(observer);
	}
	
	public Factory requestFactory() throws IOException, InterruptedException
	{
		HttpRequest request =  HttpRequest.newBuilder().uri(uri).GET().build();
		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		
		System.out.println("Client : requestFactory");
		
		//System.out.println(response.body());
		return objectMapper.readValue(response.body(), Factory.class);
		
	}
	
	public void updateViewer() throws InterruptedException, IOException {

		final Factory remoteFactoryModel = requestFactory();
		setCanvas(remoteFactoryModel);
		System.out.println(remoteFactoryModel.isSimulationStarted());
	}
	
	public void updateViewerInfinity() throws InterruptedException, IOException {
		do {
			updateViewer();
			Thread.sleep(1000);
		} while(true || ((Factory)getCanvas()).isSimulationStarted());
	}
	
	@Override
	public void startAnimation(){
		try {
			postString("startAnimation");
		} catch (IOException | InterruptedException e) {
			System.out.println(e);
		}
	}

	@Override
	public void stopAnimation() {
		try {
			postString("stopAnimation");
		} catch (IOException | InterruptedException e) {
			System.out.println(e);
		}
	}
	
	@Override
	public void setCanvas(final Canvas canvasModel) {
		super.setCanvas(canvasModel);
		//final List<Observer> observers = ((Factory)getCanvas()).getObservers();
		for (final Observer observer : observers) {
			((Factory)getCanvas()).addObserver(observer);
		}
		((Factory)getCanvas()).notifyObservers();
	}
	
	@Override
	public CanvasPersistenceManager getPersistenceManager() {
		System.out.println("Client : getPersistenceManager");
		return super.getPersistenceManager();
	}
	
	
	
	private void postString(String s) throws IOException, InterruptedException {
		System.out.println("Sending " + s);
		HttpRequest request =  HttpRequest.newBuilder().uri(uri)
				.POST(HttpRequest.BodyPublishers.ofString(s)).build();
		httpClient.send(request, HttpResponse.BodyHandlers.ofString());
	}
	
}

