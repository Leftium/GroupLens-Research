/**
 * mGpsExample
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
 
package org.grouplens.mobile.library.examples.mgps;

import java.util.Calendar;
import java.util.Date;
import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import com.motorola.iden.position.*;

import org.grouplens.mobile.library.examples.mgps.*;
import org.grouplens.mobile.library.mgps.*;
import org.grouplens.mobile.library.mconsoleform.*;  
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*; 

/**
 * GpsExample demonstrates the use of the mGPS library
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class GpsExample extends MIDlet implements GpsListener, ThreadTaskExceptionListener {
	private Display theDisplay = Display.getDisplay(this);
	
	// This line enables the console
	private ConsoleForm console = ConsoleForm.getInstance();
	
	private GpsLibrary gpsLibrary;
	private int numFixes = 0;
	
	public GpsExample() {
		// ONLY TWO STEPS INVOLVED TO GET A GPS FIX:
		
		// LIBRARYCALL
		// First, get an instance of the mGps library
		gpsLibrary = GpsLibrary.getInstance
		             (
		             	// this MIDlet will handle GPS results
		             	this,                     
		             	// this MIDlet will handle mLibrary exceptions
                     this
                   );

		console.println("MainThread.run: Requesting GPS fix");
		// LIBRARYCALL
		// Then ask for a fix. Easy! Eh?
		// the string parameter is the same as used by the Motorola position API when opening a GPS connection,
		// or getting a fix. Try searching the javadocs for "delay=low" to get more info!
		gpsLibrary.getFix("delay=low"); 
	}
	
	public void startApp() {
		// Simply sets the output console to show on the screen
		theDisplay.setCurrent(console);
	}
	
	public void pauseApp() {
	}
	
	public void destroyApp(boolean unconditional) {
		// LIBRARYCALL
		// mGPS must be shut down on exit
		// if this method is not called, the MIDlet will encounter problems exiting
		gpsLibrary.shutdown();
	}
	
	/**
    * Handles results from the mGPS library. Called whenever a GPS fix request successfully returns.
    *
    * @param gtt  The GpsThreadTask that is submitting its results
    */
	public void gpsResponse(GpsThreadTask gtt) {
		// LIBRARYCALL
		// First, ask for another fix.
		gpsLibrary.getFix("delay=low");
		
		// LIBRARYCALL
		// Next, get the AggregatePosition object from the GpsThreadTask.
		// The AggregatePosition object contains all the GPS data.
		// Refer to the Motorola iDEN Positon API for more information about how to use an AggregatePosition object
		AggregatePosition aggPos = gtt.getAggregatePosition();
		
		
		// Now, construct an output string with some of the contents of the AggregatePosition
		// The of count how many fixes we've received
		String output = "Fix #:" + ++numFixes + "\n";
		
		// The fix's timestamp, if available
		if (aggPos.hasTimeStamp()) {
			Calendar c = Calendar.getInstance();
			c.setTime( new Date( aggPos.getTimeStamp() ) );
	   	output += "Time: " + c.get(Calendar.HOUR_OF_DAY) + ":" + c.get(Calendar.MINUTE) + ":" + c.get(Calendar.SECOND) + "\n";
	   } else {
	   	output += "NO TIMESTAMP\n";
	   }	   
	   
	   // The lat & lon if available; otherwise return the serving cell tower's lat & lon prepended with '~' char's
	   if (aggPos.hasLatLon()) {
	   	output += aggPos.getLatitude(Position2D.DEGREES) + "\n" +
	   	          aggPos.getLongitude(Position2D.DEGREES);
	   } else {
	   	output += "~" + aggPos.getServingCellLatitude(Position2D.DEGREES) + "\n" +
	   	          "~" + aggPos.getServingCellLongitude(Position2D.DEGREES);
	   }
	   
	   // Clear the output console, so we can see the new output.
	   console.clear();
	   
	   // Print the output string we constructed		   			
		console.println("MainThread.gpsResponse: " + output);
		console.println("MainThread.run: Requesting GPS fix");
	} //gpsResponse
	
	
	/**
    * Handles errors from the mGPS library
    *
    * @param _e  The exception that was thrown.
    * @param tt  The ThreadTask where the exception was thrown.
    */
	public void threadTaskException(Exception _e, ThreadTask tt) {
		
		try {
			throw _e;
		} catch (GpsThreadTaskException gtte) {
			console.println("@NTTException:" + gtte);
		} catch (ThreadTaskException tte) {
			console.println("@TTException:" + tte);
		} catch (Exception e) {
			console.println("@Exception:" + e);
		}
		
	} //ThreadTaskException
	
} // class GpsExample

