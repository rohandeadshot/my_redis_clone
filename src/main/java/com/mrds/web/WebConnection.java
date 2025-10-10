package com.mrds.web;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class WebConnection {

//	private Socket clientSocket = null;

	public void createConnection(ServerSocket serverSocket) {
		try {
			while (true) {
				Socket clientSocket = serverSocket.accept();
				new Thread(new ClientHandler(clientSocket)).start();
			}
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		} 
	}
	
	private void closeConnection(Socket clientSocket) {
		try {
			if (clientSocket != null) {
				clientSocket.close();
			}
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		}
	}
}
