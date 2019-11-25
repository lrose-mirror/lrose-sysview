// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

import java.awt.event.*;
import java.awt.*;
import edu.ucar.rap.util.time.*;

/**
 * Title:        Java Utilities
 * Description:
 * Company:      UCAR
 * @author
 * @version $Id: AWTClock.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class AWTClock extends Label implements Runnable
{
  private String  timeZone    = "GMT";
  private boolean useSeconds  = true;
  private boolean stopped     = false;
  private Thread  clockThread = null;


  /**
   * Default constructor
   */
  public AWTClock()
  {
    this( "GMT", true );
  }


  /**
   * Constructor
   *
   * @param timeZone The timezone to use for this clock
   * @param useSeconds Flag to show the seconds or not
   */
  public AWTClock( String timeZone, boolean useSeconds )
  {
    super(  " " + CalendarWrapper.now().toYYYYMMDDHHMMString() + " " ); // shows for 1 tick only

    /* initialize values */
    this.timeZone   = timeZone;
    this.useSeconds = useSeconds;

    /* start the clock thread */
    clockThread = new Thread( this );
    clockThread.start();
  }


  /**
   * Update the clock label until the clock is stopped
   */
  public void run()
  {
    while( ! stopped )
    {
      CalendarWrapper now = CalendarWrapper.now( timeZone );
      now.setShowTimeZone( true );
      if( useSeconds )
      {
        setText( " " + now.toYYYYMMDDHHMMSSString() + " " );
      }
      else
      {
        setText( " " + now.toYYYYMMDDHHMMString() + " " );
      }

      try { Thread.sleep( 1000 ); } catch( Throwable ignore ) { }
    }
  }


  /**
   * Configure the clock variables
   *
   * @param timeZone The timezone to use for the clock
   * @param useSeconds Flag to show the seconds or not
   */
  public void configure( String timeZone, boolean useSeconds )
  {
    this.timeZone   = timeZone;
    this.useSeconds = useSeconds;
  }


  /**
   * Stop the clock thread
   */
  public void stopClockThread()
  {
    stopped = true;
  }
}


