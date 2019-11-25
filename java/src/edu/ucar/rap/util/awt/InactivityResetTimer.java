// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.awt;

import javax.swing.SwingUtilities;
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * A class that listens on the AWT event queue for keyboard and mouse events.  If none are recieved
 * within the timeout, reset() is called on any listeners.
 *
 * @author braeckel Date Mar 16, 2006
 */
public class InactivityResetTimer implements AWTEventListener {

  /** Listeners to be notified via their reset() method. Mods to this list must be synchronized */
  private final List<InactivityResetListener> _listeners = new ArrayList<InactivityResetListener>();
  private long _timeoutMs = 15 * 60 * 60 * 1000;

  /** The thread that notifies us when the timeout is hit */
  private Timer _timer;

  /**
   * The mutex used to synchronize upon for the Timer object.  We could use the Timer
   * reference itself here, except that the Timer is not final and will at times be null
   */
  private final Object _timerMutex = new Object();

  /** The last time activity was observed */
  private long _latestActivityTimeMs = 0;

  /** The last time reset() was called */
  private boolean _activitySinceReset = true;

  private boolean _active = false;

  /**
   * Constructor which requires a timeout length after which listeners are notified to reset.
   *
   * @param timeoutMs  the long milliseconds after which inactive time to reset
   */
  public InactivityResetTimer( long timeoutMs ) {
    if( timeoutMs < 1 ) {
      throw new IllegalArgumentException( "Timeout must be positive" );
    }
    _timeoutMs = timeoutMs;
  }

  /**
   * Starts this timer.
   */
  public void start() {
    if( _active ) {
      return;
    }
    //This should be a daemon thread so it dies when the app quits
    synchronized ( _timerMutex ){
      _timer = new Timer( true );
    }
    setLatestActivity( System.currentTimeMillis() );
    //start the Timer.  Don't synchronize because the Timer thread does not have any tasks
    //that will access anything in this class yet
    scheduleNewTimeoutTask( _latestActivityTimeMs + _timeoutMs );
    //listen for either mouse movement or key presses
    long mask =
        AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK;
    Toolkit.getDefaultToolkit().addAWTEventListener( InactivityResetTimer.this, mask );
    _active = true;
  }

  /**
   * Cancels this inactivity timer.
   */
  public void cancel() {
    if( !_active ) {
      return;
    }
    Toolkit.getDefaultToolkit().removeAWTEventListener( InactivityResetTimer.this );
    synchronized( _timerMutex )
    {
      _timer.cancel();
      _timer = null;
    }
    _active = false;
  }

  /**
   * Checks whether or not this timer is currently active.
   *
   * @return true if the timer is running, false otherwise
   */
  public boolean isActive() {
    return _active;
  }

  /**
   * Schedule a timeout to be the latest activity time + the timeout.  When this task runs if there
   * hasn't been any activity, reset.  If there has been activity, put another task on the queue
   *
   * @param executionTime  the long representation of the time at which this timeout should fire
   */
  protected void scheduleNewTimeoutTask( long executionTime ) {
    //we have to use a temporary variable because we need a final variable to be used by
    //our anonymous class, and we want to synchronize on as little code as possible
    long tempLatestActivityTime;
    long tempTimeout;
    synchronized( InactivityResetTimer.this ) {
      tempLatestActivityTime = _latestActivityTimeMs;
      tempTimeout = _timeoutMs;
    }
    //this won't vary as _latestActivityTime does.  It will be the same value as assigned
    //when the TimerTask gets around to checking it
    final long initialLatestActivityTimeMs = tempLatestActivityTime;
    final long timeoutMs = tempTimeout;

    TimerTask task = new TimerTask() {
      public void run() {
        boolean hasBeenActivitySinceScheduled;
        boolean activitySinceReset;
        long latestActivityTimeMs;
        synchronized( InactivityResetTimer.this ) {
          latestActivityTimeMs = _latestActivityTimeMs;
          activitySinceReset = _activitySinceReset;
        }
        //if the latest activity time hasn't changed since we were scheduled, there has
        //not been any activity
        hasBeenActivitySinceScheduled = initialLatestActivityTimeMs != latestActivityTimeMs;
        //        System.out.println( "Running timeout task: "+new Date(System.currentTimeMillis())+
        //            ". New activity="+hasBeenActivitySinceScheduled );
        //if there has been no activity, reset the app
        if( !hasBeenActivitySinceScheduled ) {
          //if there are multiple timeouts without activity, we don't want to reset for
          //each one.  The app is already reset
          if( activitySinceReset ) {
            reset();
            synchronized( InactivityResetTimer.this ) {
              _activitySinceReset = false;
            }
          }
          //schedule a new task that will kick in at now + the timeout
          scheduleNewTimeoutTask( System.currentTimeMillis() + timeoutMs );
        }
        //there's been activity.  Set the timer to kick off at the time of that last
        //event plus the timeout.  If we did it from NOW instead, this could end up with a large
        //delay.  If our timeout was 1 hour and the last activity was just after the task
        //was scheduled it could be nearly 2 hours before the app was reset.  Therefore,
        //base it off of the last activity so we know that it will be at most 1 hour
        else {
          scheduleNewTimeoutTask( latestActivityTimeMs + timeoutMs );
        }
      }
    };
    //    System.out.println( "At "+new Date()+", scheduling next task to run at "+new Date(executionTime));
    synchronized( _timerMutex )
    {
      if( _timer != null )
      {
        _timer.schedule( task, new Date( executionTime ) );
      }
    }
  }

  /**
   * Put a command to reset() on the AWT event queue.  This method could get called from any thread,
   * so let's not cause problems and start mucking with JADE stuff on a non-JADE thread.  In
   * particular we don't want our timer thread to start messing with JADE code
   */
  protected void reset() {
    SwingUtilities.invokeLater( new Runnable() {
      public void run() {
        List<InactivityResetListener> listeners;
        synchronized( _listeners ) {
          listeners = new ArrayList<InactivityResetListener>( _listeners );
        }
        for( InactivityResetListener listener : listeners ) {
          listener.reset( InactivityResetTimer.this );
        }
      }
    } );
  }

  /**
   * Adds the given inactivity reset listener to those receiving notifications of inactivity.
   *
   * @param listener the InactivityResetListener to add
   */
  public void addInactivityResetListener( InactivityResetListener listener ) {
    synchronized( _listeners ) {
      _listeners.add( listener );
    }
  }

  /**
   * Removed the given inactivity reset listener from receiving notifications of inactivity.
   *
   * @param listener the InactivityResetListener to remove
   * @return true if the listener was removed, false if it was not a listener to begin with
   */
  public boolean removeInactivityResetListener( InactivityResetListener listener ) {
    synchronized( _listeners ) {
      return _listeners.remove( listener );
    }
  }

  public void eventDispatched( AWTEvent e ) {
    setLatestActivity( System.currentTimeMillis() );
  }

  protected void setLatestActivity( long latestActivityTime ) {
    //    System.out.println("ACTIVITY at "+new Date(latestActivityTime)+"!!");
    //assume that new values will be >= the old value...  Seems like a safe assumption
    synchronized( InactivityResetTimer.this ) {
      _latestActivityTimeMs = latestActivityTime;
      _activitySinceReset = true;
    }
  }
}


