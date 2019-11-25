// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import java.awt.*;
import java.awt.event.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;

import edu.ucar.rap.util.misc.FontUtils;

/**
 * A text clock that updates every second.  A DateFormat may be set to govern the
 * formatting of the text.  The default DateFormat is HH:MM:SS.  There is a
 * single thread statically created for all ClockLabel instances, so no matter
 * how many clocks are in use (that are created without an external Timer to use)
 * there is only one thread created to update them.
 *
 * If a ClockLabel is created with an external Timer to use, EACH ClockLabel
 * created this way creates its own TimerTask and adds it to the Timer.  There is
 * no sharing of TimerTasks/threads in this case.
 *
 * @author Aaron Braeckel
 */

public class ClockLabel extends JLabel {
  //check twice a second because threads don't wake up EXACTLY each second and
  //anything that doesn't evenly divide into 1000ms updates the clock at strange
  //rates so it doesn't look like it's updating correctly (even though it is)
  public static final int UPDATE_RATE_MS = 500;

  /**
   * The Timer shared by all ClockLabels that aren't provided an external Timer.
   * All such ClockLabels are added to the _clockUpdateListeners List and updated
   * at the same time by the same task.  This Timer is created when the first
   * ClockLabel using the shared Timer needs it.
   */
  private static Timer _sharedTimer = null;

  /**
   * The List of ClockLabels to be updated using the shared Timer
   */
  private static List _clockUpdateListeners = new LinkedList();

  /**
   * The last time (in seconds) that the ClockLabels using the shared
   * timer were updated.  Used to prevent unecessary redraws
   */
  private static long _lastUpdateBySharedTimerInSecs = 0;

  private DateFormat _format = new SimpleDateFormat( "kk:mm:ss" );

  /**
   * When true, this ClockLabel is not updating/repainting
   */
  private boolean _stopped     = true;

  /**
   * An external Timer that triggers our updates.  This is used INSTEAD of the
   * _sharedTimer, one or the other.  If an external Timer is used, the external
   * TimerTask is used as well
   */
  private Timer _externalTimer = null;

  /**
   * The task to be executed by the external Timer provided.  Each instance created
   * with an external Timer have their own TimerTask instance, it is not shared
   * as in the normal (shared) case
   */
  private TimerTask _externalTask = null;

  /**
   * The last time (in seconds) that this ClockLabel was updated by the external
   * timer.  Used to prevent unecessary redraws
   */
  private long _lastUpdateByExternalTimerInSecs = 0;

  /**
   * Default constructor.  Uses the shared Timer to initiate repaints
   */
  public ClockLabel()
  {
    init();
    start();
  }

  /**
   * Create a ClockLabel that will use the given Timer to kick off repaints instead
   * of the default shared Timer
   * @param externalTimer
   */
  public ClockLabel( Timer externalTimer )
  {
    super();
    _externalTimer = externalTimer;
    init();
    start();
  }

  protected void init()
  {
    setHorizontalAlignment( SwingConstants.CENTER );
    addComponentListener( new ResizeListener() );
  }

  public void paintComponent( Graphics g ){
    String text = " " + _format.format( new Date() ) + " ";
    setText( text );
    super.paintComponent( g );
  }

  public DateFormat getFormat(){
    return _format;
  }

  /**
   * Set the DateFormat used when drawing this clock
   * @param format
   */
  public void setFormat( DateFormat format ){
    if( format == null ){
      throw new NullPointerException();
    }
    _format = format;
  }

  /**
   * Start updating
   */
  public void start()
  {
    if( _stopped )
    {
      //SHARED TIMER
      if( _externalTimer == null )
      {
        //create the shared Timer if we are the first to use it
        if( _sharedTimer == null )
        {
          _sharedTimer = new Timer( true );
          TimerTask clockUpdateTimerTask = new SharedClockUpdateTimerTask();
          _sharedTimer.schedule( clockUpdateTimerTask, 0, UPDATE_RATE_MS );
        }

        //add ourselves to the listeners to be notified of clock updates
        synchronized( _clockUpdateListeners )
        {
          _clockUpdateListeners.add( this );
        }
      }
      //EXTERNAL TIMER
      else
      {
        _externalTask = new ExternalClockUpdateTimerTask();
        _externalTimer.schedule( _externalTask, 0, UPDATE_RATE_MS );
      }
      _stopped = false;
    }
  }

  /**
   * Stop updating
   */
  public void stop()
  {
    if( !_stopped )
    {
      if( _externalTimer == null )
      {
        synchronized( _clockUpdateListeners )
        {
          _clockUpdateListeners.remove( this );
        }
      }
      else
      {
        _externalTask.cancel();
      }
      _stopped = true;
    }
  }

  private class ResizeListener implements ComponentListener
  {
    public void componentResized( ComponentEvent e )
    {
      Font curFont = getFont();
      //add on extra chars to the test string to ensure that it fits completely
      String testString = _format.format( new Date( 0 ) ) + "MMMMUU";
      Graphics g = getGraphics();
      try{
        setFont(
            FontUtils.getFontForSize(
            curFont,
            g,
            getWidth(),
            getHeight(),
            testString.length(),
            testString ) );
      }
      finally{
        if( g != null )
          g.dispose();
      }
    }
    public void componentMoved(ComponentEvent e){}
    public void componentShown(ComponentEvent e){}
    public void componentHidden(ComponentEvent e){}
  }

  protected static class SharedClockUpdateTimerTask extends TimerTask
  {
    /**
     * TimerTask method which gets called by the Timer to flip all of the
     * flashing listeners from one phase to the other.
     */
    public void run()
    {
      long curUpdateSecs = System.currentTimeMillis() / 1000L;
      //if the seconds haven't changed, then don't bother to update
      if( curUpdateSecs == _lastUpdateBySharedTimerInSecs )
      {
        return;
      }
      _lastUpdateBySharedTimerInSecs = curUpdateSecs;

      // Exit if there are no listeners
      boolean isEmpty;
      synchronized( _clockUpdateListeners )
      {
        isEmpty = _clockUpdateListeners.isEmpty();
      }
      if( isEmpty )
      {
        return;
      }

      // Synchronize over all of the listener operations, in case the listener
      // list is modified by the main data loading thread during our repaint.
      synchronized ( _clockUpdateListeners ) {
        // Get each listener to redraw their top-most container
        for( Iterator iter = _clockUpdateListeners.iterator(); iter.hasNext(); ) {
          ClockLabel curListener = ( ClockLabel )( iter.next() );
          curListener.repaint();
        }
      }
    }
  }

  protected class ExternalClockUpdateTimerTask extends TimerTask
  {
    /**
     * TimerTask method which gets called by the external Timer to repaint this
     * ClockLabel
     */
    public void run()
    {
      long curUpdateSecs = System.currentTimeMillis() / 1000L;
      //if the seconds haven't changed, then don't bother to update
      if( curUpdateSecs == _lastUpdateByExternalTimerInSecs )
      {
        return;
      }
      _lastUpdateByExternalTimerInSecs = curUpdateSecs;
      repaint();
    }
  }
/*
  public static void main( String[] args ){
    javax.swing.JFrame frame = new javax.swing.JFrame( "Clock test" );
    frame.setSize( 200, 100 );
    ClockLabel clock = new ClockLabel();
    frame.getContentPane().add( clock );
    frame.setVisible( true );
  }
  */
}
