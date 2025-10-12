package com.mrds.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RMapData {

	private  ConcurrentHashMap<String, String> map = new ConcurrentHashMap<String, String>();

	public String getData(String key) {
		if(this.map.containsKey(key)) return this.map.get(key);
		else return "$5\r\n$-1\r\n";
	}

	public void setData(String key,String value) {
		this.map.put(key, value);
	}
	
	public void setData(String key,String value,String option,String time) {
		this.setData(key, value);
		ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
		
		Runnable task = () -> {
			if(this.map.containsKey(key)) this.map.remove(key);
		};
		long delay;
		if(option.equalsIgnoreCase("ex")) {
			delay = Long.parseLong(time);
			scheduler.schedule(task, delay, TimeUnit.SECONDS);
		} else if(option.equalsIgnoreCase("px")) {
			delay = Long.parseLong(time);
			scheduler.schedule(task, delay, TimeUnit.MILLISECONDS);
		}
		scheduler.shutdown();
		
	}
	
	
}
