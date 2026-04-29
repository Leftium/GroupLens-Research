/**
 * mSettingsExample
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

package org.grouplens.mobile.library.examples.msettings;

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

import java.io.*;
import javax.microedition.io.*;

import org.grouplens.mobile.library.msettings.*; 
import org.grouplens.mobile.library.mconsoleform.*; 

/**
 * SettingsExample demonstrates use of the mSettings library
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class SettingsExample extends MIDlet implements CommandListener {
	private Display theDisplay = Display.getDisplay(this);
	private ConsoleForm console = ConsoleForm.getInstance();
	
	// LIBRARYCALL
	// This call gets an instance of the mSettings library; initializing it if needed.
	private Settings theSettings = Settings.getInstance();;

	// This is a form that is defined in another file
	// This was done to keep the MIDlet code clean
	private ChangeSettingForm theChangeSettingForm = new ChangeSettingForm(this);
	
	private Command cmdSet = new Command ("Set", Command.SCREEN, 2);
	
	public SettingsExample() {	
		// LIBRARYCALL
		// Library method to define the default settings. This method sets the value only if
   	// the named setting does not exist in flash memory, yet.
   	theSettings.initialize("setting",        // The name of the persistent variable
   	                       "default value"); // The default value
   	
   	// LIBRARYCALL (mconsole; not msettings)
   	// the console can be set up to accept a command like this:
   	console.addCommand(cmdSet);
   	console.setCommandListener(this);   	
   	
   	// LIBRARYCALL   	
   	try { console.println("Current value of setting:", theSettings.get("setting")); }
   		catch (Exception e) { console.println("!E:" + e); }		
	}

	public void commandAction(Command cmd, Displayable disp) {
		try {
			// If "Set" is pressed, change the display to show theChangeSettingForm
   		if (cmd == cmdSet) {
   			theDisplay.setCurrent(theChangeSettingForm);
   		}
   		// If "OK" is pressed from the ChangeSettingForm:
   		// Change the value of the setting
   		// Display the console again
   		else if (cmd == ChangeSettingForm.cmdOK) {
   			// LIBRARYCALL   			
				theSettings.set("setting",
				                // sets the persistent variable named "setting"
				                ChangeSettingForm.tField.getString() );
				                // The new value is taken from the contents of the TextField in the ChangeSettingForm
				console.println("Current value of setting:\n" + theSettings.get("setting"));	
				theDisplay.setCurrent(console);
      	}
      	// If "Cancel" is pressed from the ChangeSettingForm:
   		// Just display the console again
      	else if (cmd == ChangeSettingForm.cmdCancel) {
				theDisplay.setCurrent(console);
      	}
   	} catch (Exception e) { console.println("!E:" + e); }
	}
	
	public void startApp() {
		// the console won't be displayed without this line!
		theDisplay.setCurrent(console);
	}
	
	public void pauseApp() {
	}
	
	public void destroyApp(boolean unconditional) {
	}
		
} // class SettingMidlet

