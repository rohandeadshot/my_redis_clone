package com.mrds.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RXMapData {

	private final Pattern STREAM_ID_PATTERN = Pattern.compile("^(?:\\d+-\\d+|\\d+-\\*|\\*)$");
	private final Pattern STREAM_DIGITS_STAR_PATTERN = Pattern.compile("^(\\d+)-\\*$");
	private ConcurrentHashMap<String, LinkedHashMap<String, LinkedHashMap<String, String>>> map = new ConcurrentHashMap<>();

	public LinkedHashMap<String, LinkedHashMap<String, String>> getData(String key) {
		return (this.map.containsKey(key)) ? this.map.get(key) : null;
	}

	public Boolean containsKey(String key) {
		return this.map.containsKey(key);
	}

	public String setData(String key, ArrayList<String> values) {

		String id = values.get(0);

		if (!STREAM_ID_PATTERN.matcher(id).matches())
			return null;

		id = values.removeFirst();

		if (!this.map.containsKey(key))
			this.map.put(key, new LinkedHashMap<String, LinkedHashMap<String, String>>());

		if (!this.map.get(key).containsKey(id)) {
			Entry<String, LinkedHashMap<String, String>> lastEntry = this.map.get(key).lastEntry();
			if (lastEntry != null) {
				String lastEntryKey = lastEntry.getKey();
				if (id.equals(lastEntryKey))
					return null;
				if (id.equals("0-0"))
					return id + "_IsLess";
				if (!validateIdKey(id, lastEntryKey))
					return null;
				if (id.contains("*"))
					id = generateId(id,lastEntryKey);
			} else {
				if (id.contains("*"))
					id = generateId(id);
			}
			this.map.get(key).put(id, new LinkedHashMap<String, String>());
		} else {
			return null;
		}
		populateValues(key, id, values);

		return id;
	}

	private Long extractNumberIfDigitsStar(String input) {
		Matcher matcher = STREAM_DIGITS_STAR_PATTERN.matcher(input);
		if (matcher.matches()) {
			return Long.parseLong(matcher.group(1));
		}
		return null; // return null if not in digits-* format
	}

	private String generateId(String id) {
		String returnValue = "";
		long IPartOne, IPartTwo =0;
		if (id.equals("*")) {
			IPartOne = System.currentTimeMillis();
		} else {
			IPartOne = extractNumberIfDigitsStar(id);
		}
		if(IPartOne == 0) IPartTwo =1;
		returnValue = IPartOne + "-" + IPartTwo;
		return returnValue;
	}

	private String generateId(String id, String key) {

		String[] splitKey = key.split("-");
		long KPartOne = Long.parseLong(splitKey[0]);
		long KPartTwo = Long.parseLong(splitKey[1]);
		long IPartOne, IPartTwo;

		String returnValue = "";

		if (id.equals("*")) {
			IPartOne = System.currentTimeMillis();
		} else {
			IPartOne = extractNumberIfDigitsStar(id);
		}

		if (IPartOne == KPartOne) {
			IPartTwo = KPartTwo + 1;
		} else {
			IPartTwo = 0;
		}
		returnValue = IPartOne + "-" + IPartTwo;
		return returnValue;
	}

	private Boolean validateIdKey(String id, String key) {
		try {
			if (id.equals("*"))
				return true;

			String[] splitId = id.split("-");
			String[] splitKey = key.split("-");

			long KPartOne = Long.parseLong(splitKey[0]);
			long IPartOne = Long.parseLong(splitId[0]);
			if (IPartOne < KPartOne)
				return false;

			if (splitId[1].equals("*"))
				return true;

			long KPartTwo = Long.parseLong(splitKey[1]);
			long IPartTwo = Long.parseLong(splitId[1]);
			if ((IPartTwo < KPartTwo))
				return false;

		} catch (Exception e) {
			return false;
		}
		return true;
	}

	private void populateValues(String sKey, String sId, ArrayList<String> values) {
		for (int i = 0; i < values.size(); i += 2) {
			this.map.get(sKey).get(sId).put(values.get(i), values.get(i + 1));
		}
	}
}
