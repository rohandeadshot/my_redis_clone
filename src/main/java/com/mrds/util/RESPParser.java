package com.mrds.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class RESPParser {

	private static RMapData rMap = new RMapData();
	private static RListData rList = new RListData();
	private static RXMapData rXMap = new RXMapData();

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
				ArrayList<String> args = new ArrayList<>(argsCount);

				for (int i = 0; i < argsCount; i++) {
					reader.readLine(); // skip $<length>
					args.add(reader.readLine().strip());
				}

				String command = args.removeFirst().toUpperCase();

				if (command.equalsIgnoreCase("echo") && argsCount == 2) {
					parsedRESP = generateMessageResponse(args.get(0));
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}

				if (command.equalsIgnoreCase("set")) {
					if (argsCount == 3) {
						rMap.setData(args.get(0), args.get(1));
						parsedRESP = "+OK\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else if (argsCount > 3) {
						rMap.setData(args.get(0), args.get(1), args.get(2), args.get(3));
						parsedRESP = "+OK\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("type")) {
					if (argsCount == 2) {
						if (rXMap.containsKey(args.get(0))) {
							parsedRESP = generateMessageResponse("stream");
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						}
						String element = rMap.getData(args.get(0));
						if (element == null) {
							parsedRESP = "+none\r\n";
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						}
						parsedRESP = generateMessageResponse(getType(element));
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("xadd")) {
					if (argsCount >= 5) {
						String returnedId = rXMap.setData(args.removeFirst(), args);
						if (returnedId == null) {
							parsedRESP = "-ERR The ID specified in XADD is equal or smaller than the target stream top item\r\n";
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						} else if (returnedId.contains("IsLess")) {
							parsedRESP = "-ERR The ID specified in XADD must be greater than "
									+ returnedId.substring(0, returnedId.indexOf('_')) + "\r\n";
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						}
						parsedRESP = generateMessageResponse(returnedId);
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("xrange")) {
					ArrayList<ArrayList<String>> returnedData = rXMap.getData(args.get(0), args.get(1), args.get(2));
					if (returnedData == null) {
						parsedRESP = "-ERR The ID specified in XADD is equal or smaller than the target stream top item\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
					parsedRESP = generateMessageResponse(returnedData);
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}
				if (command.equalsIgnoreCase("xread")) {
					LinkedHashMap<String, ArrayList<ArrayList<String>>> returnedData;
					String option = args.removeFirst();
					
					if (option.equalsIgnoreCase("block")) {
						String time =args.removeFirst();
						args.removeFirst();
						returnedData = rXMap.getData(args,time);
						if(returnedData==null) {
							parsedRESP = "*-1\r\n";
							outStream.write(parsedRESP.getBytes());
							return parsedRESP;
						}
					} else if (option.equalsIgnoreCase("streams")) {
						returnedData = rXMap.getData(args);
					} else {
						returnedData = null;
					}
					if (returnedData == null) {
						parsedRESP = "-ERR The ID specified in XADD is equal or smaller than the target stream top item\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
					parsedRESP = generateMessageResponse(returnedData);
					outStream.write(parsedRESP.getBytes());
					return parsedRESP;
				}
				if (command.equalsIgnoreCase("lpop")) {
					if (argsCount == 2) {
						String element = rList.popElement(args.get(0));
						parsedRESP = generateMessageResponse(element);
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else if (argsCount == 3) {
						String[] elements = rList.popElements(args.get(0), args.get(1));
						parsedRESP = generateMessageResponse(elements);
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					} else {
						parsedRESP = "*3\r\n$4\r\n-ERR\r\n$7\r\nunknown\r\n$7\r\ncommand\r\n";
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("blpop")) {
					if (argsCount == 3) {
						String[] element = rList.blPopElement(args.get(0), args.get(1));
						if (element[0] == null || element[1] == null) {
							parsedRESP = "*-1\r\n";
						} else {
							parsedRESP = generateMessageResponse(element);
						}
						outStream.write(parsedRESP.getBytes());
						return parsedRESP;
					}
				}
				if (command.equalsIgnoreCase("llen")) {
					if (argsCount == 2) {
						Integer size = rList.getListLength(args.get(0));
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
						Integer size = rList.setData(args.get(0), args);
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
						Integer size = rList.setData(args, args.get(0));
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
						ArrayList<String> elements = rList.getData(args.get(0), args.get(1), args.get(2));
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
					parsedRESP = generateMessageResponse(rMap.getData(args.get(0)));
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

	private static String getType(String input) {

		if (input == null || input.isEmpty()) {
			return "empty";
		}

		try {
			Double.parseDouble(input);
			if (input.contains(".")) {
				return "double";
			} else {
				Integer.parseInt(input);
				return "integer";
			}
		} catch (NumberFormatException e) {
			System.out.println(e.getMessage());
		}

		if (input.equalsIgnoreCase("true") || input.equalsIgnoreCase("false")) {
			return "boolean";
		}

		if (input.matches("^[a-fA-F0-9]{32}$")) {
			return "md5_hash";
		} else if (input.matches("^[a-fA-F0-9]{40}$")) {
			return "sha1_hash";
		} else if (input.matches("^[a-fA-F0-9]{64}$")) {
			return "sha256_hash";
		}

		return "string";
	}

	private static String generateMessageResponse(LinkedHashMap<String, ArrayList<ArrayList<String>>> elements) {
		String returnResp = "";
		Iterator<Entry<String, ArrayList<ArrayList<String>>>> iterator = elements.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, ArrayList<ArrayList<String>>> entry = iterator.next();
			returnResp += "*2\r\n";
			returnResp += generateMessageResponse(entry.getKey());
			returnResp += generateMessageResponse(entry.getValue());
		}

		return "*" + elements.size() + "\r\n" + returnResp;
	}

	private static String generateMessageResponse(ArrayList<ArrayList<String>> elements) {
		String returnResp = "";
		for (int i = 0; i < elements.size(); i++) {
			returnResp += "*2\r\n";
			returnResp += generateMessageResponse(elements.get(i).removeFirst());
			returnResp += generateMessageResponse(elements.get(i).toArray(new String[0]));
		}
		return "*" + elements.size() + "\r\n" + returnResp;
	}

	private static String generateMessageResponse(String[] messages) {
		String returnResp = "";
		for (int i = 0; i < messages.length; i++) {
			returnResp += generateMessageResponse(messages[i]);
		}
		return "*" + messages.length + "\r\n" + returnResp;
	}

	private static String generateMessageResponse(String message) {

		if (message == null)
			return "$-1\r\n";
		if (message.length() == 0)
			return "$-1\r\n";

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
