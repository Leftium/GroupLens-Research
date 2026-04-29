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

package org.grouplens.mobile.library.mserver;

import org.grouplens.mobile.library.mserver.*;
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*;

/**
 * ServerLibrary provides access to the mLibrary's server socket routines.
 * It allows external programs to communicate with the MIDlet w/o polling.
 *
 * @author      John Murphy
 * @version     1.0
 */
public class ServerLibrary {
	
	private static ServerLibrary serverLibraryInstance;
		
	// trying to use a SimpleCollection causes illegal monitor state exeptions..
	private static SynchronizedQueue serverThreadTaskQueue;
	private static ServerListener gListener;
	private static ThreadTaskExceptionListener ttel;
	
	private static int port;
	private static int numThreadTaskConsumers;
	private ThreadTaskConsumer[] ttConsumers;
	
			
	private ServerLibrary(boolean useWorkAround)
	{
		ttConsumers = new ThreadTaskConsumer[numThreadTaskConsumers];
		for (int i=0; i<numThreadTaskConsumers; i++) {
			ttConsumers[i] = new ThreadTaskConsumer(ttel, serverThreadTaskQueue, "mServer" + i,useWorkAround);
			acceptAndOpen();
		}		
	}
	
   /**
    * Gets the singleton instance of the libary. Creates a new object if needed.
    *
    * @param _gListener              handles successful ServerThreadTasks
    * @param _ttel                   handles unsuccessful ServerThreadTasks
    * @param _serverThreadTaskQueue  the source of ServerThreadTasks
    *
    * @return the singleton instance of the library
    */	
	public static synchronized ServerLibrary getInstance(ServerListener _gListener, ThreadTaskExceptionListener _ttel, 
															 SynchronizedQueue _serverThreadTaskQueue, int _port, int _numThreadTaskConsumers,
															 boolean useWorkAround)
	{
		// System.out.println("ServerLibrary.getInstance: A");
   	gListener = _gListener;
   	ttel = _ttel;
   	serverThreadTaskQueue = _serverThreadTaskQueue;
   	port = _port;
   	numThreadTaskConsumers = _numThreadTaskConsumers;
   	serverLibraryInstance = new ServerLibrary(useWorkAround);
   	
   	// System.out.println("ServerLibrary.getInstance: B");
   	return serverLibraryInstance;
	}
	
	/**
    * Initiate an incoming connection on a socket.
    *
    * @param port  which port to wait on
    */		
	public void acceptAndOpen() {
		serverThreadTaskQueue.push(new ServerThreadTask( gListener, port));
	}
	
	/**
    * Stop starting new ServerThreadTasks
    */	
	public void pause() {
		for (int i=0; i<numThreadTaskConsumers; i++) {
			ttConsumers[i].pause();
		}
	}
	
	/**
    * Resume starting new ServerThreadTasks
    */
	public void resume() {
		for (int i=0; i<numThreadTaskConsumers; i++) {
			ttConsumers[i].resume();
		}
	}
	
	/**
    * Enable the consumer (work-around for flakey server sockets emulation in Motorola SDK )
    */
	public void enable() {
		System.out.println("ServerLib:enable");
		for (int i=0; i<numThreadTaskConsumers; i++) {
			if (ttConsumers[i].enable()) i = numThreadTaskConsumers;
		}
	}
	
	/**
    * Ends the ThreadTaskConsumer; releases all resources
    */	
	public void shutdown() {
		for (int i=0; i<numThreadTaskConsumers; i++) {
			ttConsumers[i].shutdown();
		}
	}
} // Server


