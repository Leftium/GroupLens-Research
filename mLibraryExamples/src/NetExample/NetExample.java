/**
 * mNetExample
 * Copyright (C) 2004 John Murphy 
 *
 * This program is free software; you can redistribute it and/or 
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either
 * version 2 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of 
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
 */
 
package org.grouplens.mobile.library.examples.mnet;

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

import org.grouplens.mobile.library.examples.mnet.*;
import org.grouplens.mobile.library.mnet.*; 
import org.grouplens.mobile.library.mconsoleform.*; 
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*; 


/**
 * NetExample demonstrates the use of the mGPS library
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class NetExample extends  MIDlet implements NetListener, ThreadTaskExceptionListener 
{
	private Display theDisplay = Display.getDisplay(this);
	private ConsoleForm console = ConsoleForm.getInstance();
	
	NetLibrary netLibrary; 
		
	public NetExample() {
		// LIBRARYCALL
		// start up the mNet library!
		netLibrary = NetLibrary.getInstance
		             (
		             	 // the midlet handles responses from the mNet library
   	                this,
                      // the midlet handles exeptions from the mNet library
                      this,
                      // the address of the server (omit "http://")
                      "gibson.cs.umn.edu/murphy/mirrorserver/", 
                      // up to 50 requests may be queued
                      new SynchronizedQueue(50),
                      // this object is used as a factory to create new instances of HttpNetThreadTask
                      new HttpNetThreadTask(),
                      // the maximum # simultaneous network connections
                      // (should always be 2 on the i88s)
                      2
                   );
		String datastr;
		byte[] databytes;
		for(int i=0; i<10; i++) {
			console.println("MainThread.run: Making network request " + i);
			datastr = "NR" + i + ":DATA";
			databytes = datastr.getBytes();
			
			// LIBRARYCALL
			// ask the library for a network request.
			netLibrary.request("NR" + i,  // The request parameters (what is being requested?)
			          databytes  // The data, (if any)
			         );
		}
	}
	
	public void startApp() {
		theDisplay.setCurrent(console);
	}
	
	public void pauseApp() {
	}
	
	public void destroyApp(boolean unconditional) {
		// LIBRARYCALL
		// must shut down the library!
		// MIDlet cannot exit properly otherwise
		netLibrary.shutdown();
	}
	
	public void netResponse(NetThreadTask ntt) {
		console.clear();
		// LIBRARYCALL
		// retrieve data from the completed NetThreadTask
		// returns a byte[] array
		String toPrint = new String(ntt.getResponse()) + "[EOF]";
		console.println("MainThread.netResponse: server returned the following:\n" + toPrint);
	}
	
	public void threadTaskException(Exception _e, ThreadTask tt) {
		try {
			throw _e;
		} catch (NetThreadTaskException ntte) {
			console.println("@NTTException:" + ntte);
		} catch (ThreadTaskException tte) {
			console.println("@TTException:" + tte);
		} catch (Exception e) {
			console.println("@Exception:" + e);
		}
	}	
} // class NetExample

