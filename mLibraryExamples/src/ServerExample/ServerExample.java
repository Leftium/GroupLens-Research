/**
 * mServerExample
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

package org.grouplens.mobile.library.examples.mserver;

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

import java.io.*;
import javax.microedition.io.*;

import org.grouplens.mobile.library.mserver.*; 
import org.grouplens.mobile.library.threadtask.*;
import org.grouplens.mobile.library.synchronizedqueue.*; 
import org.grouplens.mobile.library.mconsoleform.*; 

/**
 * ServerExample demonstrates use of the mServer library
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class ServerExample extends MIDlet implements CommandListener, ServerListener, ThreadTaskExceptionListener
{
	protected Display theDisplay = Display.getDisplay(this);
	
	// This line allows you to use the console for output
	protected ConsoleForm console = ConsoleForm.getInstance();
	
	protected Command cmdEnable = new Command ("Enable", Command.SCREEN, 2);
	protected Command cmdClear = new Command ("Clear", Command.SCREEN, 2);
	
	protected ServerLibrary serverLibrary;
	
	protected boolean initDone = false;
	
	public ServerExample() {
	}
	
	protected void init(boolean inEmulation) {
		System.out.println(inEmulation);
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

		// LIBRARYCALL (mconsole)
		// Add commands and listener to the console
		// (The consoleForm class extends the Form class,
		// so all Form methods are valid)
		console.addCommand(cmdEnable);
		console.addCommand(cmdClear);
		console.setCommandListener(this);
		initDone = true;
	}
	
	public void startApp() {
		// show the console on the screen
		if (!initDone) init(false);
		theDisplay.setCurrent(console);
	}
	
	public void commandAction(Command cmd, Displayable disp) {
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
	}
	

		
			
	public void pauseApp() {
	}
	
	public void destroyApp(boolean unconditional) {
		// LIBRARYCALL
		// the server library must be properly shut down like so,
		// otherwise the MIDlet will have trouble exiting
		serverLibrary.shutdown();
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
		
	public void threadTaskException(Exception _e, ThreadTask tt) {
		try {
			throw _e;
		} catch (ServerThreadTaskException stte) {
			console.println("@NTTException:" + stte);
		} catch (ThreadTaskException tte) {
			console.println("@TTException:" + tte);
		} catch (Exception e) {
			console.println("@Exception:" + e);
		}
	}
		
} // class ServerExample

