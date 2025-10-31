package com.mrds.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RXMapData {

	private final Pattern STREAM_ID_PATTERN = Pattern.compile("^(?:\\d+-\\d+|\\d+-\\*|\\*)$");
	private final Pattern STREAM_DIGITS_STAR_PATTERN = Pattern.compile("^(\\d+)-\\*$");
	private ConcurrentHashMap<String, TreeMap<String, LinkedHashMap<String, String>>> map = new ConcurrentHashMap<>();

	private TreeMap<String, LinkedHashMap<String, String>> getData(String key) {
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
			this.map.put(key, new TreeMap<String, LinkedHashMap<String, String>>());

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
					id = generateId(id, lastEntryKey);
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

	public LinkedHashMap<String, ArrayList<ArrayList<String>>> getData(ArrayList<String> args, String time) {
		LinkedHashMap<String, ArrayList<ArrayList<String>>> returnValue = new LinkedHashMap<String, ArrayList<ArrayList<String>>>();
		Long parsedTime = Long.parseLong(time);
		ExecutorService executor = Executors.newSingleThreadExecutor();

		Callable<LinkedHashMap<String, ArrayList<ArrayList<String>>>> task = () -> {
			LinkedHashMap<String, ArrayList<ArrayList<String>>> tempValues;
			Long delay = System.currentTimeMillis() + parsedTime;
			while (true) {
				tempValues = this.getData(args);
				if (System.currentTimeMillis() >= delay)
					return null;
				if (tempValues == null) {
					Thread.sleep(10);
					continue;
				}
				if (tempValues.size() >= 1) {
					return tempValues;
				}
			}
		};

		Future<LinkedHashMap<String, ArrayList<ArrayList<String>>>> future = executor.submit(task);
		try {
			returnValue = future.get();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			executor.shutdown();
		}

		return returnValue;
	}

	public LinkedHashMap<String, ArrayList<ArrayList<String>>> getData(ArrayList<String> args) {
		LinkedHashMap<String, ArrayList<ArrayList<String>>> returnValues = new LinkedHashMap<String, ArrayList<ArrayList<String>>>();
		int count = args.size() / 2;
		for (int i = 0; i < count; i++) {
			returnValues.put(args.get(i), getData(args.get(i), args.get(count + i), "+"));
		}
		return returnValues;
	}

	public ArrayList<ArrayList<String>> getData(String key, String start, String end) {
		ArrayList<ArrayList<String>> returnValue = new ArrayList<>();
		TreeMap<String, LinkedHashMap<String, String>> keyData = this.getData(key);

		if (keyData == null)
			return null;

		if (!STREAM_ID_PATTERN.matcher(start).matches()) {
			if (start.contains("*")) {
				Long numPart = extractNumberIfDigitsStar(start);
				start = numPart + "-0";
			} else {
				start += "-0";
			}
		}
		if (!STREAM_ID_PATTERN.matcher(end).matches()) {
			if (end.contains("+")) {
				end = keyData.lastKey();
			} else if (end.contains("*")) {
				Long numPart = extractNumberIfDigitsStar(end);
				end = numPart + "-0";
			} else {
				end += "-0";
			}
		}

		SortedMap<String, LinkedHashMap<String, String>> rangeMap = keyData.subMap(start, true, end, true);

		Iterator<Map.Entry<String, LinkedHashMap<String, String>>> rangeIterator = rangeMap.entrySet().iterator();
		LinkedHashMap<String, String> tempMap = new LinkedHashMap<String, String>();
		ArrayList<String> lst = new ArrayList<String>();

		while (rangeIterator.hasNext()) {
			Map.Entry<String, LinkedHashMap<String, String>> rangeMapEntry = rangeIterator.next();
			lst.add(rangeMapEntry.getKey());
			tempMap = rangeMapEntry.getValue();

			Iterator<Entry<String, String>> tempMapIterator = tempMap.entrySet().iterator();
			while (tempMapIterator.hasNext()) {
				Map.Entry<String, String> tempMapEntry = tempMapIterator.next();
				lst.add(tempMapEntry.getKey());
				lst.add(tempMapEntry.getValue());
			}
			returnValue.add(new ArrayList<>(lst));
			lst.clear();
			tempMap.clear();
		}

		return returnValue;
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
		long IPartOne, IPartTwo = 0;
		if (id.equals("*")) {
			IPartOne = System.currentTimeMillis();
		} else {
			IPartOne = extractNumberIfDigitsStar(id);
		}
		if (IPartOne == 0)
			IPartTwo = 1;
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
