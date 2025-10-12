package com.mrds.web;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class WebConnection {

	private Socket clientSocket = null;

	public void createConnection(ServerSocket serverSocket) {
		try {
			while (!serverSocket.isClosed()) {
				clientSocket = serverSocket.accept();
				System.out.println("creating new thread");
				new Thread(new ClientHandler(clientSocket)).start();
			}
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		}
	}
}
