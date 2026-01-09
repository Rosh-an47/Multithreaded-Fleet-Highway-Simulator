package src.simulation;

import java.util.concurrent.locks.*;

public class HighwayCounter {
	private static int totalDistance = 0;
	private static final Lock lock = new ReentrantLock();

	public static void addDistanceUnsafe(int km) {
		int current = totalDistance;
		try{ 
			Thread.sleep(10); 
		}
		catch(InterruptedException e) 
		{ Thread.currentThread().interrupt(); }
		totalDistance = current + km;
	}

	public static void addDistanceSynchronized(int km) {
		lock.lock();
		try {
			int current = totalDistance;
			try { Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
			totalDistance = current + km;
		} finally {
			lock.unlock();
		}
	}

	public static int getTotalDistance() {
		lock.lock();
		try { return totalDistance; }
		finally { lock.unlock(); }
	}

	public static void reset() {
		lock.lock();
		try { totalDistance = 0; }
		finally { lock.unlock(); }
	}
}