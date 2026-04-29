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

import java.io.*;
import javax.microedition.io.*;

import org.grouplens.mobile.library.mnet.*;
import org.grouplens.mobile.library.threadtask.*;

/**
 * MotoGpsNetThreadTask is a concrete class derived from abtract class NetThreadTask.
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
public class MotoGpsNetThreadTask extends NetThreadTask implements NetThreadTaskFactory {
	
	public MotoGpsNetThreadTask() {
	}	
		
	public MotoGpsNetThreadTask(String address, NetListener nListener, String parameters, byte[] dataToSend) {
		super( address,  nListener,  parameters, dataToSend);
	}
	
   /** 
     *
     */
   public void execute() throws Exception {
   
      HttpConnection conn = null;    
      InputStream is = null;
      OutputStream os = null;
      byte[] receivedBytes = null;
      StringBuffer receivedBuffer;
      try {
        // System.out.println("MotoNET");
        String url = "http://" + address; // + "?" + new String(dataToSend);
        conn = (HttpConnection)Connector.open(url);     
        conn.setRequestMethod(HttpConnection.POST);
        
        //REDUCE HEADERS
        //conn.setRequestProperty("User-Agent", "Profile/MIDP-1.0 Configuration/CLDC-1.0");

        conn.setRequestProperty("Content-type", "application/x-www-form-urlencoded");
        
        // In the current version of J2ME, when COntent-length
        // is set using setRequestProperty(), the length is
        // sometimes transmitted as two numbers separted by
        // commas This causes the servlet container to throw a 
        // NumberFormatException
        //conn.setRequestProperty("Content-length",
        //  Integer.toString(postData.length));
        os = conn.openOutputStream();
        os.write(dataToSend);
        // In the current version of J2MEWTK, flush() sometimes
        // throws an exception. Since the openInputStream() that
        // follows flushes the buffer, flush() is commented out
        //os.flush();
        is = conn.openInputStream();
        String contentType = conn.getType();
        int len = (int)conn.getLength();
        if (len > 0) {
          dataResponse = new byte[len];
          int nb = is.read(dataResponse);
        }
        else {
          receivedBuffer = new StringBuffer();
          int ch;
          while ((ch = is.read()) != -1) {
            receivedBuffer.append((char)ch);
          }
          dataResponse = (new String(receivedBuffer)).getBytes();
        }
        nListener.netResponse(this);
        // System.out.println(new String(dataResponse));
      }
      finally {
       if (is != null) is.close();
       if (os != null) os.close();
       if (conn != null) conn.close();
      }
   } //execute()
   
   /**
    * Return a new MotoGpsNetThreadTask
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
		return new MotoGpsNetThreadTask( address,  nListener,  parameters, dataToSend);
	}
 
} //MotoGpsNetThreadTask


