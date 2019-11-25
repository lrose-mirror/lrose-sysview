// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskReceiver
//
//  $Id: TaskReceiver.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.client;

import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.fido2.util.*;

/**
 *  This class receives tasks from the IncomingQueue and completes them by
 *  calling their completion handler.
 */
public class TaskReceiver implements IQueueHandler
{
  public TaskReceiver()
  {
  }

  /**
   *  Start handling completed tasks.
   */
  public void startTaskReceiver()
  {
    IncomingQueue.getInstance().startQueue( this );
  }

  /**
   *  Stop handling completed tasks.
   */
  public void stopTaskReceiver()
  {
    IncomingQueue.getQueue().stopConsumer();
  }

  /**
   *  Handle a completed task from the queue.
   *
   * @param o
   */
  public void handleQueueObject( Object o )
  {
    Task task = (Task)o;

    TaskCompletionHandler handler = task.getCompletionHandler();
    if( handler != null )
    {
      handler.taskCompleted( task );
    }
  }

}


