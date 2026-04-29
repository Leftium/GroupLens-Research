/**
 * mApp is a driver MIDlet to test the mLibrary
 * 
 * @author      John Murphy
 * @version     1.0
 */
 
 
package org.grouplens.mobile.library.mApp;
 
import javax.microedition.midlet.*;

import org.grouplens.mobile.library.mGPS.*;
import org.grouplens.mobile.library.mNet.*;
  
  
public class GpsMidlet extends MIDlet implements GpsListener {
	GpsProvider gpsProvider;
	
	
	public static final String VERSION = "0002";
			
	public GpsMidlet() {
		System.out.println("GpsMidlet() constructor");
	}
	
	public void startApp() {
		System.out.println("startApp()");
		System.out.println("GpsMidlet v." + VERSION);
		gpsProvider = GpsProvider.getProvider();
		
		int i;
		for(i=0; i<5; i++)
		{
			if (gpsProvider.getFix(this, "delay=no")) {
				System.out.println("getFix() returned true:" + i);
			} else {
				System.out.print(".");
				System.out.flush();
			}
				
			try {
				Thread.sleep(100);
			} catch (Exception e) {
				// handle e
			}
		}
		try {
			Thread.sleep(1000 * 60);
		} catch (Exception e) {
			// handle e
		}
		System.out.println("Exit startApp");
	}
	
	public void pauseApp() {
	}
	
	public void destroyApp(boolean unconditional) {
	}
	
	
	public void gpsAction(GpsData gpsData)
	{
		System.out.println("gpsAction() - " + gpsData);
	}
   
   
   public void gpsError(int code, String description)
   {
   	System.out.println(description);
   }
	
} // class MGps

