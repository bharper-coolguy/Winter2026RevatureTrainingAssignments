package com.week4.day3.multithreadingasn.pc;

//Copilot generated, see ProducerConsumerMain.java for prompt.
public class Producer extends Thread {

	private final ProducerConsumerMain.OneSlotBuffer buffer;

	// Constructor with the shared buffer
	public Producer(ProducerConsumerMain.OneSlotBuffer buffer) {
		this.buffer = buffer;
	}

	@Override
	public void run() {
		//Produce numbers, the buffer's put method ensures that it waits for the consumer.
		for (int number = 1; number <= 5; number++) {
			buffer.put(number);
		}
	}
}