package com.mrds.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RESPParser {

//	public static void main(String[] args) {
//		// Test commands
//		String pingResponse = "*1\r\n$4\r\nPING\r\n";
//		String echoResponse = "*2\r\n$4\r\nECHO\r\n$3\r\nhey\r\n";
//		String timeResponse = "*1\r\n$4\r\nTIME\r\n";
//		String helpResponse = "*1\r\n$4\r\nHELP\r\n";
//		String quitResponse = "*1\r\n$4\r\nQUIT\r\n";
//		String testResponse = "1\r\n4\r\nQUIT\r\n";
//
//		try {
//		System.out.println("Ping Response: " + parseRESP(new BufferedReader(new StringReader(pingResponse))));
//		System.out.println("Echo Response: " + parseRESP(new BufferedReader(new StringReader(echoResponse))));
//		System.out.println("Time Response: " + parseRESP(new BufferedReader(new StringReader(timeResponse))));
//		System.out.println("Help Response: " + parseRESP(new BufferedReader(new StringReader(helpResponse))));
//		System.out.println("Quit Response: " + parseRESP(new BufferedReader(new StringReader(quitResponse))));
//		System.out.println("Improper Response: " + parseRESP(new BufferedReader(new StringReader(testResponse))));
//		} catch (Exception e) {
//			// TODO: handle exception
//			System.out.println(e.getMessage());
//		}
//	}

	public static String parseRESP(BufferedReader reader, OutputStream outStream) throws IOException   {
		String line;
		String parsedRESP = "";
		while ((line = reader.readLine())!= null) {

//			line = reader.readLine();

			if (line == null || line.isEmpty()) {
				continue;
			}

			if (line.startsWith("*")) {
				int argsCount = Integer.parseInt(line.substring(1));
				String[] args = new String[argsCount];

				for (int i = 0; i < argsCount; i++) {
					reader.readLine(); // skip $<length>
					args[i] = reader.readLine();
				}

				String command = args[0].toUpperCase();

				if (command.equalsIgnoreCase("echo") && args.length == 2) {
					parsedRESP = generateEchoResponse(args[1]);
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}

				switch (command.toUpperCase()) {
				case "PING":
					parsedRESP = "+PONG\r\n";
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				case "TIME":
					parsedRESP = generateTimeResponse();
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				case "HELP":
					parsedRESP = generateHelpResponse();
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				case "QUIT":
					parsedRESP = "+OK\r\n";
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				default:
					parsedRESP = "-ERR unknown command\r\n";
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}
			}
		}
		return parsedRESP;
		
	}

	private static String generateEchoResponse(String message) {
		return "$" + message.length() + "\r\n" + message + "\r\n";
	}

	private static String generateTimeResponse() {
		// TO DO : change this to return the actual current server time.
		// For now returning a mock time.
		String currentTime = DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now());
		return "$" + currentTime.length() + "\r\n" + currentTime + "\r\n";
	}

	private static String generateHelpResponse() {
		// Provide a basic help message listing supported commands
		String helpMessage = "Supported commands: PING, ECHO, TIME, HELP, QUIT";
		return "$" + helpMessage.length() + "\r\n" + helpMessage + "\r\n";
	}
}
