/**
 * mLibrary
 * Copyright (C) 2004 John Murphy
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */
 
package org.grouplens.mobile.library.threadtask;

import org.grouplens.mobile.library.synchronizedqueue.*;

/**
 * ThreadTaskConsumer coordinates the execution of ThreadTasks.
 *
 * @author      John Murphy
 * @version     1.0
 */
public class ThreadTaskConsumer implements Runnable {	
	
	private SimpleCollection threadTaskCollection;
	private ThreadTaskExceptionListener ttel;
	
	private String id;
	
	private boolean isPaused;
	private boolean quit = false;
	
	private boolean useServerSocketEmulationWorkAround = false;
	private boolean serverSocketEmulationWorkAroundDelay = false;

	public ThreadTaskConsumer(ThreadTaskExceptionListener ttel, SimpleCollection threadTaskCollection, String id)
	{
		this.id = id;
		this.ttel = ttel;
		this.threadTaskCollection = threadTaskCollection;
		this.useServerSocketEmulationWorkAround = false;
		this.serverSocketEmulationWorkAroundDelay = false;
		isPaused = false;
		new Thread(this).start();	
		// System.out.println("TTConsumer:start " + id);
	}

	public ThreadTaskConsumer(ThreadTaskExceptionListener ttel, SimpleCollection threadTaskCollection, String id,
	                          boolean useServerSocketEmulationWorkAround) {
      this.id = id;	                          	
		this.ttel = ttel;
		this.threadTaskCollection = threadTaskCollection;
		this.useServerSocketEmulationWorkAround = useServerSocketEmulationWorkAround;
		this.serverSocketEmulationWorkAroundDelay = useServerSocketEmulationWorkAround;
		isPaused = false;
		new Thread(this).start();
		// System.out.println("TTConsumer:start" + id);
	}
	
	/**
    * Causes the consumer to stop processing ThreadTasks.
    * (Does nothing if already paused.)
    */
	public void pause() {
		isPaused = true;
		synchronized(threadTaskCollection) {
			threadTaskCollection.notifyAll();
		}
	}
	
	/**
    * Causes the consumer to start processing ThreadTasks.
    * (Does nothing if not paused.)
    */
	public void resume() {
		isPaused = false;
		synchronized(threadTaskCollection) {
			threadTaskCollection.notifyAll();
		}
	}
	
  /**
    * Work-around to flakey serversocket emulation in Motorola SDK.
    * Gives the consumer to "permission" to process ThreadTasks.
    * The consumer will disable itself after processing the each ThreadTask.
    * When useServerSocketEmulationWorkAround is false, this method has no effect.
    */	
	public boolean enable() {
		if (serverSocketEmulationWorkAroundDelay) {
			serverSocketEmulationWorkAroundDelay = false;
			synchronized(threadTaskCollection) {
				threadTaskCollection.notifyAll();
			}
			return true;
		} else {
			return false;
		}
	}
	
	/**
    * ThreadTaskConsumer runs in a separate thread.
    */
	public void run() {
		ThreadTask ttask = null;
		//System.out.println("ThreadTaskConsumer.run A");
		while(!quit) {
			// System.out.println("ThreadTaskConsumer.run A " + id + " " + isPaused + threadTaskCollection.empty() + (useServerSocketEmulationWorkAround && serverSocketEmulationWorkAroundDelay) );
			// System.out.println(threadTaskCollection);
			if (isPaused || threadTaskCollection.empty() ||
			    (useServerSocketEmulationWorkAround && serverSocketEmulationWorkAroundDelay) ) {
				synchronized(threadTaskCollection) {
					try {
						threadTaskCollection.wait();
						// System.out.println("ThreadTaskConsumer.run B " + id + " " + isPaused + threadTaskCollection.empty() + (useServerSocketEmulationWorkAround && serverSocketEmulationWorkAroundDelay) );
					} catch (Exception e) {
						ttel.threadTaskException(e, ttask);
					}
				} //synchronized(threadTaskCollection)
			} else {
				//System.out.println("ThreadTaskConsumer.run C " + id + " " + isPaused + threadTaskCollection.empty() + (useServerSocketEmulationWorkAround && serverSocketEmulationWorkAroundDelay) );
				ttask = (ThreadTask)(threadTaskCollection.pop());
				// System.out.println("ThreadTaskConsumer.run D " + id + " " + isPaused + threadTaskCollection.empty() + (useServerSocketEmulationWorkAround && serverSocketEmulationWorkAroundDelay) );	
				try {
					// System.out.println("EXECUTE:" + id);
					ttask.execute();
					serverSocketEmulationWorkAroundDelay = true;
					ttask.setEndTime();
				} catch (Exception e2) {
					ttel.threadTaskException(e2, ttask);
				}
			}
		} //while(true)
	} //run()
	
	/**
    * Sets flag to end this thread
    */	
	public void shutdown() {
		quit = true;
	}
} //ThreadTaskConsumer