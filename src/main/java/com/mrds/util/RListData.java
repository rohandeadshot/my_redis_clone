package com.mrds.util;

import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class RListData {

	private ConcurrentHashMap<String, ArrayList<String>> mapList = new ConcurrentHashMap<>();

	private ArrayList<String> getListData(String key) {
		if (this.mapList.containsKey(key))
			return this.mapList.get(key);
		return null;
	}

	public ArrayList<String> getData(String list, String start, String stop) {

		ArrayList<String> lst = this.getListData(list);
		if (lst == null) return null;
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

		Callable<String[]> task = () -> {
			String[] returnTaskValue = new String[2];
			ArrayList<String> tempList = this.getListData(list);
			if(timeout == 0.0) {
				while(true) {
					tempList = this.getListData(list);
					if(tempList == null) {
						Thread.sleep(50);
						continue;
					}
					if(tempList.size()>=1) {
						returnTaskValue[0] = list;
						returnTaskValue[1] = this.popElement(list);
						return returnTaskValue;
					}
				}
			} else {
				Long now  = System.currentTimeMillis();
				Long delay = now + (long)(timeout*1000); 
//				System.out.println("Current time : "+now);
//				System.out.println("Delay time : "+(delay-now)+" ms");
				while(true) {
					tempList = this.getListData(list);
					if(System.currentTimeMillis() > delay) {
						returnTaskValue[0] = null;
						returnTaskValue[1] = null;
						return returnTaskValue; 
					}
					if(tempList == null) {
						Thread.sleep(10);
						continue;
					}
					if(tempList.size()>=1) {
						returnTaskValue[0] = list;
						returnTaskValue[1] = this.popElement(list);
						return returnTaskValue;
					}
				}
			}
		};
		Future<String[]> future = executeor.submit(task);
		try {
			returnValue = future.get();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			executeor.shutdown();
		}

		return returnValue;
	}

	public String popElement(String list) {
		return (this.getListData(list).size()>=1)?this.getListData(list).removeFirst():null;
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

	public Integer setData(String list, ArrayList<String> value) {
		if (!this.mapList.containsKey(list))
			this.mapList.put(list, new ArrayList<String>());
		this.mapList.get(list).addAll(returnElements(value));
		return this.mapList.get(list).size();
	}

	public Integer setData(ArrayList<String> value, String list) {
		if (!this.mapList.containsKey(list))
			this.mapList.put(list, new ArrayList<String>());
		this.mapList.get(list).addAll(0, returnElementsInversed(value));
		return this.mapList.get(list).size();
	}

	private ArrayList<String> returnElements(ArrayList<String> args) {
		ArrayList<String> lst = new ArrayList<>();
		for (int i = 1; i < args.size(); i++) {
			lst.add(args.get(i));
		}
		return lst;
	}

	private ArrayList<String> returnElementsInversed(ArrayList<String> args) {
		ArrayList<String> lst = new ArrayList<>();
		for (int i = args.size() - 1; i >= 1; i--) {
			lst.add(args.get(i));
		}
		return lst;
	}
}
