package MyPersistenceServer;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Paths;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.robotsim.app.SimulatorApplication;

// FactoryPersistenceManagerServer
// Save and load the factory on the server file system (MyPersistenceServer/ServerFileSystem/)
public class FactoryPersistenceManagerServer implements Runnable{
	
	private ServerSocket serverSocket;
	private final String directory;

	public static final Logger LOGGER = Logger.getLogger(SimulatorApplication.class.getName());
	
    public FactoryPersistenceManagerServer(int portNumber)
    {
    	directory = "./ServerFileSystem/";
        try
        {
            serverSocket = new ServerSocket(portNumber);
        }
        catch(IOException e)
        {
            LOGGER.severe(e.toString());
        }
        LOGGER.config("Persistence Server Ready");
    }

    @Override
    public void run() {

        while (true) {
      
            try {
            	Thread.sleep(200);
                Socket socket = serverSocket.accept();

                LOGGER.info("Request Thread Start");
                
                final InputStream inputStream = socket.getInputStream();
                final InputStream bufInputStream = new BufferedInputStream(inputStream);
                final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
                
                Object objectRead = objectInputStream.readObject();
                
                if (objectRead instanceof String) { // String -> read
                	
                	String inputMessage = (String) objectRead;
                	
                	final OutputStream outputStream = socket.getOutputStream();
                    final OutputStream bufOutputStream = new BufferedOutputStream(outputStream);
                    final ObjectOutputStream objectOutputStream = new ObjectOutputStream(bufOutputStream);
                    
                	if (inputMessage.equals("requestFiles")) // send server's files
                	{
                		File pathDirectory = Paths.get(directory).toFile();
                		//objectOutputStream.writeObject("./ServerFileSystem/"); // File Path (String)
                		objectOutputStream.writeObject(pathDirectory.list()); // sub Files (String List)
                		
                		
                	}
                	else // read a saved factory
                	{
                		
                        objectOutputStream.writeObject(read((String) objectRead));
                        
                	}
                	objectOutputStream.flush();
                    objectOutputStream.close(); // close socket
                	
                    
                	
                }
                else if (objectRead instanceof Canvas) { // Factory -> write
                	persist((Canvas) objectRead);
                }
                else {
                	LOGGER.warning("ERROR :Unknow object");
                	LOGGER.warning(objectRead.toString());
                }
                
                
                LOGGER.info("Request Thread End");
  
            }
            catch (IOException | ClassNotFoundException | InterruptedException e) {
            	LOGGER.severe(e.toString());
            }
        }
    }


	public Canvas read(final String canvasId)
	throws IOException {
		LOGGER.info("Reading " + canvasId);
		try (
			final InputStream fileInputStream = new FileInputStream(directory + canvasId);
			final InputStream bufInputStream = new BufferedInputStream(fileInputStream);
			final ObjectInputStream objectInputStrteam = new ObjectInputStream(bufInputStream);
		) {
			return (Canvas) objectInputStrteam.readObject();
		}
		catch (ClassNotFoundException | IOException ex) {
			throw new IOException(ex);
		}

	}

	public void persist(Canvas canvasModel)
	throws IOException {
		LOGGER.info("Persisting " + canvasModel.getId());
		try (
			final OutputStream fileOutStream = new FileOutputStream(directory + canvasModel.getId());
			final OutputStream bufOutStream = new BufferedOutputStream(fileOutStream);
			final ObjectOutputStream objOutStream = new ObjectOutputStream(bufOutStream);
		) {	
			objOutStream.writeObject(canvasModel);
		}
	}

    
}
