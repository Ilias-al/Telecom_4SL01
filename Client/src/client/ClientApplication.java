package client;

import java.io.IOException;
import java.net.URISyntaxException;

public class ClientApplication {

	public static void main(String[] args) {
		
		try {
		
			final RemoteSimulatorController client = new RemoteSimulatorController();
			client.requestFactory();
			
			
		} catch (URISyntaxException | IOException | InterruptedException e) {
			System.out.println(e);
		}
		
	}
	
}
