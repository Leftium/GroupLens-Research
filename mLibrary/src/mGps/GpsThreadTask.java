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
 
package org.grouplens.mobile.library.mgps;

import javax.microedition.io.*;
import com.motorola.iden.position.*;

import org.grouplens.mobile.library.mgps.*;
import org.grouplens.mobile.library.threadtask.*;

/**
 * GpsThreadTask encapsulates gpswork communication inside an object
 * that can be processed by a ThreadTaskConsumer.
 *
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class GpsThreadTask extends ThreadTask {
	
	protected GpsListener gListener;
	protected String mode;
	protected AggregatePosition pos = null;
		
	public GpsThreadTask(GpsListener gListener, String mode) {
		this.gListener  = gListener;
		this.mode = mode;
	}
	
   /**
    * Gets the mode string for this GPS fix request.
    *
    * @return  the mode string.
    */	
	public String getMode()
	{
		return mode;
	}
	
	/**
    * Gets the AggregatePosition for this GPS fix request.
    * On success, this is where the results are stored.
    *
    * @return  the AggregatePosition
    */
	public AggregatePosition getAggregatePosition()
	{
		return pos;
	}
	
   /** 
     * Determines HOW a GpsThreadTask accomplishes its work.
     *
     */
   public void execute() throws Exception
   {
   	// Get the PositionConnection and the AggregatePosition
		PositionConnection posCon = null;
				
		int numAttempts = 0;
		while (posCon == null)
		{
			numAttempts++;
			posCon = (PositionConnection)Connector.open("mposition:delay=no");
			if (numAttempts > 10) throw new GpsThreadTaskException("Unable to open PositionConnection");
		}
		
		// blocks here
		pos = posCon.getPosition(mode);
		
		// handle abnormal PositionResponse
		int status = posCon.getStatus();
		while (status != PositionConnection.POSITION_RESPONSE_OK)
		{
			switch(status)
			{
				case PositionConnection.POSITION_NO_RESPONSE:
					throw new GpsThreadTaskException(
						"GpsThreadTaskException: PositionConnection.POSITION_NO_RESPONSE");
				
				case PositionConnection.POSITION_RESPONSE_ERROR:
					throw new GpsThreadTaskException(
						"GpsThreadTaskException: PositionConnection.POSITION_RESPONSE_ERROR");
					
				case PositionConnection.POSITION_RESPONSE_NO_ALMANAC_OVERRIDE:
					throw new GpsThreadTaskException(
						"GpsThreadTaskException: PositionConnection.POSITION_RESPONSE_NO_ALMANAC_OVERRIDE");
				
				case PositionConnection.POSITION_RESPONSE_RESTRICTED:
					throw new GpsThreadTaskException(
						"GpsThreadTaskException: PositionConnection.POSITION_RESPONSE_RESTRICTED");
				
				case PositionConnection.POSITION_WAITING_RESPONSE:
					status = posCon.getStatus();
					break;
					
				default:
					throw new GpsThreadTaskException(
						"GpsThreadTaskException: PositionConnection." + status + "(Unknown)");
				
			} //switch
		} //while
		
		// send AggregatePosition to listener
		gListener.gpsResponse(this);
   }
 
} //GpsThreadTask


