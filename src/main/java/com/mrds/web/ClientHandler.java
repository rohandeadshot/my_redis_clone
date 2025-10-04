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
			String line;
			StringBuilder stringBuilder = new StringBuilder();
			while ((line = reader.readLine()) != null && !line.isEmpty()) {
			    stringBuilder.append(line).append("\r\n");
			}
			String fullString = stringBuilder.toString();
			System.out.println(fullString);
			OutputStream outStream = clientSocket.getOutputStream();
			outStream.write(RESPParser.parseRESP(fullString).getBytes());
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

}
