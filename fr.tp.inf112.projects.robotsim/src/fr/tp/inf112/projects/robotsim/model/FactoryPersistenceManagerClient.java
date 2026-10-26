package fr.tp.inf112.projects.robotsim.model;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;

public class FactoryPersistenceManagerClient extends AbstractCanvasPersistenceManager {
	
	private final int portNumber;
	
	public FactoryPersistenceManagerClient(final CanvasChooser canvasChooser,int portNumber) {
		super(canvasChooser);
		
		this.portNumber = portNumber;
		
		System.out.println("Client : ready");
	}

	@Override
	public Canvas read(String canvasId) throws IOException {
		System.out.println("Client :read");
		InetAddress netAddr = InetAddress.getByName("127.0.0.0");

        SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        objOutStream.writeObject(canvasId); // send request to server
        
        objOutStream.flush();
        
        System.out.println("Client : commandSent");
        
        // read answer from server (must be factory object)
        
        try {
        	
	        final InputStream inputStream = socket.getInputStream();
	        final InputStream bufInputStream = new BufferedInputStream(inputStream);
	        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
        
			Object objectRead = objectInputStream.readObject();
			objectInputStream.close();
			
			return (Canvas) objectRead;
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		}
       
	}

	@Override
	public void persist(Canvas canvasModel) throws IOException {
		System.out.println("Client :Persist");
		InetAddress netAddr = InetAddress.getByName("127.0.0.0");

        SocketAddress sockAddr = new InetSocketAddress(netAddr, portNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        objOutStream.writeObject((Object)canvasModel);
        
        objOutStream.flush();
        socket.close();
        
        System.out.println("Client : commandSent");
		
	}

	@Override
	public boolean delete(Canvas canvasModel) throws IOException {
		System.out.println("Unused");
		return false;
	}

}
