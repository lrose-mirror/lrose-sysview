// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time.timecontrol;

import java.util.*;

/**
 * <pre>
 * By calling schedulePaused and scheduleAtFixedRatePaused, you can make any TimerTask
 * pausable through this PausableTimer.  A PausableTimerTask will not run while the
 * PausableTimer is paused. Any task that runs while its timer is paused will pause
 * itself; tasks that do not run while the timer is paused are unaffected.
 *
 * Unpausing a PausableTimer will unpause all of its tasks.  Those tasks which had been
 * paused while the timer was paused will run immediately and then continue with their
 * schedule. Those tasks which were not paused (i.e. did not run) while the timer was
 * paused will simply continue their current schedule.
 *
 * Why use a PausableTimer rather than simply taking tasks off the Timer during the "pause"
 * period? Because:
 *   1. The object that calls "pause" doesn't necessarily know what tasks are on the Timer
 *   2. We want objects to be able to put tasks on the timer without needing to know whether
 *      it's "paused" or not
 *
 * NOTE: The schedulePaused and scheduleAtFixedRatePaused return PausableTimerTasks. All
 * subsequent method calls on the task in question (e.g. cancel) should be called on these
 * returned tasks, rather than on the tasks submitted to these methods.
 * </pre>
 */
public class PausableTimer extends Timer
{
  private List _pausableTasks = Collections.synchronizedList( new LinkedList() );
  private boolean _isPaused = false;

  /**
   * This tracks the number of times this timer has been paused without being unpaused.
   * Whenever pause is called, this counter is incremented; when unpause is called, the
   * counter is decremented.  Unpause only has an effect if the counter is at zero
   * after being decremented.
   */
  private int _pauseCount = 0;

  public PausableTimer()
  {
    super();
  }

  public PausableTimer( boolean isDaemon )
  {
    super( isDaemon );
  }

  /**
   * Pause all PausableTimerTasks.
   * Return true if the state of this Timer was changed.
   *
   * @return boolean : was this timer switched from unpaused
   * to paused (true), or was it already paused and the only
   * effect was to increment the _pauseCounter (false)?
   */
  public synchronized boolean pause()
  {
    _pauseCount++;

    if( isPaused() )
      return false;

    _isPaused = true;

    // NOTE: We do not explicitly pause tasks here; only tasks that run() while
    // this timer is paused will become paused themselves; others will continue
    // with their current schedule.

    return true;
  }

  /**
   * Unpause this Timer, and unpause all of its PausableTimerTasks.
   *
   * Tasks which became paused while this timer was paused will run
   * immediately.  Tasks which were not paused while this timer was
   * paused will simply continue with their current schedule.
   *
   * @return boolean : was this timer actually unpaused by this request
   * (true), or was the _pauseCounter simply decremented (false)?
   */
  public synchronized boolean unpause()
  {
    if( _pauseCount == 0 )
      return true;

    _pauseCount--;

    if( _pauseCount > 0 )
      return false;

    _isPaused = false;

    // Unpause all tasks.  Those that had been paused will run immediately;
    // others will continue their current schedule.
    synchronized( _pausableTasks )
    {
      for( Iterator i = _pausableTasks.iterator(); i.hasNext(); )
      {
        ( (PausableTimerTask) i.next() ).unpause();
      }
    }

    return true;
  }

  public boolean isPaused()
  {
    return _isPaused;
  }

  public void remove( PausableTimerTask task )
  {
    _pausableTasks.remove( task );
  }

  public PausableTimerTask schedulePaused( TimerTask task, Date firstTime, long period )
  {
    PausableTimerTask pausableTask = new PausableTimerTask( task, this, period );
    _pausableTasks.add( pausableTask );

    super.schedule( pausableTask, firstTime, period );

    return pausableTask;
  }

  public PausableTimerTask schedulePaused( TimerTask task, long delay, long period )
  {
    PausableTimerTask pausableTask = new PausableTimerTask( task, this, period );
    _pausableTasks.add( pausableTask );

    super.schedule( pausableTask, delay, period );

    return pausableTask;
  }

  public PausableTimerTask scheduleAtFixedRatePaused( TimerTask task, Date firstTime, long period )
  {
    PausableTimerTask pausableTask = new PausableTimerTask( task, this, period );
    _pausableTasks.add( pausableTask );

    super.scheduleAtFixedRate( pausableTask, firstTime, period );

    return pausableTask;
  }

  public PausableTimerTask scheduleAtFixedRatePaused( TimerTask task, long delay, long period )
  {
    PausableTimerTask pausableTask = new PausableTimerTask( task, this, period );
    _pausableTasks.add( pausableTask );

    super.scheduleAtFixedRate( pausableTask, delay, period );

    return pausableTask;
  }
}
