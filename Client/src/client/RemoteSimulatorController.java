package client;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;

import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;
import tools.jackson.databind.ObjectMapper;

// Controller ~ Client
public class RemoteSimulatorController {

	private HttpClient httpClient;
	
	private final URI uri;

	public RemoteSimulatorController() throws URISyntaxException
	{
		httpClient = HttpClient.newHttpClient();
		uri = new URI("http", null, "localhost", 8080, "/simulation/testSpring.factory",null, null);	
	
	}
	
	public void requestFactory() throws IOException, InterruptedException
	{
		HttpRequest request =  HttpRequest.newBuilder().uri(uri).GET().build();
		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		
		System.out.println("Client : sendRequest");
		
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
		
		System.out.println(response.body());
		Factory factory = objectMapper.readValue(response.body(), Factory.class);
		
		System.out.println(factory.toString());
		
		
	}
	
	public void startAnimation() throws IOException, InterruptedException {
		postString("/startAnimation");
	}

	public void stopAnimation() throws IOException, InterruptedException {
		postString("/stopAnimation");
	}
	
	private void postString(String s) throws IOException, InterruptedException {
		System.out.println("Sending " + s);
		HttpRequest request =  HttpRequest.newBuilder().uri(uri)
				.POST(HttpRequest.BodyPublishers.ofString(s)).build();
		httpClient.send(request, HttpResponse.BodyHandlers.ofString());
	}
	
}

