// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.propertyEditor;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyEditorSupport;

import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * PropertyEditor for CalendarWrapper.
 * This allows CalendarWrapper to be used as a JavaBean property.
 */
public class CalendarWrapperEditor extends PropertyEditorSupport
                                   implements PropertyChangeListener
{
  private CalendarWrapper theDate;

  public CalendarWrapperEditor()
  {
    theDate = new CalendarWrapper(); // default = 'now'
  }

  public void setValue( Object o )
  {
    theDate = (CalendarWrapper)o;
    firePropertyChange(); // Tell my observers that I have changed.
  }

  public Object getValue()
  {
    return theDate;
  }

  public void setAsText( String s )
  {
    theDate = CalendarWrapper.valueOf( s );
  }

  public String getAsText()
  {
    return "" + theDate;
  }

  public boolean isPaintable()
  {
    // Required for JavaBean PropertyEditor support.
    return true;
  }

  public void paintValue( Graphics g, Rectangle box )
  {
    // Required for JavaBean PropertyEditor support.
    // Paint the property's current value inside the given 'box'
    // First, paint a cyan border around a blue background.
    Color oldColor = g.getColor();
    g.setColor( Color.cyan );
    g.fillRect( box.x, box.y, box.width, box.height );
    g.setColor( Color.blue );
    g.fillRect( box.x + 2, box.y + 2, box.width - 4, box.height - 4 );
    // Draw the current value as white text, centered inside the box.
    g.setColor( Color.white );
    String text = "" + theDate;
    g.setFont( new Font( "TimesRoman", Font.PLAIN, 12 ) );
    FontMetrics fm = g.getFontMetrics();
    int textX = box.x + ( box.width - fm.stringWidth( text ) ) / 2;
    int textY = box.y + ( box.height - fm.getDescent() + fm.getAscent() ) / 2;
    g.drawString( text, textX, textY );
    g.setColor( oldColor );
  }

  public boolean supportsCustomEditor()
  {
    // Required for JavaBean PropertyEditor support.
    return true;
  }

  public Component getCustomEditor()
  {
    // Required for JavaBean PropertyEditor support.
    CalendarEditPanel cwp = new CalendarEditPanel( theDate );
    cwp.addListener( this ); // PropertyChangeListener
    return cwp;
  }

  public void propertyChange( PropertyChangeEvent pce )
  {
    // Listen for change events from the CalendarWidgetPanel
    setValue( pce.getNewValue() );
  }
}


