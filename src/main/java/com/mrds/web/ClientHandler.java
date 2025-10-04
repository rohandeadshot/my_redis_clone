package com.mrds.web;

import java.io.BufferedReader;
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
		try {
			BufferedReader reader = new BufferedReader(new InputStreamReader(this.clientSocket.getInputStream()));
			
			String bulkString = RESPParser.parseRESP(reader);
			System.out.println(bulkString);
			OutputStream outStream = clientSocket.getOutputStream();
			outStream.write(bulkString.getBytes());
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

}
