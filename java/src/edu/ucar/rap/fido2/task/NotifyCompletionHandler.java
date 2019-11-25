// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  NotifyCompletionHandler
//
//  $Id: NotifyCompletionHandler.java,v 1.3 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.task;


/**
 *  This task completion handler notifies all threads that are waiting
 *  for the task to complete.
 */
public class NotifyCompletionHandler implements TaskCompletionHandler
{
  public NotifyCompletionHandler()
  {
  }

  /**
   *  Handle the completed task, by notifying all threads that
   *  are waiting on the task.
   *
   *  @param task The task that has completed.
   */
  public void taskCompleted( Task task )
  {
    task.logDebug( "NotifyCompletionHandler", "Notifying waiting thread." );
    synchronized( task )
    {
      task.setComplete( true );
      task.notifyAll();
    }
  }
}


