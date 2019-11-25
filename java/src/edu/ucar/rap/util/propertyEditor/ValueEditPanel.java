// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.beans.*;

/**
 * Refer to known subclasses: CalendarEditPanel, BooleanEditPanel, ...
 * Used by edu.ucar.rap.cqt.DateParameter, edu.ucar.rap.cqt.BooleanParameter, ...
 */
public abstract class ValueEditPanel extends JPanel
{
  private Object value;
  private Vector listenerList; // PropertyChangeListeners

  public ValueEditPanel()
  {
    listenerList = new Vector();
  }

  public void addListener( PropertyChangeListener listener )
  {
    listenerList.addElement( listener );
  }

  protected void firePropertyChange()
  {
    Iterator it = listenerList.iterator();
    PropertyChangeEvent pce = new PropertyChangeEvent( this, null, null, getValue() );
    while( it.hasNext() )
    {
      PropertyChangeListener listener = (PropertyChangeListener) it.next();
      listener.propertyChange( pce );
    }
  }

  // There might already be insets defined; we want to make them larger.
  public Insets getInsets()
  {
    Insets i = super.getInsets();
    return new Insets( i.top + 4, i.left + 4, i.bottom + 4, i.right + 4 );
  }

  protected void revalidateLayout()
  {
    invalidate();
    Container c = getParent();
    if( c == null )
    {
      validate();
    }
    else
    {
      // Find the top-most container to force a total re-layout - brute force.
      while( c != null )
      {
        c.invalidate();
        c.validate();
        if( c instanceof Frame )
        {
          ((Frame) c).pack();
          break;
        }
        if( c instanceof JFrame )
        {
          ((JFrame) c).pack();
          break;
        }
        if( c instanceof Dialog )
        {
          ((Dialog) c).pack();
          break;
        }
        if( c instanceof JDialog )
        {
          ((JDialog) c).pack();
          break;
        }
        c = c.getParent();
      }
    }
  }

  public void setValue( Object value )
  {
    this.value = value;
    revalidateLayout();
    firePropertyChange();
  }

  public Object getValue()
  {
    return value;
  }
}


