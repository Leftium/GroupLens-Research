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

import javax.microedition.lcdui.*;

import org.grouplens.mobile.library.mconsoleform.*; 
import org.grouplens.mobile.library.msettings.*;

import org.grouplens.mobile.application.motogps.*;

/**
 * SetupForm is the screen for changing the values of MotoGPS's settings.
 * 
 * @author      John Murphy
 * @version     1.0
 */
class SetupForm extends Form
{	
	private ConsoleForm console = ConsoleForm.getInstance();
	
	public static Command cmdCancel = new Command ("Cancel", Command.SCREEN, 2);
	public static Command cmdOK     = new Command ("OK", Command.SCREEN, 2);
	
	// LIBRARYCALL
	// This call gets an instance of the mSettings library; initializing it if needed.
	private Settings theSettings = Settings.getInstance();
	
	public static TextField   idField;
	public static TextField   freqField;
	public static ChoiceGroup modeChoice;
	public static TextField   tagField;
	public static TextField   noteField;
		
	SetupForm(CommandListener commandlistener) {
		super("Setup");
		
		// set initial form  values from settings
		try {
			idField = new TextField("Unique ID", theSettings.get("id"), 20, TextField.ANY);
			freqField = new TextField("Frequency", theSettings.get("freq"), 20, TextField.NUMERIC);
			
			// modeChoice
   		modeChoice = new ChoiceGroup("GPS mode", Choice.EXCLUSIVE, MotoGPS.gpsModes, null);
   		modeChoice.setSelectedIndex(Integer.parseInt(theSettings.get("mode")), true);
			
			tagField = new TextField("tag (multiple)", theSettings.get("tag"), 20, TextField.ANY);
			noteField = new TextField("note (1 time)", theSettings.get("note"), 20, TextField.ANY);
		} catch (Exception e) { console.println("!E:" + e); }
		
		append(idField);
		append(freqField);
		append(modeChoice);
		append(tagField);
		append(noteField);
		   		   		
   	addCommand(cmdOK);
   	addCommand(cmdCancel);  		   
		
   	setCommandListener(commandlistener);
	}
		
}