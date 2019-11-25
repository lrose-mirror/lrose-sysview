// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget.docking;

import javax.swing.JTabbedPane;
import javax.swing.plaf.TabbedPaneUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.Icon;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.Component;
import java.util.List;
import java.util.ArrayList;
import java.awt.event.ActionListener;
import java.util.Iterator;

/**
 * A JTabbedPane that has an extra clickable button to un-dock a tabbed component.
 *
 * Note that tab icons are not allowed with this implementation.  All tab icons
 * are set to be the undock icon
 *
 * <p>Company: UCAR/NCAR/RAL</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class DockableJTabbedPane extends JTabbedPane
{
  private DockableBasicTabbedPaneUI _ui = new DockableBasicTabbedPaneUI();
  private Icon _undockIcon;
  private List _dockingListeners = new ArrayList();

  public DockableJTabbedPane( Icon undockIcon )
  {
    _undockIcon = undockIcon;
    _ui.addDockingListener( new UIDockingListener() );
    setUI( _ui );
  }

  public void addUndockListener( DockingListener l )
  {
    if( l == null )
    {
      throw new NullPointerException();
    }
    _dockingListeners.add( l );
  }

  public void removeUndockListener( DockingListener l )
  {
    _dockingListeners.remove( l );
  }

  protected void notifyUndocked( Component c )
  {
    for( Iterator iter = _dockingListeners.iterator();iter.hasNext();)
    {
      ((DockingListener) iter.next()).componentUndocked( c );
    }
  }

  public void insertTab( String title, Icon icon, Component component, String tip, int index )
  {
    //insert all tabs with the same icon
    super.insertTab( title, _undockIcon, component, tip, index );
  }

  protected class UIDockingListener implements DockingListener
  {
    public void componentDocked( Component c ){}
    public void componentUndocked( Component c )
    {
      removeTabAt( indexOfComponent( c ) );
      revalidate();
      repaint();
      notifyUndocked( c );
    }
  }

  public static void main( String[] args )
  {
    javax.swing.JFrame frame = new javax.swing.JFrame( "Test" );
    frame.setDefaultCloseOperation( javax.swing.JFrame.EXIT_ON_CLOSE );
    frame.getContentPane().setLayout( new java.awt.BorderLayout() );
    javax.swing.ImageIcon icon = new javax.swing.ImageIcon( "/home/braeckel/dev/image/undock.png" );
    DockableJTabbedPane tabbedPane = new DockableJTabbedPane( icon );
    frame.getContentPane().add( tabbedPane );
    tabbedPane.addTab( "Name", new javax.swing.JPanel() );
    frame.setSize( 400, 400 );
    frame.setVisible( true );

    javax.swing.JFrame normalFrame = new javax.swing.JFrame( "Test Normal" );
    normalFrame.setDefaultCloseOperation( javax.swing.JFrame.EXIT_ON_CLOSE );
    normalFrame.getContentPane().setLayout( new java.awt.BorderLayout() );
    JTabbedPane normalTabbedPane = new JTabbedPane();
    normalFrame.getContentPane().add( normalTabbedPane );
    normalTabbedPane.addTab( "Name", new javax.swing.JPanel() );
    normalFrame.setSize( 400, 400 );
    normalFrame.setLocation( 400, 0 );
    normalFrame.setVisible( true );
  }
}


