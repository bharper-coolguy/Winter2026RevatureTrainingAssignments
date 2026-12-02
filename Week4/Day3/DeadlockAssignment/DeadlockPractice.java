package com.week4.day3.multithreadingasn.deadlock;


// I just wrote this one myself.
public class DeadlockPractice {

	public static void main(String[] args) {
		Resources r1 = new Resources();
		Resources r2 = new Resources();
		Thread t1 = new Thread(()->{
			synchronized(r1) {
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				synchronized(r2) {
					// Should never execute
				}
			}
		});
		
		Thread t2 = new Thread(()->{
			synchronized(r2) {
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				synchronized(r1) {
					// Should never execute
				}
			}
		});
		
		System.out.println("Beginning execution!");
		
		t1.start();
		t2.start();
		
		try {
			t1.join();
			t2.join();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		// This code should never execute
		System.out.println("Execution of things 1 & 2 completed for both threads!");
		
	}

}
