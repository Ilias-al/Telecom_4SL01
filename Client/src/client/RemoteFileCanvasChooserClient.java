package client;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import javax.swing.JOptionPane;

import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;
import tools.jackson.databind.ObjectMapper;

public class RemoteFileCanvasChooserClient extends FileCanvasChooser{

	final URI uri;
	private final HttpClient httpClient;
	private final ObjectMapper objectMapper;
	
	public RemoteFileCanvasChooserClient(ObjectMapper objectMapper,String fileExtension, String documentTypeLabel) throws URISyntaxException {
		super(null, fileExtension, documentTypeLabel);
		this.objectMapper = objectMapper;
		uri = new URI("http", null, "localhost", 8080, "/canvasChooser/testSpring.factory",null, null);
		httpClient = HttpClient.newHttpClient();
	}
	
	@Override
	protected String browseCanvases(final boolean open) 
	throws IOException {

		// ask server's files
		HttpRequest request =  HttpRequest.newBuilder().uri(uri).GET().build();
		HttpResponse<String> response = null;
		try {
			response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException | InterruptedException e) {
			// TODO Auto-generated catch block
			System.out.println(e);
		}
		
		System.out.println("RemoteFileCanvasChooserClient : sendRequest");
		
        // read answer from server
        
		String pathDirectory;
        String[] subFiles;
        
        pathDirectory = objectMapper.readValue(response.body(), String.class);
        subFiles = objectMapper.readValue(response.body(), String[].class);
			
	
		if (open) {
		    System.out.print("Before Open : ");
		    System.out.println(pathDirectory);
			String fileName = (String) JOptionPane.showInputDialog(null,"Select Save File",null,0,null, subFiles,null);

			return pathDirectory + fileName;
		}
		else {
			String fileName = (String) JOptionPane.showInputDialog("Type Save File Name (.factory automaticly added)");
			
			return pathDirectory + fileName + ".factory";
		}
	    
	}
	

}