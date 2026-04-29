/**
 * MotoGPS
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

package org.grouplens.mobile.application.motogps;


import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.io.*;

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.io.*;

import com.motorola.iden.position.*;

import org.grouplens.mobile.library.mgps.*;
import org.grouplens.mobile.library.mnet.*;
import org.grouplens.mobile.library.mserver.*;  
import org.grouplens.mobile.library.msettings.*; 

import org.grouplens.mobile.library.mconsoleform.*;
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*; 

import org.grouplens.mobile.application.motogps.*;

/**
 * MotoGPS demonstrates use of the mLibrary
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class MotoGPS extends MIDlet implements CommandListener, GpsListener, NetListener, ThreadTaskExceptionListener, ServerListener {
	public final static String[] gpsModes = {"delay=no", "delay=low", "delay=low;fix=extended", "delay=high", "delay=high;fix=extended"};
	
	protected Display theDisplay = Display.getDisplay(this);
	protected ConsoleForm console = ConsoleForm.getInstance();
	
	protected Settings theSettings;
	protected GpsLibrary gpsLibrary;
	protected NetLibrary netLibrary;
	protected ServerLibrary serverLibrary;  
	
	protected SetupForm theSetupForm;
	
	protected Command cmdEnable = new Command ("Enable", Command.SCREEN, 2);	
	protected Command cmdClear = new Command ("Clear", Command.SCREEN, 2);
	protected Command cmdSetup = new Command ("Setup", Command.SCREEN, 2);
	
	protected boolean initDone = false;
		
	public MotoGPS() {
	}
	
	protected void init(boolean inEmulation) {
		console.setTitle("MotoGPS 1.0");
		
		// LIBRARYCALL
		// This call gets an instance of the mSettings library; initializing it if needed.
		theSettings = Settings.getInstance();   	                          	                       
		
   	// LIBRARYCALL
		// Library method to define the default settings. This method sets the value only if
   	// the named setting does not exist in flash memory, yet.
   	theSettings.initialize("id",        // The name of the persistent variable
   	                       "default id");  // The default value
   	theSettings.initialize("freq",      // The name of the persistent variable
   	                       "30");       // The default value
   	theSettings.initialize("mode",      // The name of the persistent variable
   	                       "0");        // The default value
   	theSettings.initialize("tag",       // The name of the persistent variable
   	                       "");         // The default value   	                       
   	theSettings.initialize("note",      // The name of the persistent variable
   	                       "");         // The default value
   	                       
		// This is a form that is defined in another file
		// This was done to keep the MIDlet code clean
		theSetupForm = new SetupForm(this);
   	
   	// LIBRARYCALL (mconsole; not msettings)
   	// the console can be set up to accept a command like this:
   	console.addCommand(cmdEnable);
   	console.addCommand(cmdClear);
   	console.addCommand(cmdSetup);
   	console.setCommandListener(this);
   	
   	// LIBRARYCALL
		// start up the mNet library!
   	netLibrary = NetLibrary.getInstance
		             (
		             	 // the midlet handles responses from the mNet library
   	                this,
                      // the midlet handles exceptions from the mNet library
                      this,
                      // the address of the server (omit "http://")
                      "gibson.cs.umn.edu/murphy/mserver/", 
                      // "gibson.cs.umn.edu/murphy/mirrorserver/",
                      // up to 50 requests may be queued
                      new SynchronizedQueue(50),
                      // this object is used as a factory to create new instances of MotoGpsNetThreadTask
                      new MotoGpsNetThreadTask(),
                      // the maximum # simultaneous network connections
                      // (should always be 2 on the i88s)
                      2
                   );
   	
   	
   	// LIBRARYCALL
		// Getting an instance of the serverLibrary actually starts it, as well.
		serverLibrary = ServerLibrary.getInstance
							 (
 							 	 // this class handles serverThreadTask results
 							 	 this,
                         // this class also handles serverThreadTask errors
                         this,
                         // create a queue of maximum size 50
                         new SynchronizedQueue(50),
                         // the port # to listen on
                         2004,
                         // the number of simultaneous serversocket connections possible
                         2,
                         // emulation work-around mode
                         // set this to true if running in SDK emulator
                         // this causes the Library to disable itself each time
                         // after executing one serverThreadTask
                         // to enable, call the enable method of the library
                         inEmulation
                      );
                     

   	try {
   		
      	// LIBRARYCALL
   		// First, get an instance of the mGps library
   		gpsLibrary = GpsLibrary.getInstance
   		             (
   		             	// this MIDlet will handle GPS results
   		             	this,                     
   		             	// this MIDlet will handle mLibrary exceptions
                        this
                      );
   		
   		// LIBRARYCALL
   		// get the mode from the settings
   		// the mode is the same as used by the Motorola position API when opening a GPS connection,
   		// or getting a fix. Try searching the javadocs for "delay=low" to get more info!
   		String mode = gpsModes[Integer.parseInt(theSettings.get("mode"))];

   		// LIBRARYCALL
   		// Then ask for a fix. Easy! Eh?
   		// The second parameter is the time between fixes
   		gpsLibrary.getFix(mode, Integer.parseInt(theSettings.get("freq")));
   		
   		
   	} catch (Exception e) { console.println("!E:" + e); }

	} //MotoGPS()
	
	public void startApp() {
		if (!initDone) init(false);
		// the console won't be displayed without this line!
		theDisplay.setCurrent(console);
	}
	
	public void pauseApp() {
	}
	
	public void destroyApp(boolean unconditional) {
		gpsLibrary.shutdown();
		netLibrary.shutdown();
		serverLibrary.shutdown();
	}
	
	/**
    * Handles commands
    */
	public void commandAction(Command cmd, Displayable disp) {
		try {
			if (cmd == cmdEnable) {
      		console.println("Server Enabled");
      		// LIBRARYCALL
      		// This enables the server if in emulation-work-around mode and the server is disabled
      		// Has no effect, otherwise
      		// Note the server is disabled in the sense no new requests are taken from the queue
      		// A ServerThreadTask that has started will continue executing
   			serverLibrary.enable();
      	}
      	else if (cmd == cmdClear) {
				console.clear();
   		}
			// If "Setup" is pressed, change the display to show theSetupForm
   		else if (cmd == cmdSetup) {
   			SetupForm.noteField.setString(theSettings.get("note"));
   			theDisplay.setCurrent(theSetupForm);
   		}
   		// If "OK" is pressed from the SetupForm:
   		// Change the value of the setting
   		// Display the console again
   		else if (cmd == SetupForm.cmdOK) {
   			// LIBRARYCALL   			
				theSettings.set("id",
				                // sets the persistent variable named "id"
				                SetupForm.idField.getString() );
				                // The new value is taken from the contents of the TextField in the SetupForm
				theSettings.set("freq",
				                // sets the persistent variable named "freq"
				                SetupForm.freqField.getString() );
				                // The new value is taken from the contents of the TextField in the SetupForm
				                
				theSettings.set("mode",
									 // sets the persistent variable named "mode"
									 Integer.toString(SetupForm.modeChoice.getSelectedIndex()));
									 // The new value is taken from the contents of the Choice in the SetupForm
				theSettings.set("tag",
				                // sets the persistent variable named "tag"
				                SetupForm.tagField.getString() );
				                // The new value is taken from the contents of the TextField in the SetupForm

				theSettings.set("note",
				                // sets the persistent variable named "note"
				                SetupForm.noteField.getString() );
				                // The new value is taken from the contents of the TextField in the SetupForm				                				                
				
				// update the mGps library with the new settings
				gpsLibrary.getFix(gpsModes[Integer.parseInt(theSettings.get("mode"))],
				                  Integer.parseInt(theSettings.get("freq")));
				theDisplay.setCurrent(console);
      	}
      	// If "Cancel" is pressed from the SetupForm:
   		// Reset any changes and go back to the console
      	else if (cmd == SetupForm.cmdCancel) {
      		SetupForm.idField.setString(theSettings.get("id"));
   			SetupForm.freqField.setString(theSettings.get("freq"));
   			SetupForm.modeChoice.setSelectedIndex(Integer.parseInt(theSettings.get("mode")), true);
   			SetupForm.tagField.setString(theSettings.get("tag"));
   			SetupForm.noteField.setString(theSettings.get("note"));
   			
				theDisplay.setCurrent(console);
      	}
   	} catch (Exception e) { console.println("!E:" + e); }
	} //commandAction
	
	/**
    * Handles results from the mGPS library. Called whenever a GPS fix request successfully returns.
    *
    * @param gtt  The GpsThreadTask that is submitting its results
    */
	public void gpsResponse(GpsThreadTask gtt) {		
		// LIBRARYCALL
		// Next, get the AggregatePosition object from the GpsThreadTask.
		// The AggregatePosition object contains all the GPS data.
		// Refer to the Motorola iDEN Positon API for more information about how to use an AggregatePosition object
		AggregatePosition aggPos = gtt.getAggregatePosition();
		
		StringBuffer data = new StringBuffer(1024);
		
		
		// form the chunk of data we wish to send
		try {
   		data.append("hPhoneID=" + theSettings.get("id"));
   		if (aggPos.hasLatLon()) data.append("&hLatitudeM=" + aggPos.getLatitude());
   		if (aggPos.hasLatLon()) data.append("&hLongitudeM=" + aggPos.getLongitude());
   		if (aggPos.hasLatLonAccuracy()) data.append("&hLatLonAccuracy=" + aggPos.getLatLonAccuracy());
   		if (aggPos.hasServingCellLatLon()) data.append("&hServingCellLatitudeM=" + aggPos.getServingCellLatitude());
   		if (aggPos.hasServingCellLatLon()) data.append("&hServingCellLongitudeM=" + aggPos.getServingCellLongitude());	
   		data.append("&hRequestTime=" + gtt.getStartTime());
   		if (aggPos.hasTimeStamp()) data.append("&hTimeStamp=" + aggPos.getTimeStamp());
   		data.append("&hSendTime=" + System.currentTimeMillis());
   		if (aggPos.hasAltitude()) data.append("&hAltitude=" + aggPos.getAltitude());
   		if (aggPos.hasAltitudeUncertainty()) data.append("&hAltitudeUncertainty=" + aggPos.getAltitudeUncertainty());
   		if (aggPos.hasSpeed()) data.append("&hSpeed=" + aggPos.getSpeed());
   		if (aggPos.hasSpeedUncertainty()) data.append("&hSpeedUncertainty=" + aggPos.getSpeedUncertainty());
   		if (aggPos.hasTravelDirection()) data.append("&hTravelDirection=" + aggPos.getTravelDirection());
   		if (aggPos.hasNumberOfSatsUsed()) data.append("&hNumberOfSatsUsed=" + aggPos.getNumberOfSatsUsed());
   		if (aggPos.hasResponseCode()) data.append("&hResponseCode=" + aggPos.getResponseCode());
   		// data.append("&hStatus=") =
   		if (aggPos.hasAssistanceUsed()) data.append("&hAssistanceUsed=" + aggPos.getAssistanceUsed());
   		data.append("&hRequest=" + gtt.getMode());
   		data.append("&hTag=" + theSettings.get("tag"));
   		data.append("&hNote=" + theSettings.get("note"));
   		theSettings.set("note", "");
   	} catch (Exception e) { console.println("!E:" + e); }
   	
   	
   	
   	System.out.println(data.toString());
	
		
		// LIBRARYCALL
		// ask the library for a network request.
		netLibrary.request("submit",                    // The request parameters (what is being requested?)
		                    data.toString().getBytes()  // The data, (if any)
		                  );
		                  
		                  
	
		String output = "";
		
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
		console.println("MotoGPS.gpsResponse: " + output);
	} //gpsResponse
	
	public void netResponse(NetThreadTask ntt) {
		console.clear();
		// LIBRARYCALL
		// retrieve data from the completed NetThreadTask
		// returns a byte[] array
		String toPrint = new String(ntt.getResponse()) + "[EOF]";
		console.println("MainThread.netResponse: server returned the following:\n" + toPrint);
	}
	
	public void serverResponse(ServerThreadTask stt) {
	   // These variables are declared here so they will exist outside the "try" block
	   // They are all set to null, otherwise the compiler complains that these variables may
	   // have been used without being initialized.
   	InputStream is = null;
   	InputStreamReader r = null;
   	
   	OutputStream os = null;
   	OutputStreamWriter w = null;
   	
   	String message = null;
		StringBuffer sb = null;	
   	
   	// LIBRARYCALL
   	// First, get the StreamConnection from the ServerTaskThread
   	// This StreamConnection is the one that was opened by the Serversocket 
   	// (the one that "looked up" the server's IP)
   	StreamConnection sc = stt.getStreamConnection();
   	
		try {
			// open up io streams/writers
			// standard Java/J2ME fare
			is = sc.openInputStream();
			r = new InputStreamReader(is);
			
			os = sc.openOutputStream();
   		w = new OutputStreamWriter(os);
   	
   		// read the input stream until we find a carriage return or newline character
   		sb = new StringBuffer();
   		boolean end = false;
   		int i;
   		char c;
   		while( (( i = r.read() ) != -1 ) && (! end))
   		{
   			c = ( char )i;
   			if (c == '\r' || c == '\n')
   			{
   				end = true;
   			}
   			sb.append( c );
   			console.println("Read:" + sb.toString());
   		}
   	   
   		// respond with a message received message
   		w.write("THX");
   
   		message = sb.toString();
   		
   		// Do something with the message here!!!
   		// I just echo the results to the console
   		console.println("Server Response:");
   		console.println(message);
   
   	} catch (Exception e) {
			console.println("@Exception:" + e);
		} finally {
			// close all of the streams and prepare for a new connection
			// io sockets/streams/etc should always be closed
			// they should be in a "finally" block to ensure they are always closed;
			try {
				if (w != null) w.close();
   			if (os != null) os.close();
   			if (is != null) is.close();
   			if (sc != null) sc.close();
   			
   			// LIBRARYCALL
            // put another serverThreadTask on the queue
            // to replace the one that just came back
				serverLibrary.acceptAndOpen();
				
   		} catch (Exception e) {
				console.println("@Exception:" + e);
			}
   	}
   }
	
	
	/**
    * Handles errors from the mGPS library
    *
    * @param _e  The exception that was thrown.
    * @param tt  The ThreadTask where the exception was thrown.
    */
	public void threadTaskException(Exception _e, ThreadTask tt) {
		
		try {
			throw _e;
		} catch (ServerThreadTaskException stte) {
			console.println("@STTException:" + stte);
		} catch (GpsThreadTaskException gtte) {
			console.println("@GTTException:" + gtte);
			// try to get the fix, again
			try {
				tt.execute();
			} catch (Exception e) {
				// this will catch any future exceptions, too
				threadTaskException(_e, tt);
			}
		} catch (NetThreadTaskException ntte) {
			console.println("@NTTException:" + ntte);
		} catch (ThreadTaskException tte) {
			console.println("@TTException:" + tte);
		} catch (Exception e) {
			console.println("@Exception:" + e);
		}
		
	} //ThreadTaskException
	
} // class MotoGPS

