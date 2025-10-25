package com.mrds.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class RXMapData {

	private static final Pattern STREAM_ID_PATTERN = Pattern.compile("^(?:\\d+-\\d+|\\d+-\\*|\\*)$");
	private ConcurrentHashMap<String, LinkedHashMap<String, LinkedHashMap<String, String>>> map = new ConcurrentHashMap<>();

	public LinkedHashMap<String, LinkedHashMap<String, String>> getData(String key) {
		return (this.map.containsKey(key)) ? this.map.get(key) : null;
	}

	public Boolean containsKey(String key) {
		return this.map.containsKey(key);
	}

	public String setData(String key, ArrayList<String> values) {
		
		String id = values.get(0);
		
		if(!STREAM_ID_PATTERN.matcher(id).matches()) return null;
		
		id = values.removeFirst();
		
		if (!this.map.containsKey(key))
			this.map.put(key, new LinkedHashMap<String, LinkedHashMap<String, String>>());

		if (!this.map.get(key).containsKey(id)) {
			// check the order before adding the id
			Entry<String, LinkedHashMap<String, String>> lastEntry = this.map.get(key).lastEntry();
			if(lastEntry != null) {
				String lastEntryKey = lastEntry.getKey();
				
				if(!validateIdKey(id, lastEntryKey)) return null;
			}
			this.map.get(key).put(id, new LinkedHashMap<String, String>());
		}
		populateValues(key, id, values);

		return id;
	}
	
	private static Boolean validateIdKey(String id,String key) {
		try {
			if(id.equals("*"))return true;
			
			String[] splitId = id.split("-");
			String[] splitKey = key.split("-");
			
			int KPartOne = Integer.parseInt(splitKey[0]);
			int IPartOne = Integer.parseInt(splitId[0]);
			if(IPartOne<KPartOne) return false;
			
			if(splitId[1].equals("*")) return true;
			
			int KPartTwo = Integer.parseInt(splitKey[1]);
			int IPartTwo = Integer.parseInt(splitId[1]);
			if((IPartTwo<KPartTwo)) return false;
			
		}catch (Exception e) {
			// TODO: handle exception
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
