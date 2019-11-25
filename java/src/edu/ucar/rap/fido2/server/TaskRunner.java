// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskRunner
//
//  $Id: TaskRunner.java,v 1.5 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido2.task.*;

/**
 *
 */
public abstract class TaskRunner implements Runnable
{
  private Task task;

  public TaskRunner()
  {
  }

  public TaskRunner( Task task )
  {
    this.task = task;
  }

  public final void setTask( Task task )
  {
    this.task = task;
  }

  public final Task getTask()
  {
    return task;
  }

  public final void run()
  {
    Task myTask = getTask();
    try
    {
      myTask.logDebug( "TaskRunner", "Executing task." );
      executeTask();
    }
    catch( Throwable t )
    {
      System.err.println( "TaskRunner received unexpected exception: " + t );
      t.printStackTrace();
    }
    finally
    {
      if (null != myTask)
      {
        CompletionQueue.getQueue().enqueue( myTask );
      }
    }
  }

  public abstract void executeTask();

}


