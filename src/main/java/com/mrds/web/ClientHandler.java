package com.mrds.web;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;

import com.mrds.util.Util;

public class ClientHandler implements Runnable{
	
	private Socket clientSocket;

	public ClientHandler(Socket clientSocket) {
		this.clientSocket = clientSocket;
	}
	
	@Override
	public void run() {
		try (
				BufferedReader reader = new BufferedReader(new InputStreamReader(this.clientSocket.getInputStream()));
				BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(this.clientSocket.getOutputStream()));) {
//			socket.setSoTimeout(30000); 
			List<String> cmd = Util.parseRESP(reader);
			String line;
			while ((line = reader.readLine()) != null ) {
				if (line.trim().equalsIgnoreCase("ping")) {
					writer.write("+PONG\r\n");
					break;
				} else if (line.trim().equalsIgnoreCase("time")) {
					writer.write("+TIME: " + LocalDateTime.now() + "\r\n");
				} else if (line.trim().toLowerCase().startsWith("echo ")) {
					writer.write("+ECHO: " + cmd.get(1).trim() + "\r\n");
				} else if (line.trim().equalsIgnoreCase("help")) {
					writer.write("+COMMANDS: ping, time, echo <msg>, quit\r\n");
				} else if (line.trim().equalsIgnoreCase("quit")) {
					writer.write("+BYE\r\n");
					break;
				} else {
					writer.write("-ERR unknown command\r\n");
				}
				writer.flush();
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
}
