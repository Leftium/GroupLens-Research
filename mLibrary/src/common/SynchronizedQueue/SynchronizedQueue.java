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
 
package org.grouplens.mobile.library.synchronizedqueue;

import  java.util.*;

import org.grouplens.mobile.library.*;

/**
 * SynchronizedQueue is a thread-safe queue
 *
 * @author      John Murphy
 * @version     1.0
 */
public class SynchronizedQueue extends Queue implements SimpleCollection
{
	
	private int capacity = 0;
	
	public SynchronizedQueue()
	{
		this.capacity = Integer.MAX_VALUE;
	}
			 
	public SynchronizedQueue(int capacity)
	{
		this.capacity = capacity;
	}
	
	public int size()
	{
		return elementCount;
	}
	
	public synchronized Object peek () 
	{
		boolean done = false;
		while(!done) {
			while (empty()) {
      		try {
         		wait();
         	} catch (InterruptedException e) { }
      	}
			if (!empty()) 
			{ done = true; }
		}
		return super.peek();
	}
	
	public synchronized void push (Object x) 
	{
		// System.out.println("SynchronizedQueue.push" + elementCount);
		// System.out.println(this);
		boolean done = false;
		while(!done) {
			while (full()) {
      		try {
         		wait();
         	} catch (InterruptedException e) { }
      	}
			if (!full()) 
			{
				// System.out.println("SynchronizedQueue.push" + elementCount);
				super.push(x);
				synchronized (this) { notifyAll(); }
				done = true;
			}
		}
		// System.out.println("SynchronizedQueue.push" + elementCount);
	}	
	
	public boolean full()
	{
		return (elementCount == capacity);
	}
	
	public synchronized boolean empty()
	{
		//System.out.println("SynchronizedQueue.empty" + elementCount);
		return super.empty();
	}
		
	public synchronized Object pop () 
	{
		//System.out.println("SynchronizedQueue.pop:A");
		boolean done = false;
		while(!done) {
			//System.out.println("SynchronizedQueue.pop:B");
			while (empty()) {
				//System.out.println("SynchronizedQueue.pop:C");
            try {
            	// System.out.println("SynchronizedQueue.pop:D");
                wait();
                //System.out.println("SynchronizedQueue.pop:E");
            } catch (InterruptedException e) { }
         }
			if(!empty()) 
		  	{
		  		// System.out.println("SynchronizedQueue.pop:F");
		  	 	done = true;
		  	 	synchronized (this) { notifyAll(); }
		  	 	// System.out.println("SynchronizedQueue.pop:G");
			}
		}
		return(super.pop()); 
	}
} //SynchronizedQueue 

