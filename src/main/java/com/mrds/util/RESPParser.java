package com.mrds.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class RESPParser {

	private static RMapData rMap = new RMapData();
	private static RListData rList = new RListData();

	public static String parseRESP(BufferedReader reader, OutputStream outStream) throws IOException {
		String line;
		String parsedRESP = "";
		while ((line = reader.readLine()) != null) {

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

				if (command.equalsIgnoreCase("echo") && argsCount == 2) {
					parsedRESP = generateMessageResponse(args[1]);
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}

				if (command.equalsIgnoreCase("set")) {
					if (argsCount == 3) {
						rMap.setData(args[1], args[2]);
						parsedRESP = "+OK\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else if (argsCount > 3) {
						rMap.setData(args[1], args[2], args[3], args[4]);
						parsedRESP = "+OK\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("lpop")) {
					if (argsCount == 2) {
						String element = rList.popElement(args[1]);
						parsedRESP = generateMessageResponse(element);
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else if(argsCount==3) {
						String[] elements = rList.popElements(args[1],args[2]);
						parsedRESP = generateMessageResponse(elements);
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
					else {
						parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if(command.equalsIgnoreCase("blpop")) {
					if (argsCount == 3) {
						String element = rList.blPopElement(args[1],args[2]);
						if(element == null) {
							parsedRESP = "*-1\r\n";
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						}
						parsedRESP = generateMessageResponse(element);
						parsedRESP = "*1\r\n"+parsedRESP;
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("llen")) {
					if (argsCount == 2) {
						Integer size = rList.getListLength(args[1]);
						parsedRESP = ":" + size + "\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else {
						parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("rpush")) {
					if (argsCount >= 3) {
						Integer size = rList.setData(args[1], args);
						parsedRESP = ":" + size + "\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else {
						parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("lpush")) {
					if (argsCount >= 3) {
						Integer size = rList.setData(args,args[1]);
						parsedRESP = ":" + size + "\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else {
						parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("lrange")) {
					if (argsCount == 4) {
						ArrayList<String> elements = rList.getData(args[1], args[2], args[3]);
						if (elements != null) {
							parsedRESP = "*" + elements.size() + "\r\n";
							for (int i = 0; i < elements.size(); i++) {
								parsedRESP += generateMessageResponse(elements.get(i));
							}
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						} else {
							parsedRESP = "*0\r\n";
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						}
					} else {
						parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				switch (command) {
				case "GET":
					parsedRESP = generateMessageResponse(rMap.getData(args[1]));
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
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
					parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}
			}
		}
		return parsedRESP;

	}
	
	private static String generateMessageResponse(String[] messages) {
		String returnResp="";
		for(int i=0;i<messages.length;i++) {
			returnResp += generateMessageResponse(messages[i]);
		}
		return "*"+messages.length+"\r\n"+returnResp;
	}

	private static String generateMessageResponse(String message) {
		if (message.length() != 0 & message != null)
			return "$" + message.length() + "\r\n" + message + "\r\n";
		else
			return "$-1\r\n";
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
