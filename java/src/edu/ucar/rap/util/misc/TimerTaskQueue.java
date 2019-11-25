// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import java.util.Timer;
import java.util.TimerTask;
import java.util.Date;
import edu.ucar.rap.util.log.LoggerUtils;
import java.util.logging.Logger;
import java.util.ArrayList;
import java.util.List;
import edu.ucar.rap.util.event.ThrowableListener;
import java.util.Iterator;

/**
 * An implementation of TaskQueue using java.util.Timer.
 * This class adds an extra layer of logic on top of java.util.Timer to ensure
 * that the tasks are executed in the same order as they are added
 * @author Aaron Braeckel
 *
 */

public class TimerTaskQueue implements TaskQueue
{
  private static final Logger _log =
      Logger.getLogger( TimerTaskQueue.class.getName() );
  private Timer _timer = new Timer( true );
  private int _numExecutedTasks = 0;
  private int _numQueuedTasks = 0;

  /**
  * Keep track of the last time a task was scheduled.  This is so we can
  * increment this time and preserve the ordering of tasks
  */
  private long _lastTimeScheduled = 0;

  private List _throwableListeners = new ArrayList();

  public TimerTaskQueue()
  {
  }

  public void queueTask( Runnable task )
  {
    long curTime = System.currentTimeMillis();
    long scheduleTime;
    //need to synchronize on _lastTimeScheduled so it can't change while we're
    //doing our logic
    synchronized( this )
    {
      //if this task is being added at the same ms time as another task,
      //use the last scheduled time + 1 instead
      if( _lastTimeScheduled >= curTime )
      {
        //check and see if we're going to overflow the long value
        //if we let this roll over we would start losing the ordering of our tasks
        if( _lastTimeScheduled == Long.MAX_VALUE )
        {
          throw new RuntimeException( "Task overflow:  too many tasks" );
        }
        scheduleTime = ++_lastTimeScheduled;
      }
      //this task will not conflict with any other task's time.  Use the current time
      else
      {
        scheduleTime = curTime;
      }
      _lastTimeScheduled = scheduleTime;

      _numQueuedTasks++;
    }
    _timer.schedule( new RunnableTimerTask( task ), new Date( scheduleTime ) );
//    System.out.println( "Scheduling for "+ scheduleTime + ": " );
  }

  /**
   * Add a listener that recieves notification when a Throwable is thrown from
   * within a queued task
   * @param l
   */
  public void addThrowableListener( ThrowableListener l )
  {
    //no listener should be added twice
     removeThrowableListener( l );

    synchronized( _throwableListeners )
    {
      _throwableListeners.add( l );
    }
  }

  public boolean removeThrowableListener( ThrowableListener l )
  {
    synchronized( _throwableListeners )
    {
      return _throwableListeners.remove( l );
    }
  }

  protected void fireThrowableThrown( Throwable t )
  {
    List copy;
    synchronized( _throwableListeners )
    {
      copy = new ArrayList( _throwableListeners );
    }
    for( Iterator iter = copy.iterator(); iter.hasNext();)
    {
      ThrowableListener l = (ThrowableListener) iter.next();
      if( t instanceof Exception )
      {
        l.exceptionThrown( (Exception)t );
      }
      else if( t instanceof Error )
      {
        l.errorThrown( (Error)t );
      }
      else
      {
        System.out.println( "ACK!  Unrecognized Throwable type" );
      }
    }
  }

  public long getNumExecutedTasks()
  {
    return _numExecutedTasks;
  }

  public int getNumQueuedTasks()
  {
    synchronized( this )
    {
      return _numQueuedTasks - _numExecutedTasks;
    }
  }

  /**
   * Wraps the Runnable task to be executed and catches anything that is thrown
   * by that task so the thread does not die
   */
  private class RunnableTimerTask extends TimerTask
  {
    private Runnable _task;

    private RunnableTimerTask( Runnable task )
    {
      _task = task;
    }

    public void run()
    {
      //put in a try/catch so an uncaught Throwable does not cause our Timer to quit
      try
      {
        _task.run();
        //++ is not atomic, make sure no increments are lost
        synchronized( TimerTaskQueue.this )
        {
          ++_numExecutedTasks;
        }
      }
      catch( Throwable t )
      {
        LoggerUtils.logStackTrace( _log, t );
        //notify that a Throwable was thrown
        fireThrowableThrown( t );
      }
    }
  }

  public static void main( String[] args )
  {
    TimerTaskQueue queue = new TimerTaskQueue();
    for( int i = 0; i < 100; i++ )
    {
      final int myIndex = i;
      queue.queueTask( new Runnable()
      {
        public void run()
        {
          System.out.println( "Executing task "+ myIndex );
        }
      });
    }
  }
}
