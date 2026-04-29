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
 
package org.grouplens.mobile.library.msettings;

import java.io.*;
import java.lang.Byte;
import java.util.Enumeration;
import java.util.Hashtable;
import javax.microedition.io.*;

/**
 * Settings stores persistent variables in the mobile
 * device's flash memory
 * Singleton class. 
 *
 * @author      John Murphy
 * @version     1.0
 */
public class Settings {
	private static Settings settingsInstance;
	
	private Hashtable settingsHash;
	
	final private String delimiter = "\30";
				
	private Settings()
	{
		settingsHash = new Hashtable(20);
		initHash();
	}
	
	public static synchronized Settings getInstance()
	{
		try {
			if(settingsInstance == null) {
				settingsInstance = new Settings();
			}
		} catch (Exception e) {
			System.out.println(e);
		} 	
		
		return settingsInstance;
	}
	
	/**
    * Sets the initial value for the setting. Has no effect if setting already exists in in flash memory.
    *
    * @param settingsName  The name of the setting
    * @param defaultValue  The default value of the setting
    */
	public synchronized void initialize(String settingsName, String defaultValue) {
		if (!settingsHash.containsKey(settingsName)) {
			settingsHash.put(settingsName, defaultValue);
			writeHash();
		} 
	}
	
	/**
    * Sets the setting. Must call initialize for a setting before calling set on that setting!
    *
    * @param settingsName  The name of the setting
    * @param defaultValue  The new value of the setting
    */
	public synchronized void set(String settingsName, String newValue) throws Exception {
		if (settingsHash.containsKey(settingsName)) {
			if (!settingsHash.get(settingsName).equals(newValue)) {
				settingsHash.put(settingsName, newValue);
				writeHash();
			}
		} 
		else {
			throw new Exception("Settings \"" + settingsName + "\" not found.");
		}
	} //set
	
	/**
    * Returns value of the setting. Must call initialize for a setting before calling set on that setting!
    *
    * @param settingsName  The name of the setting
    *
    * @return  the setting's value
    */
	public synchronized String get(String settingsName) throws Exception {
		if (settingsHash.containsKey(settingsName)) {
			return (String) settingsHash.get(settingsName);
		}
		else {
			throw new Exception("Settings " + settingsName + "not found.");
		}
	} //get
	
	/**
    * Loads settings from flash memory to hashtable
    */	
	private synchronized void initHash()
	{
		StreamConnection sc = null;
		InputStream is = null;
      String name = "file://mSettingss";
      try {
         // open a file, default mode: READ_WRITE
         sc = (StreamConnection)Connector.open(name);
         // get InputStream
         is = sc.openInputStream();
         int dataAvailable = is.available();
         byte [] b1 = new byte[dataAvailable];
         // read the bytes
         is.read(b1);
         
         // interpret data
         parseData(new String(b1));
    
      } catch (Exception e) {
      	System.out.println("E! " + e);
   	} finally {
   		try {
         	if (sc != null)
         		sc.close();
         	if (is != null)
         		is.close();
         } catch (Exception e) {
   		}
      }
      
	}
	
	/**
    * Writes settings to flash memory from hashtable
    */	
	private synchronized void writeHash()
	{
		StreamConnection sc = null;
      OutputStream os = null;
      String name = "file://mSettingss";
      try {
         // open a file, default mode: READ_WRITE
         sc = (StreamConnection)Connector.open(name);
         // get OutputStream
         os = sc.openOutputStream();
                 
         String b = createString();
         // write the bytes
         os.write(b.getBytes());
      } catch (Exception e) {
   	} finally {
   		try {
         	if (sc != null)
         		sc.close();
         	if (os != null)
         		os.close();
         } catch (Exception e) {
   		}
      }
	}
	
	/**
    * Loads the settings hashtable from a loaded from flash memory
    */	
	private void parseData(String data)
	{
		int begin = 0;
      int end = 0;
      String name = null;
      String value = null;

      while((end = data.indexOf(delimiter, begin)) != -1) {
      	name = data.substring(begin, end);
      	begin = end + 1;
      	end = data.indexOf(delimiter, begin);
      	value = data.substring(begin, end);
      	begin = end + 1;
      	settingsHash.put(name, value);
      }
   }
   
   /**
    * Prepares the settings hashtable into a string for writing to the flash memory
    */	
   private String createString()
   {
   	Enumeration enum = settingsHash.keys();
		String value = "";			
		String k = "";
		
		StringBuffer sb = new StringBuffer();

		while (enum.hasMoreElements()) {
			k = (String) enum.nextElement();
			value = (String) settingsHash.get(k);
			sb.append(k + delimiter + value + delimiter);
		}
		
		return sb.toString();
   }
	
} // Settings


