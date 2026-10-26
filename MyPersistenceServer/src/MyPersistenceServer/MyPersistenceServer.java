package MyPersistenceServer;


public class MyPersistenceServer {

	public static void main(String[] args) {
		
		int portNumber = 8800;
		
		final Thread threadPersistenceServer = new Thread(new FactoryPersistenceManagerServer(portNumber));
		threadPersistenceServer.start();
		
	}
}

