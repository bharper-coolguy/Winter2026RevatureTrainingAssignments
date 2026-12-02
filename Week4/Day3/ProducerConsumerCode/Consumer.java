package com.week4.day3.multithreadingasn.pc;

//Copilot generated, see ProducerConsumerMain.java for prompt.
public class Consumer extends Thread {

	private final ProducerConsumerMain.OneSlotBuffer buffer;

	// Constructor with the shared buffer
	public Consumer(ProducerConsumerMain.OneSlotBuffer buffer) {
		this.buffer = buffer;
	}

	@Override
	public void run() {
		// Just take the number from the buffer, print it, and notify with consumed (seems like overkill, but the code does work)
		for (int count = 1; count <= 5; count++) {
			int number = buffer.take();
			System.out.println("Consumer consumed: " + number);
			buffer.consumed();
		}
	}
}