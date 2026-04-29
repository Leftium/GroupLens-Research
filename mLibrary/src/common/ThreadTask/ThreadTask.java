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
 
package org.grouplens.mobile.library.threadtask;

/**
 * ThreadTask is an abstract class that encapsulates a slow or blocking
 * section of code so it may be executed in a separate thread.
 *
 * @author      John Murphy
 * @version     1.0
 */
public abstract class ThreadTask {
	
	protected long startTime        = 0;
	protected long endTime          = 0;
	
	public ThreadTask() {
		startTime = System.currentTimeMillis();
	}
	
	/**
    * Returns the time the ThreadTask was started.
    *
    * @return the start time in milliseconds
    */
	public long getStartTime() {
		return startTime;
	}
	
	/**
    * Returns the time the ThreadTask was completed.
    *
    * @return the end time in milliseconds
    */
	public long getEndTime() {
		return endTime;
	}
		           
   /**
    * Sets the time when the ThreadTask finished executing.
    * Used internally by ThreadTaskConsumer.
    */
	protected void setEndTime() {
		endTime = System.currentTimeMillis();
	}
	
	/**
    * Does the actual work of the ThreadTask.
    * Classes that extend ThreadTask enter their specific stub code here.
    */
   public abstract void execute() throws Exception;
   
} //ThreadTask