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
 
package org.grouplens.mobile.library.mnet;

import org.grouplens.mobile.library.mnet.*;
import org.grouplens.mobile.library.threadtask.*;

/**
 * NetThreadTask encapsulates a single request to a server.
 *
 * @author      John Murphy
 * @version     1.0
 */
public abstract class NetThreadTask extends ThreadTask {
	
	protected String address;
	protected NetListener nListener;
	protected String parameters;
	protected byte[] dataToSend;
	protected byte[] dataResponse;
	
	public NetThreadTask() {
	}
	
	
	public NetThreadTask(String address, NetListener nListener, String parameters, byte[] dataToSend) {
		this.address    = address;
		this.nListener  = nListener;
		this.parameters = parameters;
		this.dataToSend = dataToSend;
	}
	
	/**
    * Returns the parameters of this net request.
    *
    * @return  the string holding the parameters
    */
   
	public String getParameters()
	{
		return parameters;
	}
	
   /**
    * Returns the data sent from the server.
    *
    * @return a byte array holding the response
    */
	public byte[] getResponse() {
		return dataResponse;
	}
	    
   /** 
     * Determines HOW a NetThreadTask accomplishes its work.
     *
     */
   public abstract void execute() throws Exception;
   
   /**
    * Return a new NetThreadTask
    * A NetThreadTask must be able to create new NetThreadTasks (they are self-factories)
    *
    * @param address     where the request is being sent to
    * @param nListener   handles results on successful execution of a NetThreadTask
    * @param parameters  parameters for this request
    * @param dataToSend  byte array of data to send.
    *
    * @return  a new NetThreadTask
    */
   public abstract NetThreadTask getNetThreadTask(String address, NetListener nListener, String parameters, byte[] dataToSend);
 
} //NetThreadTask


