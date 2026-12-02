package com.week4.day3.multithreadingasn.deadlock;


// I wrote this one.
public class Resources {
	
	private int thingToModify = 0;
	
	synchronized void doThing1(boolean firstIter) {
		try {
			Thread.sleep(100);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		System.out.println(Thread.currentThread().getName() + " is doing thing 1!");
		thingToModify+=1;
	}

}
