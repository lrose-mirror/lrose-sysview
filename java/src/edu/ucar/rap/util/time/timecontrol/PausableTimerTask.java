// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time.timecontrol;

import java.util.TimerTask;

/**
 * <pre>
 * A PausableTimerTask can be paused and unpaused through its PausableTimer.
 *
 * A PausableTimerTask will not run while its PausableTimer is paused. Any task
 * that runs while its timer is paused will pause itself; tasks that do not run
 * while the timer is paused are unaffected.
 *
 * Unpausing a PausableTimer will unpause all of its tasks.  Those tasks which had been
 * paused while the timer was paused will run immediately and then continue with their
 * schedule. Those tasks which were not paused (i.e. did not run) while the timer was
 * paused will simply continue their current schedule.
 * </pre>
 */
public class PausableTimerTask extends TimerTask
{
  private TimerTask _task;
  private PausableTimer _timer;
  private boolean _isPaused = false;
  private long _period = 0;

  public PausableTimerTask( TimerTask task, PausableTimer timer, long period )
  {
    _task = task;
    _timer = timer;
    _period = period;
  }

  public boolean isPaused()
  {
    return _isPaused;
  }

  public TimerTask getTask()
  {
    return _task;
  }

  /**
   * Removes this task from its timer's list
   * of tasks before calling super.cancel().
   */

  public boolean cancel()
  {
    _timer.remove( this );
    return super.cancel();
  }

  /**
   * If this task is unpaused, set it to "paused" and pause it.
   */
  protected void pause()
  {
    if( isPaused() )
      return;

    _isPaused = true;
  }

  /**
   * If this task is paused, set it to "unpaused" and run it.
   */
  protected void unpause()
  {
    if( !isPaused() )
      return;

    _isPaused = false;
    this.run();
  }

  public void run()
  {
    if( _timer.isPaused() )
    {
      this.pause();
      return;
    }

    if( !isPaused() )
      _task.run();
  }
}
