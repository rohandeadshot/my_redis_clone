package com.mrds.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;

public class RXMapData {
	
	private  ConcurrentHashMap<String, LinkedHashMap<String,LinkedHashMap<String, String>>> map = new ConcurrentHashMap<>();
	
	public LinkedHashMap<String,LinkedHashMap<String, String>> getData(String key) {
		return (this.map.containsKey(key))? this.map.get(key): null;
	}
	
	public Boolean containsKey(String key) {
		return this.map.containsKey(key);
	}
	
	public String setData(String key,ArrayList<String> values) {
		String id = values.removeFirst();
		if(!this.map.containsKey(key)) 
			this.map.put(key, new LinkedHashMap<String,LinkedHashMap<String, String>>());
			
		if(!this.map.get(key).containsKey(id)) 
			this.map.get(key).put(id,new LinkedHashMap<String, String>());
		
		populateValues(key,id,values);
		
		return id;
	}
	
	private void populateValues(String sKey,String sId,ArrayList<String> values) {
		for(int i=0;i<values.size();i+=2) {
			this.map.get(sKey).get(sId).put(values.get(i), values.get(i+1));
		}
	}
}
