// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.concurrent.*;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.*;

/**
 * Manages execution of Runnables, such as Commands. All Runnables are executed asynchronously,
 * within thread pools that are managed by java.util.concurrent.ThreadPoolExecutors.  The
 * executeCommandBlocking method can be used to enforce synchronicity within the thread that calls it.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 * @see edu.ucar.rap.util.concurrent.Command
 * @see edu.ucar.rap.util.concurrent.CommandExecutorFactory
 */
public class CommandExecutor
{
  private static final Logger _log = Logger.getLogger( CommandExecutor.class.getName() );

  private ImmediateExecutor _immediateExecutor = new ImmediateExecutor( (ThreadPoolExecutor) Executors.newCachedThreadPool() );
  private ScheduledThreadPoolExecutor _scheduledExecutor = (ScheduledThreadPoolExecutor) Executors.newScheduledThreadPool(2);

  private String _id;

  public CommandExecutor( String id )
  {
    setId( id );
    _scheduledExecutor.setExecuteExistingDelayedTasksAfterShutdownPolicy( false );
  }

  public void setId( String id )
  {
    _id = id;
  }
  public String getId()
  {
    return _id;
  }

  /**
   * Shuts down our various ExecutorServices immediately; waits for waitTimeMs for them to stop.
   * In general, currently-executing threads will complete and queued threads will not be executed.
   *
   * @param waitTimeMs long
   */
  public void shutdown( long waitTimeMs )
  {
    boolean scheduleShutdownInterrupted = false;
    boolean immediateShutdownInterrupted = false;

    long now = System.currentTimeMillis();
    try
    {
      _scheduledExecutor.shutdownNow();
      _scheduledExecutor.awaitTermination( waitTimeMs, TimeUnit.MILLISECONDS );
    }
    catch( InterruptedException exc )
    {
      scheduleShutdownInterrupted = true;
    }

    waitTimeMs = waitTimeMs - (System.currentTimeMillis()-now);
    if( waitTimeMs < 0 ) waitTimeMs = 100;
    try
    {
      _immediateExecutor.getExecutorService().shutdownNow();
      _immediateExecutor.getExecutorService().awaitTermination( waitTimeMs, TimeUnit.MILLISECONDS );
    }
    catch( InterruptedException exc )
    {
      immediateShutdownInterrupted = true;
    }

    if( scheduleShutdownInterrupted || immediateShutdownInterrupted )
    {
      if( scheduleShutdownInterrupted )
        _scheduledExecutor.shutdownNow();

      if( immediateShutdownInterrupted )
        _immediateExecutor.getExecutorService().shutdownNow();

      Thread.currentThread().interrupt();
    }
  }

  /**
   * Execute the submitted runnable and immediately return a Future for that runnable.
   * This method and executeCommandBlocking share the same runnable queue.
   *
   * @param runnable Runnable
   * @return Future for the submitted runnable
   */
  public Future executeCommand( Runnable runnable )
  {
    return _immediateExecutor.executeCommand( runnable );
  }

  /**
   * Execute the submitted runnable and block until it returns.
   * This method and executeCommand share the same runnable queue.
   *
   * @param runnable Runnable
   */
  public void executeCommandBlocking( Runnable runnable )
  {
    _immediateExecutor.executeCommandBlocking( runnable );
  }

  /**
   * Execute the runnable and wait for the submitted number of seconds. After
   * this time has passed, this method will return the Future handle to the
   * runnable.  The runnable may or may not be completed upon return.
   *
   * @param runnable Runnable
   * @param waitInSecs long
   * @return Future
   */
  public Future executeCommandWaiting( Runnable runnable, long waitInSecs )
  {
    return _immediateExecutor.executeCommandWaiting( runnable, waitInSecs );
  }

  /**
   * Schedule the runnable for one-time execution, to occur after the delayInSecs.
   * Immediately return a ScheduledFuture for the runnable.
   *
   * @param runnable Runnable
   * @param delayInSecs long
   * @return ScheduledFuture for the submitted runnable
   */
  public ScheduledFuture executeCommandDelayed( Runnable runnable, long delayInSecs )
  {
    ScheduledFuture future = null;
    try
    {
      future = _scheduledExecutor.schedule( runnable, delayInSecs, TimeUnit.SECONDS );
    }
    catch( RejectedExecutionException ree )
    {
      // If we were shutdown, ok; otherwise, log a message
      if( !_scheduledExecutor.isShutdown() )
        LoggerUtils.logStackTrace( _log, new Exception("CommandExecutor.executeCommandDelayed rejected - " + ree.getMessage()) );
    }

    return future;
  }

