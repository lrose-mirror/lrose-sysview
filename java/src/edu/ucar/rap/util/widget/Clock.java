// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import java.awt.event.*;
import javax.swing.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * Title:        Java Utilities
 * Description:
 * Company:      UCAR
 * @author
 * @version 1.0
 */

public class Clock extends JLabel implements ActionListener
{
  private String  _timeZone = "GMT";
  private boolean _useSeconds = false;

  public Clock()
  {
    this( "GMT", false );
  }

  public Clock( String timeZone, boolean useSeconds )
  {
    super(  " " + CalendarWrapper.now().toYYYYMMDDHHMMString() + " " ); // shows for 1 tick only
    _timeZone = timeZone;
    _useSeconds = useSeconds;
    Timer timer = new Timer( 1000, this );
    timer.start();
  }

  public void actionPerformed( ActionEvent event )
  {
    CalendarWrapper now = CalendarWrapper.now( _timeZone );
    now.setShowTimeZone( true );
    if( _useSeconds )
    {
      setText( " " + now.toYYYYMMDDHHMMSSString() + " " );
    }
    else
    {
      setText( " " + now.toYYYYMMDDHHMMString() + " " );
    }
  }

  public void configure( String timeZone, boolean useSeconds )
  {
    _timeZone = timeZone;
    _useSeconds = useSeconds;
  }
}


