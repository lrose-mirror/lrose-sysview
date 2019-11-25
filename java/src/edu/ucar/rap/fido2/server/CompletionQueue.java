// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  CompletionQueue
//
//  $Id: CompletionQueue.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido2.util.*;

/**
 *  This class wraps a Queue to create a singleton instance,
 *  which is where tasks will be put when they complete.
 */
public class CompletionQueue
{
  /** The singleton instance. */
  private static CompletionQueue instance = new CompletionQueue();
  /** The queue. */
  private Queue queue;

  /**
   *  Get the singleton instance.
   *
   * @return The instance.
   */
  public static CompletionQueue getInstance()
  {
    return instance;
  }

  /**
   *  Start the queue.
   *
   * @param iqh The queue handler.
   */
  public void startQueue( IQueueHandler iqh )
  {
    queue = new Queue( iqh );
  }

  /**
   *  Get the queue.
   *
   * @return
   */
  public static Queue getQueue()
  {
    return getInstance().queue;
  }
}


