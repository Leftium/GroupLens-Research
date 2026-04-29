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
 * SimpleCollection is the interface a Thrask Queue will expect.
 * Objects are pushed and popped like a stack or a queue.
 * 
 * @author      John Murphy
 * @version     1.0
 */ 
public interface SimpleCollection
{	
	/**
    * Checks if the collection has reached maximum capacity.
    *
    * @return true if the collection is full; false otherwise 
    */
	public boolean full();
	
	/**
    * Checks if the collection has no elements.
    *
    * @return true if the collection is empty; false otherwise 
    */
	public boolean empty();
	
	/**
    * Checks the number of elements in the collection.
    *
    * @return an int with the number of elements.
    */
	public int size();
	
	/**
	 * Adds a new element to the collection.
	 *
	 * @param x  the object to add
	 */
	public void push (Object x);
	
	/**
	 * Returns the next element without removing it.
	 *
	 * @return the top object
	 */
	public Object peek ();
			
	/**
	 * Removes the top element and returns it.
	 *
	 * @return the top object
	 */
	public Object pop ();
	
} //SimpleCollection