  /**
   * Schedule the runnable for periodic execution, to occur every periodInSecs, starting after the delayInSecs.
   * Immediately return a ScheduledFuture for th runnable.
   *
   * @param runnable Runnable
   * @param delayInSecs long
   * @param periodInSecs long
   * @return ScheduledFuture for the submitted runnable
   */
  public ScheduledFuture scheduleCommandDelayed( Runnable runnable, long delayInSecs, long periodInSecs )
  {
    ScheduledFuture future = null;
    try
    {
      future = _scheduledExecutor.scheduleAtFixedRate( runnable, delayInSecs, periodInSecs, TimeUnit.SECONDS );
    }
    catch( RejectedExecutionException ree )
    {
      // If we were shutdown, ok; otherwise, log a message
      if( !_scheduledExecutor.isShutdown() )
        LoggerUtils.logStackTrace( _log, new Exception("CommandExecutor.scheduleCommandDelayed rejected - " + ree.getMessage()) );
    }

    return future;
  }


  /**************** PRIVATE CLASSES ****************/
  private class ImmediateExecutor
  {
    private ThreadPoolExecutor _executorService;

    public ImmediateExecutor( ThreadPoolExecutor executorService )
    {
      _executorService = executorService;
    }

    protected ExecutorService getExecutorService()
    {
      return _executorService;
    }

    public Future executeCommand( Runnable runnable )
    {
      return execute( runnable, false );
    }

    public void executeCommandBlocking( Runnable runnable )
    {
      execute( runnable, true );
    }

    /**
     * Execute the runnable and wait for the submitted number of seconds. After
     * this time has passed, this method will return the Future handle to the
     * runnable.  The runnable may or may not be completed upon return.
     *
     * @param runnable Runnable
     * @param waitInSecs long
     * @return Future
     */
    public Future executeCommandWaiting( Runnable runnable, long waitInSecs )
    {
      Future future = null;
      try
      {
        future = _executorService.submit( runnable );

        try
        {
          if( waitInSecs > 0 )
            future.get( waitInSecs, TimeUnit.SECONDS ); // Block until waitInSecs has passed
        }
        catch( TimeoutException toe )
        {
          // S'alright: this means the runnable took longer than waitInSecs, which is expected
        }
        catch( Exception exc )
        {
          LoggerUtils.logStackTrace( _log,
                                     new Exception("CommandExecutor.ImmediateExecutor.executeCommandWaiting failed to complete execution - " +
                                                   exc.getMessage()) );
        }
      }
      catch( RejectedExecutionException ree )
      {
        // If we were shutdown, ok; otherwise, log a message
        if( !_executorService.isShutdown() )
          LoggerUtils.logStackTrace( _log, new Exception("CommandExecutor.ImmediateExecutor.execute rejected - " + ree.getMessage()) );
      }

      return future;
    }

    protected Future execute( Runnable runnable, boolean blocking )
    {
      Future future = null;
      try
      {
        future = _executorService.submit( runnable );

        if( blocking )
        {
          try
          {
            future.get(); // Block until completion
          }
          catch( InterruptedException exc )
          {
            _log.log( RapLogLevel.METHOD_DETAIL,
                      "CommandExecutor.ImmediateExecutor.execute(blocking): runnable "+runnable.getClass().getName()+" was interrupted" );
          }
          catch( Exception exc )
          {
            LoggerUtils.logStackTrace( _log, new Exception("CommandExecutor.ImmediateExecutor.execute(blocking) failed - " +
                                                           exc.getMessage()) );
          }
        }
      }
      catch( RejectedExecutionException ree )
      {
        // If we were shutdown or interrupted, ok; otherwise, log a message
        if( !_executorService.isShutdown() && !Thread.currentThread().isInterrupted() )
          _log.warning( "CommandExecutor.ImmediateExecutor.execute rejected - " + ree );
      }

      return future;
    }
  }
  /**************** END PRIVATE CLASSES ****************/

}


