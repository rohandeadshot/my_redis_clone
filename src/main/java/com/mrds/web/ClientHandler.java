package com.mrds.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;

import com.mrds.util.RESPParser;

public class ClientHandler implements Runnable {

	private Socket clientSocket;

	public ClientHandler(Socket clientSocket) {
		this.clientSocket = clientSocket;
	}

	@Override
	public void run() {
		try(BufferedReader reader = new BufferedReader(new InputStreamReader(this.clientSocket.getInputStream()));
				OutputStream outStream = clientSocket.getOutputStream();
				) {
			String bulkString;
			while((bulkString= RESPParser.parseRESP(reader,outStream))!=null) {
				System.out.println(bulkString);
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		} finally {
			closeConnection(clientSocket);
		}
	}
	
	public void closeConnection(Socket clientSocket) {
		try {
			if (clientSocket != null) {
				clientSocket.close();
			}
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		}
	}

}
