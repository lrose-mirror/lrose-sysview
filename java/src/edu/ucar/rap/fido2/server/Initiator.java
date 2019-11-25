// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Initiator
//
//  $Id: Initiator.java,v 1.5 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido2.task.Task;
import edu.ucar.rap.fido2.util.IQueueHandler;

import java.util.logging.Logger;

/**
 *  This class takes objects from the head of the queue, and initiates
 *  the processing of the task.
 */
public class Initiator implements IQueueHandler
{
  private static final Logger logger = Logger.getLogger( Initiator.class.getPackage().getName() );

  /** The scheduler. */
  private Scheduler scheduler;

  /**
   *  Create a new Initiator instance.
   */
  public Initiator()
  {
  }

  /**
   *  Set the scheduler for this initiator.  The old scheduler is no
   *  longer used.  The new scheduler can be null if no scheduling
   *  is desired.
   *
   *  @param scheduler The new scheduler
   */
  public void setScheduler( Scheduler scheduler )
  {
    logger.finer( "Setting scheduler: " + scheduler );
    this.scheduler = scheduler;
  }

  /**
   *  Handle the next task from the queue.
   *
   * @param o The task object.
   */
  public void handleQueueObject( Object o )
  {
    try
    {
      try
      {
        Task task = (Task)o;
        task.logDebug( "Initiator", "Initiating task." );
        processTask( task );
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

  /**
   *  Start the initiator.  This will start the consumer thread
   *  for the input queue, and task processing will ensue.
   */
  public void startInitiator()
  {
    logger.fine( "Starting initiator." );
    InputQueue.getInstance().startQueue( this );
  }

  /**
   *  Stop the initiator.  This will stop the consumer thread
   *  for the input queue, and all task processing will cease.
   */
  public void stopInitiator()
  {
    logger.fine( "Stopping initiator." );
    InputQueue.getQueue().stopConsumer();
  }

  /**
   *  Process the task.
   *
   * @param task
   */
  private void processTask( Task task )
  {
    logger.fine( "Processing Task: " + task );
    task.logDebug( "Initiator", "Processing task." );
    TaskRunner runner = TaskRunnerFactory.getInstance().createTaskRunner( task );

    //
    //  If there is a scheduler, pass the task to the scheduler,
    //  otherwise, just run the task.  That is all there is to
    //  processing a task.
    //
    if( scheduler != null )
    {
      scheduler.scheduleTask( runner );
    }
    else
    {
      runner.run();
    }
  }
}


