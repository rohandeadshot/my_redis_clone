package com.mrds.util;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class RListData {

	private ConcurrentHashMap<String, ArrayList<String>> mapList = new ConcurrentHashMap<>();

	private ArrayList<String> getListData(String key) {
		if (this.mapList.containsKey(key))
			return this.mapList.get(key);
		return null;
	}

	public ArrayList<String> getData(String list, String start, String stop) {

		ArrayList<String> lst = this.getListData(list);
		if (lst == null)
			return null;
		Integer startIndex = Integer.parseInt(start);
		Integer stopIndex = Integer.parseInt(stop);
		if (stopIndex > lst.size()) {
			stopIndex = lst.size() - 1;
		}
		if (startIndex < 0) {
			startIndex = lst.size() + startIndex;
			if (startIndex < 0)
				startIndex = 0;
		}
		if (stopIndex < 0) {
			stopIndex = lst.size() + stopIndex;
			if (stopIndex < 0)
				stopIndex = 0;
		}
		ArrayList<String> elements = new ArrayList<>();
		for (int i = startIndex; i <= stopIndex; i++) {
			elements.add(lst.get(i));
		}
		return elements;
	}

	public String[] blPopElement(String list, String time) {
		String []returnValue= new String[2];
		Double timeout = Double.parseDouble(time);
		
		ExecutorService executeor = Executors.newSingleThreadExecutor();

		Runnable task = () -> {
			if(this.getListData(list).size()>=1) {
				returnValue[0] = list;
				returnValue[1] = this.popElement(list);
			}
			if(timeout == 0) {
				while(true) {
					if(this.getListData(list).size()>=1) {
						returnValue[0] = list;
						returnValue[1] = this.popElement(list);
					}
				}
			} else {
				long now = System.currentTimeMillis();
				long delay = now + (long)(timeout * 1000);
				System.out.println("current time : " + now);
				System.out.println("deley time : "+ delay);
				while(true) {
					if(System.currentTimeMillis() == delay) {
						returnValue[0] = null;
						returnValue[1] = null;
						System.out.println("current time : " + System.currentTimeMillis());
						System.out.println("deley time : "+ delay);
						break; 
					}
					if(this.getListData(list).size()>=1) {
						returnValue[0] = list;
						returnValue[1] = this.popElement(list);
					}
				}
			}
		};
		try {
			executeor.submit(task);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			executeor.shutdown();
		}

		return returnValue;
	}

	public String popElement(String list) {
		return this.getListData(list).removeFirst();
	}

	public String[] popElements(String list, String num) {
		Integer removalCount = Integer.parseInt(num);
		String[] arrElements = new String[removalCount];

		for (int i = 0; i < removalCount; i++) {
			arrElements[i] = this.getListData(list).removeFirst();
		}
		return arrElements;
	}

	public Integer getListLength(String list) {
		if (!this.mapList.containsKey(list))
			return 0;
		return this.getListData(list).size();
	}

	public Integer setData(String list, String[] value) {
		if (!this.mapList.containsKey(list))
			this.mapList.put(list, new ArrayList<String>());
		this.mapList.get(list).addAll(returnElements(value));
		return this.mapList.get(list).size();
	}

	public Integer setData(String[] value, String list) {
		if (!this.mapList.containsKey(list))
			this.mapList.put(list, new ArrayList<String>());
		this.mapList.get(list).addAll(0, returnElementsInversed(value));
		return this.mapList.get(list).size();
	}

	private Long convertToMillis(Double time) {
		Long millis = 0l;
		millis = (long)(time * 1000);
		return millis;
	}
	
	private ArrayList<String> returnElements(String[] args) {
		ArrayList<String> lst = new ArrayList<>();
		for (int i = 2; i < args.length; i++) {
			lst.add(args[i]);
		}
		return lst;
	}

	private ArrayList<String> returnElementsInversed(String[] args) {
		ArrayList<String> lst = new ArrayList<>();
		for (int i = args.length - 1; i >= 2; i--) {
			lst.add(args[i]);
		}
		return lst;
	}
}
