// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.beans.*;

/**
 * Property Editor - Designed to be wrapped inside a PropertyEditDialog
 * or a JavaBean Property Editor's dialog.
 * Use the PropertyChangeListener from the JavaBean standard to facilitate
 * using concrete PropertyEditPanels as custom PropertyEditors;
 * this code is used in that capacity with CalendarEditPanel, which is the
 * core of the JavaBean custom property editor class for editing CalendarWrappers:
 * edu.ucar.rap.util.propertyEditor.CalendarWrapperEditor.
 * Fire PropertyChangeEvents when the value changes, ala the JavaBean standard.
 * Refer to known subclasses: CalendarEditPanel, BooleanEditPanel, ...
 */
public abstract class PropertyEditPanel extends JPanel
{
  private Object value;
  private Vector listenerList; // PropertyChangeListeners

  public PropertyEditPanel()
  {
    listenerList = new Vector();
  }

  public void addListener( PropertyChangeListener listener )
  {
    listenerList.addElement( listener );
  }

  protected void firePropertyChange( boolean committingChange )
  {
    // "comittingChange" used to know if the user clicked 'done'.
    // (Sorry about the kludge, using "Old Value" to get at the comittingChange boolean,
    // but I had to since PropertyChangeEvent is a javabean class.)
    Iterator it = listenerList.iterator();
    PropertyChangeEvent pce = new PropertyChangeEvent( this, null, new Boolean( committingChange ), getValue() );
    while( it.hasNext() )
    {
      PropertyChangeListener listener = (PropertyChangeListener) it.next();
      listener.propertyChange( pce );
    }
  }

  protected void firePropertyChange()
  {
    firePropertyChange( false );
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
      if( getSize().height > PropertyEditDialog.MAX_HEIGHT )
      {
        setSize( getSize().width, PropertyEditDialog.MAX_HEIGHT );
      }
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
        if( c.getSize().height > PropertyEditDialog.MAX_HEIGHT )
        {
          setSize( c.getSize().width, PropertyEditDialog.MAX_HEIGHT );
        }
      }
    }
  }

  public void setValue( Object value, boolean committingChange )
  {
    // committingChange used to know if the user clicked 'done'
    this.value = value;
//
// THIS causes the window to resize.  We want to enforce a maximum height value!!!
//    revalidateLayout();
//
    firePropertyChange( committingChange );
  }

  public void setValue( Object value )
  {
    setValue( value, false );
    //setValue( value, true );
  }

  public Object getValue()
  {
    return value;
  }

  /**
   * Give subclasses a chance to know that a cancel is happening
   */
  public void cancel()
  {
  }
}


