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

import org.grouplens.mobile.library.threadtask.*;

/**
 * NetListener ensures the class can handle responses from mNet
 *
 * @author      John Murphy
 * @version     1.0
 */
public interface NetListener {
      
   /** 
    * Call-back method that handles successful NetTaskThreads.
    * @param ntt  the NetTaskThread that completed successfully
    */
   public void netResponse(NetThreadTask ntt);
   
} //NetListener


