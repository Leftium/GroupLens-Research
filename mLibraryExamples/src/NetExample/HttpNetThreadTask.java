/**
 * mNetExample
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
 
package org.grouplens.mobile.library.examples.mnet;

import java.io.*;
import javax.microedition.io.*;

import org.grouplens.mobile.library.mnet.*;
import org.grouplens.mobile.library.threadtask.*;

/**
 * HttpNetThreadTask is a concrete class derived from abtract class NetThreadTask.
 *
 * This is a sample of how to implement a NetThreadTask.
 * This client implementation can communicate with any server that understands HTTP,
 * but it is specifically written for a mirrorserver.
 * (gibson.cs.umn.edu/murphy/mirrorserver/)
 *
 * (NetThreadTask encapsulates network communication inside an object
 *  that can be processed by the Net class.)
 *
 * 
 * @author      John Murphy
 * @version     1.0
 */
public class HttpNetThreadTask extends NetThreadTask implements NetThreadTaskFactory {
	
	public HttpNetThreadTask() {
	}	
		
	public HttpNetThreadTask(String address, NetListener nListener, String parameters, byte[] dataToSend) {
		super( address,  nListener,  parameters, dataToSend);
	}
	
   /** 
     * This particular HTTP implementation is the client for a mirror server.
     *
     */
   public void execute() throws Exception {
   	HttpConnection conn = null;
   	InputStream is = null;
   	
   	try {
      	// System.out.println("HttpNetThreadTask.execute: (start) " + parameters + " " + new String(dataToSend));
      	
      	// pass the parameters and the byte[] data as url arguments
      	// (note special characters are not properly escaped, yet)
      	// so spaces in parameters or bytedata will not work properly!
      	String urlStr = "http://" + address + "?parameters=" + parameters;
      	if (dataToSend != null)
      	{
      		urlStr = urlStr + "&bytedata=" + new String(dataToSend);
      	}
      	
      	// System.out.println("HttpNetThreadTask.execute: urlStr - " + urlStr);
      	
      	// get an HTTP Connection
      	conn = (HttpConnection)Connector.open(urlStr);	
      	
      	// read page from server
      	// interpret and fill response object;
      	is = conn.openInputStream();
         int len = (int)conn.getLength();
        	if (len > 0) {
         	dataResponse = new byte[len];
         	is.read(dataResponse);
        	} else {
         	StringBuffer receivedStrBuf = new StringBuffer();
          	int ch;
          	while ((ch = is.read()) != -1) {
               receivedStrBuf.append((char)ch);
         	}
         	dataResponse = new String(receivedStrBuf).getBytes();
        	}
        	// System.out.println("HttpNetThreadTask.execute: Server returned the following:\n" + new String(dataResponse));
      	
      	// send this NetThreadTask to the listener
      	nListener.netResponse(this);
      
      } finally {
      	try {
      		if (conn != null) conn.close();
      		if (is != null) is.close();
      	} finally {
      	}
      }
   } //execute()
   
   /**
    * Return a new HttpNetThreadTask
    *
    * @param address     where the request is being sent to
    * @param nListener   handles results on successful execution of a NetThreadTask
    * @param parameters  parameters for this request
    * @param dataToSend  byte array of data to send.
    *
    * @return  a new NetThreadTask
    */
   public NetThreadTask getNetThreadTask(String address, NetListener nListener, String parameters, byte[] dataToSend)
	{
		return new HttpNetThreadTask( address,  nListener,  parameters, dataToSend);
	}
 
} //HttpNetThreadTask


