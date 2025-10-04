package com.mrds.web;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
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
		try {
//			socket.setSoTimeout(30000);
			BufferedReader reader = new BufferedReader(new InputStreamReader(this.clientSocket.getInputStream()));
//			OutputStream writer = this.clientSocket.getOutputStream();
			String line;
			while((line = reader.readLine()) != null) {
				if(line.equalsIgnoreCase("ping")) {
					OutputStream outStream = clientSocket.getOutputStream();
		            outStream.write("+PONG\r\n".getBytes());
				}
			}
//			List<String> cmd = Util.parseRESP(reader);
//			while ((line = reader.readLine()) != null ) {
//				System.out.println(line);
//				if (line.trim().equalsIgnoreCase("ping")) {
//					writer.write("+PONG\r\n".getBytes());
//				} else if (line.trim().equalsIgnoreCase("time")) {
//					writer.write(("+TIME: " + LocalDateTime.now() + "\r\n").getBytes());
//				} else if (line.trim().toLowerCase().startsWith("echo ")) {
//					writer.write(("+ECHO: " + cmd.get(1).trim() + "\r\n").getBytes());
//				} else if (line.trim().equalsIgnoreCase("help")) {
//					writer.write("+COMMANDS: ping, time, echo <msg>, quit\r\n".getBytes());
//				} else if (line.trim().equalsIgnoreCase("quit")) {
//					writer.write("+BYE\r\n".getBytes());
//					break;
//				}
//				writer.flush();
//			}
//			writer.write("-ERR unknown command\r\n".getBytes());
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
}
