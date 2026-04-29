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
 
package org.grouplens.mobile.library.mgps;

import java.util.Timer;

import com.motorola.iden.position.*;

import org.grouplens.mobile.library.mgps.*;
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*;

/**
 * GpsLibrary simplifies interaction with Motorola's position library.
 * It is used to get GPS fixes from GPS-enabled Motorola phones.
 *
 * @author      John Murphy
 * @version     1.0
 */ 
public class GpsLibrary implements GpsListener, ThreadTaskExceptionListener {
	
	private static GpsLibrary gpsLibraryInstance;
	
	private ThreadTaskConsumer ttConsumer;
		
	// trying to use a SimpleCollection causes illegal monitor state exeptions..
	private static SynchronizedQueue gpsThreadTaskQueue;
	private static GpsListener gListener;
	private static ThreadTaskExceptionListener ttel;
	
	// used for scheduling GPS fixes at regular intervals
	private String mode = "";
	private long lastFixMillis = 0;
	private long period = -1;  
		
	private GpsLibrary()
	{		
		ttConsumer = new ThreadTaskConsumer(ttel, gpsThreadTaskQueue, "mGPS");
	}
	
   /**
    * Gets an instance of the GPS library. (Singleton pattern)
    *
    * @param  _gListener           handles the results of a successful GPS fix
    * @param  _ttel                handles the results of an unsuccessful GPS fix
	 * @param  _gpsThreadTaskQueue  source of GpsThreadTasks
    *
    * @return  the singleton instance of the library
    */
	public static synchronized GpsLibrary getInstance(GpsListener _gListener, ThreadTaskExceptionListener _ttel)
	{
		gListener = _gListener;
		ttel = _ttel;
		gpsThreadTaskQueue = new SynchronizedQueue(1);
		gpsLibraryInstance = new GpsLibrary();

		return gpsLibraryInstance;
	}
	
	/**
	 * Initiates a request for a GPS fix using mode as the connection parameters.
	 * (See Motorola position API for more info.)
    *
    * @param  mode  the GPS connection parameters. (example: "delay=high;fix=extended")
    */	
	public void getFix( String mode ) {
		getFix(mode, -1);
	}
	
	/**
	 * Initiates a request for a GPS fix using mode as the connection parameters.
	 * (See Motorola position API for more info.)
    *
    * @param  mode    the GPS connection parameters. (example: "delay=high;fix=extended")
    * @param  period  the time between fixes in seconds
    */	
	public void getFix( String mode, long period ) {
		this.period = period * 1000;
		this.mode = mode;
		if (gpsThreadTaskQueue.empty()) {
			lastFixMillis = System.currentTimeMillis();
			gpsThreadTaskQueue.push(new GpsThreadTask( this, mode));
		}
	}
	
	/**
    * Ends the ThreadTaskConsumer; releases all resources
    */	
	public void shutdown() {
		ttConsumer.shutdown();
	}
	
	/**
	 * Intercept the gpsResponse to queue another request if period is > 0
	 * send the fix to the true listener, first.
	 */
	public void gpsResponse(GpsThreadTask gtt) {
		gListener.gpsResponse(gtt);
		
		if (period >= 0) {
			try {
				long sleepTime = period - (System.currentTimeMillis() - lastFixMillis);
				// System.out.println("sleeping:" + sleepTime);
				if (sleepTime > 0) Thread.sleep(sleepTime );
   			
   			if (gpsThreadTaskQueue.empty()) {
   				lastFixMillis = System.currentTimeMillis();
   				gpsThreadTaskQueue.push( new GpsThreadTask(this, mode) );
   			}
   		} catch (Exception e) {
   			ttel.threadTaskException(e, gtt);
   		}
   	}
	} //gpsResponse
	
	/**
	 * Intercept the threadTaskException to ensure a new GPS request is queued
	 * send the Exception to the true listener, then.
	 */
	public void threadTaskException(Exception e, ThreadTask tt) {
		
		if ((period >= 0) && gpsThreadTaskQueue.empty() )
			lastFixMillis = System.currentTimeMillis(); {
   		gpsThreadTaskQueue.push( new GpsThreadTask(this, mode) );
   	}
		ttel.threadTaskException(e, tt);
	} //ThreadTaskException
} // GpsLibrary


