package com.mrds.util;

import java.util.ArrayList;
import java.util.List;

public class Util {

	public static List<String> parseRESP(String input) {
	    List<String> result = new ArrayList<>();
	    String[] lines = input.split("\r\n");

	    int i = 0;
	    if (lines[i].startsWith("*")) {
	        int count = Integer.parseInt(lines[i++].substring(1));
	        for (int j = 0; j < count; j++) {
	            if (lines[i].startsWith("$")) {
	                i++; // Skip length line
	                result.add(lines[i++]); // Add actual string
	            }
	        }
	    }
	    return result;
	}
}
