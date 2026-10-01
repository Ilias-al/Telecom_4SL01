package fr.tp.inf112.projects.robotsim.model;


import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.file.Paths;
import java.util.List;

import javax.swing.JOptionPane;

import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;

public class RemoteFileCanvasChooser extends FileCanvasChooser{
    
	final int serverPortNumber;
	
	public RemoteFileCanvasChooser(String fileExtension, String documentTypeLabel,int serverPortNumber) {
		super(null, fileExtension, documentTypeLabel);
		this.serverPortNumber = serverPortNumber;
		
		System.out.println("RemoteFileCanvasChooser ready");
	}
	
	@Override
	protected String browseCanvases(final boolean open) 
	throws IOException {

		// ask server's files
		InetAddress netAddr = InetAddress.getByName("127.0.0.0");
        SocketAddress sockAddr = new InetSocketAddress(netAddr, serverPortNumber);

        Socket socket = new Socket();
        socket.connect(sockAddr);

        OutputStream outputStream = socket.getOutputStream();
        final ObjectOutputStream objOutStream = new ObjectOutputStream(outputStream);
        
        String request = "requestFiles";
        
        objOutStream.writeObject(request); // send request to server
        
        objOutStream.flush();
        
        String pathDirectory;
        String[] subFiles;
        // read answer from server
        try {
        	
	        final InputStream inputStream = socket.getInputStream();
	        final InputStream bufInputStream = new BufferedInputStream(inputStream);
	        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream);
        
	        pathDirectory = (String) objectInputStream.readObject();
	        subFiles = (String[]) objectInputStream.readObject();
			objectInputStream.close();
			
		} catch (IOException | ClassNotFoundException e) {
			System.out.println(e);
			return null;
		}
	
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
