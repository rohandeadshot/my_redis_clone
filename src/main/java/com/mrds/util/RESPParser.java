package com.mrds.util;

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
//		System.out.println("Ping Response: " + parseRESP(pingResponse));
//		System.out.println("Echo Response: " + parseRESP(echoResponse));
//		System.out.println("Time Response: " + parseRESP(timeResponse));
//		System.out.println("Help Response: " + parseRESP(helpResponse));
//		System.out.println("Quit Response: " + parseRESP(quitResponse));
//		System.out.println("Improper Response: " + parseRESP(testResponse));
//	}

	public static String parseRESP(String input) {
		if(!(input.contains("$") & input.startsWith("*")) ) {
			return "-ERR Invalid Format\r\n";
		}
		int position = 0;

		int arrayLength = parseArrayLength(input, position);
		position += String.valueOf(arrayLength).length() + 3;

		String command = "";
		int bulkStringLength = parseBulkStringLength(input, position);
		position += String.valueOf(bulkStringLength).length() + 3;

		// Extract the actual string
		command = extractBulkString(input, position, bulkStringLength);
		position += bulkStringLength + 2;

		// Step 3: Respond based on the command
		switch (command.toUpperCase()) {
		case "PING":
			return "+PONG\r\n";
		case "ECHO":
			return generateEchoResponse(input, position);
		case "TIME":
			return generateTimeResponse();
		case "HELP":
			return generateHelpResponse();
		case "QUIT":
			return "+OK\r\n";
		default:
			return "-ERR unknown command\r\n";
		}
	}

	private static int parseArrayLength(String input, int position) {
		int endPos = input.indexOf("\r\n", position);
		String lengthStr = input.substring(position + 1, endPos); // skip the '*'
		return Integer.parseInt(lengthStr);
	}

	private static int parseBulkStringLength(String input, int position) {
		int endPos = input.indexOf("\r\n", position);
		String lengthStr = input.substring(position + 1, endPos); // skip the '$'
		return Integer.parseInt(lengthStr);
	}

	private static String extractBulkString(String input, int position, int length) {
		return input.substring(position, position + length);
	}

	private static String generateEchoResponse(String input, int position) {
		int bulkStringLength = parseBulkStringLength(input, position);
		position += String.valueOf(bulkStringLength).length() + 3;

		String messageToEcho = extractBulkString(input, position, bulkStringLength);
		return "$" + bulkStringLength + "\r\n" + messageToEcho + "\r\n";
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
