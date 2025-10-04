package com.mrds.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Util {

	public static List<String> parseRESP(BufferedReader reader) throws IOException {
	    List<String> result = new ArrayList<>();

	    String line = reader.readLine(); // Read array header like *2
	    if (line == null || !line.startsWith("*")) {
	        throw new IOException("Invalid RESP format: missing array header");
	    }

	    int count = Integer.parseInt(line.substring(1)); // Number of elements

	    for (int i = 0; i < count; i++) {
	        String lengthLine = reader.readLine(); // Read bulk string header like $4
	        if (lengthLine == null || !lengthLine.startsWith("$")) {
	            throw new IOException("Invalid RESP format: missing bulk string header");
	        }

	        int length = Integer.parseInt(lengthLine.substring(1)); // Length of string
	        String value = reader.readLine(); // Read actual string
	        if (value == null || value.length() != length) {
	            throw new IOException("Invalid RESP format: string length mismatch");
	        }

	        result.add(value);
	    }

	    return result;
	}

}
