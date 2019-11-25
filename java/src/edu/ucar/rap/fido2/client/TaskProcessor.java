// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskProcessor
//
//  $Id: TaskProcessor.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.client;

import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.fido2.util.*;

/**
 *
 */
public class TaskProcessor implements IQueueHandler
{
  /** The task sender. */
  private ITaskSender sender;

  /**
   *  Create a new TaskProcessor instance.
   */
  public TaskProcessor()
  {
    initSender();
  }

  /**
   *  Create a new TaskProcessor instance.
   *
   * @param sender
   */
  public TaskProcessor( ITaskSender sender )
  {
    this.sender = sender;
  }

  /**
   *  Initialize the sender.
   */
  private void initSender()
  {
    // Eventually there will be a default sender, which will
    // be created here.
    sender = null;
  }

  /**
   *  Start handling outgoing tasks.
   */
  public void startProcessor()
  {
    OutgoingQueue.getInstance().startQueue( this );
  }

  /**
   *  Stop the handling of outgoing tasks.
   */
  public void stopProcessor()
  {
    OutgoingQueue.getQueue().stopConsumer();
  }

  /**
   *  Handle an object from the output queue.
   *
   * @param o
   */
  public void handleQueueObject( Object o )
  {
    try
    {
      try
      {
        Task task = (Task)o;
        task.logDebug( "TaskProcessor", "Processing task." );
        sender.sendTask( task );
      }
      catch( ClassCastException cce )
      {
        cce.printStackTrace();  // Log me!!
      }
    }
    catch( Exception ex )
    {
      ex.printStackTrace(); // Log
    }
  }
}


