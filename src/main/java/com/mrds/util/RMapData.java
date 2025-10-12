package com.mrds.util;

import java.util.concurrent.ConcurrentHashMap;

public class RMapData {

	private  ConcurrentHashMap<String, String> map = new ConcurrentHashMap<String, String>();

	public String getData(String key) {
		if(map.containsKey(key)) return map.get(key);
		else return "$-1\r\n";
	}

	public void setData(String key,String value) {
		this.map.put(key, value);
	}
	
	
	
}
