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
 
package org.grouplens.mobile.library.mnet;

import org.grouplens.mobile.library.mnet.*;
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*;

/**
 * NetLibrary coordinates network transfers over the cellular network.
 *
 * @author      John Murphy
 * @version     1.0
 */
public class NetLibrary {
	
	private static NetLibrary netLibraryInstance;
		
	private static String address;
	// trying to use a SimpleCollection causes illegal monitor state exeptions..
	private static SynchronizedQueue netThreadTaskQueue;
	private static NetListener nListener;
	private static ThreadTaskExceptionListener ttel;
	private static NetThreadTask nttFactory;
	
	private static int numThreadTaskConsumers;
	private ThreadTaskConsumer[] ttConsumers;
		
	private NetLibrary()
	{
		ttConsumers = new ThreadTaskConsumer[numThreadTaskConsumers];
		for (int i=0; i<numThreadTaskConsumers; i++) {
			ttConsumers[i] = new ThreadTaskConsumer(ttel, netThreadTaskQueue, "TTConsumer" + i);
		}
	}
	
	/**
    * Get the singleton instance of NetLibrary; create it if it doesn't exist, yet.
    *
    * @param _nListener                  handles the successful executions of NetThreadTasks
    * @param _ttel                       handles the unsuccessful executions of NetThreadTasks
    * @param _address                    the address of the server
    * @param _netThreadTaskQueue         NetThreadTasks wait here until they are executed
    * @param _nttFactory                       produces NetThreadTask objects 
    * @param _numThreadTaskConsumers  number of consumers. Should be not be greater than  maximum number of simultaneous network connections.
    * 
    * @return  the singleton instance of the library
    */
	public static synchronized NetLibrary getInstance(NetListener _nListener, ThreadTaskExceptionListener _ttel, 
															        String _address, SynchronizedQueue _netThreadTaskQueue,
															        NetThreadTask _nttFactory, int _numThreadTaskConsumers )
	{
		nListener                 = _nListener;
		ttel                      = _ttel;
		netThreadTaskQueue        = _netThreadTaskQueue;
		address 						  = _address;
		nttFactory 					  = _nttFactory;
		numThreadTaskConsumers = _numThreadTaskConsumers;		
		netLibraryInstance = new NetLibrary();
		
		// System.out.println("Netlibrary()");
		// System.out.println(netThreadTaskQueue);

		return netLibraryInstance;
	}
	
	/**
    * Initiate a network request. Results are returned through the listeners.
    *
    * @param parameters  specifies the type of request that is being made to the server
    * @param dataToSend  a byte array of data to upload to the server 
    */	
	public void request( String parameters, byte[] dataToSend ) {
		netThreadTaskQueue.push(nttFactory.getNetThreadTask( address,  nListener,  parameters, dataToSend));
	}
	
	public void shutdown() {
		for (int i=0; i<numThreadTaskConsumers; i++) {
			ttConsumers[i].shutdown();
		}
	}
} // NetLibrary


