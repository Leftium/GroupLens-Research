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

package org.grouplens.mobile.library.mconsoleform;

import javax.microedition.lcdui.*;

/**
 * console is a ready-to-use J2ME console that sends outputs to Form as well as System.out.
 * It is like a System.out.println() that will print to a MIDlet's screen, too.
 * 
 * @author      John Murphy
 * @version     1.0
 */ 
public class ConsoleForm extends Form {
	private static ConsoleForm consoleInstance;
	
	private static int maxSize;
	
	private ConsoleForm() {
		super("Console");
	}
	
		
   /**
    * Gets the one instance of console; create it if it doesn't exist.
    * (Singleton pattern)
    */
	public static synchronized ConsoleForm getInstance() {
		maxSize = 20;
		if (consoleInstance == null)
		{
			consoleInstance = new ConsoleForm();
		}
		return consoleInstance;
	}
	
	public static synchronized ConsoleForm getInstance(int _maxSize) {
		maxSize = _maxSize;
		if (consoleInstance == null)
		{
			consoleInstance = new ConsoleForm();
		}
		return consoleInstance;
	}
	
   /**
    * Print a message to the console as well as System.out. A label identifies the output.
    * Note new messages are inserted at the *top* of the form!! (So they are immediately visible.)
    * 
    * @param strlabel  label to identify output
    * @param text      the text to output
    */
	public synchronized void println(String strlabel, String text) {
		if (strlabel != null) {
			System.out.println(strlabel + ": ");
		}
		System.out.println(text);
		
		insert(0, new StringItem(strlabel, text));
		
		while(size() > maxSize) delete(size() - 1);
		
	}
	
	/**
    * Print a message to the console as well as System.out. No label.
    * 
    * @param text  the text to output
    */
	public void println(String text) {
		println(null, text);
	}
	
	/**
    * Clear the console.
    */
	public synchronized void  clear() {
		for (int i=size(); i > 0; i--) {
			delete(0);
		}
	}
} //consoleForm

