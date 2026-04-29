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

import javax.microedition.lcdui.*;

import org.grouplens.mobile.library.mconsoleform.*; 
import org.grouplens.mobile.library.msettings.*;

/**
 * ChangeSettingForm is the screen for changing the value of a setting.
 * 
 * @author      John Murphy
 * @version     1.0
 */
class ChangeSettingForm extends Form
{	
	private ConsoleForm console = ConsoleForm.getInstance();
	public static Command cmdCancel = new Command ("Cancel", Command.SCREEN, 2);
	public static Command cmdOK     = new Command ("OK", Command.SCREEN, 2);
	
	public static TextField tField;
		
	ChangeSettingForm(CommandListener commandlistener) {
		super("Change setting");
		
		try {
			tField = new TextField("Enter new value:", "", 20, TextField.ANY);
		} catch (Exception e) { console.println("!E:" + e); }
		append(tField);
		   		   		
   	addCommand(cmdOK);
   	addCommand(cmdCancel);  		   
		
   	setCommandListener(commandlistener);
	}	
}