package com.mrds.util;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class RListData {
	
	private ConcurrentHashMap<String,ArrayList<String>> mapList = new ConcurrentHashMap<>();
	
	public ArrayList<String> getListData(String key) {
		if(this.mapList.containsKey(key)) return this.mapList.get(key);
		return null;
	}
	
	public Integer setData(String list,String value) {
		this.mapList.get(list).add(value);
		return this.mapList.get(list).size();
	}
}
