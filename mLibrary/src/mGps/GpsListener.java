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

import org.grouplens.mobile.library.mgps.*;
import org.grouplens.mobile.library.threadtask.*;

/**
 * GpsListener is an interface that must be implemented by any
 * applications that use the mGPS functions.
 * It is how the GPS data is returned to the calling application.
 * 
 * @author      John Murphy
 * @version     1.0
 */ 
public interface GpsListener {
      
   /** 
     * Callback method to handle GPS data.
     *
     * @param gtt The GpsThreadTask that is returning a response.
     */
   public void gpsResponse(GpsThreadTask gtt);
   
} //GpsListener


