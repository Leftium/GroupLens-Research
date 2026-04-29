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

package org.grouplens.mobile.library.mserver;

import javax.microedition.io.*;
import org.grouplens.mobile.library.mserver.*;
import org.grouplens.mobile.library.threadtask.*;

/**
 * ServerThreadTask encapsulates a server socket operation.
 *
 * @author      John Murphy
 * @version     1.0
 */
public class ServerThreadTask extends ThreadTask {

	protected ServerListener sListener;
	
	protected StreamConnection theStreamConnection;
	protected int port;
	
		
	public ServerThreadTask(ServerListener sListener, int port) {
		// System.out.println("ServerThreadTask(): New ServerThreadTask");
		this.sListener = sListener;
		this.port = port;
	}
	
	/** 
     * Gets the StreamConnection to the client who opened the socket port.
     */
	public StreamConnection getStreamConnection()
	{
		return theStreamConnection;
	}
	
   /** 
     * Determines HOW a ServerThreadTask accomplishes its work.
     */
   public void execute() throws Exception
   {
   	StreamConnectionNotifier scn = null;
   	try {
   		System.out.println("ServerThreadTask.execute: Opening serversocket...");
   		scn = (StreamConnectionNotifier) Connector.open("serversocket://:" + port);	
   		theStreamConnection = scn.acceptAndOpen();
 
   		sListener.serverResponse(this);
   	} finally {
   		if (scn != null) scn.close();
   	}
   }
 
} //ServerThreadTask


