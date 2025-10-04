package com.mrds.web;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mrds.util.Util;

public class WebConnection {

	private Socket clientSocket = null;

	public void createConnection(ServerSocket serverSocket) {
		try {
			ExecutorService pool = Executors.newFixedThreadPool(10);
			while (true) {
				clientSocket = serverSocket.accept();
				pool.execute(() -> handelConnection(clientSocket));

			}
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		} finally {
			try {
				if (clientSocket != null) {
					clientSocket.close();
				}
			} catch (IOException e) {
				System.out.println("IOException: " + e.getMessage());
			}
		}
	}

	private void handelConnection(Socket socket) {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
				BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));) {
//			socket.setSoTimeout(30000); 
			String line = reader.readLine();
			List<String> cmd = Util.parseRESP(line);
			while (cmd.size() > 0) {
				if (cmd.get(0).trim().equalsIgnoreCase("ping")) {
					writer.write("+PONG\r\n");
				} else if (cmd.get(0).trim().equalsIgnoreCase("time")) {
					writer.write("+TIME: " + LocalDateTime.now() + "\r\n");
				} else if (cmd.get(0).trim().toLowerCase().startsWith("echo ")) {
					writer.write("+ECHO: " + cmd.get(1).trim() + "\r\n");
				} else if (cmd.get(0).trim().equalsIgnoreCase("help")) {
					writer.write("+COMMANDS: ping, time, echo <msg>, quit\r\n");
				} else if (cmd.get(0).trim().equalsIgnoreCase("quit")) {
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
