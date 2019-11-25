// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget.docking;

import java.awt.*;
import javax.swing.*;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * A frame that is used to "dock" components.  A separate tab is created for each
 * docked component with a name, and mechanisms are given to un-dock components
 * and place them in their original context
 *
 * <p>Company: UCAR/NCAR/RAL</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class DockableFrame extends JFrame
{
  public static final String TAB_NAME_KEY = "TAB_NAME_KEY";

  private DockableJTabbedPane _tabbedPane;

  private java.util.List _dockableListeners = new ArrayList();

  private JLabel _noComponentsLabel = new JLabel( "No un-docked components" );

  public DockableFrame( Icon dockIcon )
  {
    if( dockIcon == null )
    {
      throw new NullPointerException();
    }
    _tabbedPane = new DockableJTabbedPane( dockIcon );
    try
    {
      _tabbedPane.addUndockListener( new UndockListener() );
      jbInit();
    }
    catch(Exception e)
    {
      e.printStackTrace();
    }
  }

  /**
   * Put the given component in its own tab in this frame.  "Dock" it here
   * @param name
   * @param c
   */
  public void dockComponent( String name, Component c )
  {
    //don't add the same component twice
    if( _tabbedPane.indexOfTab( name ) >= 0 )
    {
      return;
    }
    _tabbedPane.addTab( name, c );
    _tabbedPane.setSelectedComponent( c );

    //swap out the message label for the tabbed pane if this is the first component
    //that was docked here
    if( _tabbedPane.getTabCount() == 1 )
    {
      getContentPane().remove( _noComponentsLabel );
      getContentPane().add( _tabbedPane, BorderLayout.CENTER );
      getContentPane().validate();
      repaint();
    }
    notifyDock( c );
  }

  /**
   * Remove the given component from this frame.  "Un-Dock" it from this frame
   * @param name
   * @param c
   */
  public void undockComponent( Component c )
  {
    int componentIndex = _tabbedPane.indexOfComponent( c );
    if( componentIndex != -1 )
    {
      _tabbedPane.removeTabAt( componentIndex );
    }

    //swap out the tabbed pane for the message label if there are no components
    //currently docked
    if( _tabbedPane.getTabCount() == 0 )
    {
      getContentPane().remove( _tabbedPane );
      getContentPane().add( _noComponentsLabel, BorderLayout.CENTER );
      getContentPane().validate();
      repaint();
    }

    notifyUndock( c );
  }

  public int numDockedComponents()
  {
    return _tabbedPane.getTabCount();
  }

  public void addDockingListener( DockingListener l )
  {
    _dockableListeners.add( l );
  }

  public void removeDockingListener( DockingListener l )
  {
    _dockableListeners.remove( l );
  }

  protected void notifyDock( Component c )
  {
    for( Iterator iter = _dockableListeners.iterator(); iter.hasNext();)
    {
      ((DockingListener)iter.next()).componentDocked( c );
    }
  }

  protected void notifyUndock( Component c )
  {
    for( Iterator iter = _dockableListeners.iterator(); iter.hasNext();)
    {
      ((DockingListener)iter.next()).componentUndocked( c );
    }
  }

  private void jbInit() throws Exception
  {
    _noComponentsLabel.setHorizontalAlignment( SwingConstants.CENTER );
    this.getContentPane().add(_noComponentsLabel,  BorderLayout.CENTER);
  }

  private class UndockListener implements DockingListener
  {
    public void componentDocked( Component c ){}
    public void componentUndocked( Component c )
    {
      undockComponent( c );
    }
  }
}


