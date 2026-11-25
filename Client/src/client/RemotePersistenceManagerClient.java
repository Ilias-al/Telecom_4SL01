package client;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.app.SimulatorApplication;
import fr.tp.inf112.projects.robotsim.model.Factory;
import tools.jackson.databind.ObjectMapper;

public class RemotePersistenceManagerClient extends AbstractCanvasPersistenceManager {
	
	private final HttpClient httpClient;
	private final ObjectMapper objectMapper;
	
	private URI currentUri;
	
	public static final Logger LOGGER = Logger.getLogger(SimulatorApplication.class.getName());
	
	public RemotePersistenceManagerClient(ObjectMapper objectMapper,final CanvasChooser canvasChooser) throws URISyntaxException {
		super(canvasChooser);
		this.objectMapper = objectMapper;
		httpClient = HttpClient.newHttpClient();
	}

	@Override
	public Canvas read(String canvasId) throws IOException {
		
		String link = "/persistenceManager/" + canvasId;
		
		try {
			currentUri = new URI("http", null, "localhost", 8080, link,null, null);
		} catch (URISyntaxException e) {
			LOGGER.severe(e.toString());
		}
		HttpRequest request =  HttpRequest.newBuilder().uri(currentUri).GET().build();
		HttpResponse<String> response = null;
		try {
			response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException | InterruptedException e) {
			LOGGER.severe(e.toString());
		}
		
		LOGGER.info("RemotePersistenceManagerClient : read");
        
        // read answer from server (must be factory object)
		return (Canvas) objectMapper.readValue(response.body(), Canvas.class);

       
	}

	@Override
	public void persist(Canvas canvasModel) throws IOException {
		
		try {
			if (currentUri == null) {
				LOGGER.warning("RemotePersistenceManagerClient : No canvas selected");
				return;
			}
			postString("persist");
		} catch (IOException | InterruptedException e) {
			LOGGER.severe(e.toString());
		}
        
		LOGGER.info("RemotePersistenceManagerClient : persist");
		
	}

	@Override
	public boolean delete(Canvas canvasModel) throws IOException {
		LOGGER.warning("Unused");
		return false;
	}
	
	private void postString(String s) throws IOException, InterruptedException {
		LOGGER.info("Sending " + s);
		HttpRequest request =  HttpRequest.newBuilder().uri(currentUri)
				.POST(HttpRequest.BodyPublishers.ofString(s)).build();
		httpClient.send(request, HttpResponse.BodyHandlers.ofString());
	}

}
