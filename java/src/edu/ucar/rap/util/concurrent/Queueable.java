// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

/**
 * An object that knows its position in a queue relative to other members of that queue.
 * Useful for maintaining FIFO (First in = first out) ordering in a non-FIFO queue -
 * such as a PriorityQueue.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public interface Queueable
{
  public double getQueuePosition();
  public void setQueuePosition( double queuePosition );
}


