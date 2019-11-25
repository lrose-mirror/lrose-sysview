// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget.docking;

import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.event.MouseListener;
import java.util.List;
import java.util.ArrayList;
import java.awt.Component;
import java.util.Iterator;
import java.awt.event.MouseEvent;
import java.awt.Rectangle;
import javax.swing.Icon;
import javax.swing.SwingUtilities;
import javax.swing.JComponent;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

/**
 * A TabbedPaneUI that places an un-dock button on the far right of each tab
 * <p>Company: UCAR/NCAR/RAL</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class DockableBasicTabbedPaneUI extends BasicTabbedPaneUI
{
  private List _dockingListeners = new ArrayList();

  public DockableBasicTabbedPaneUI()
  {
  }

  public void addDockingListener( DockingListener l )
  {
    _dockingListeners.add( l );
  }

  public void removeDockingListener( DockingListener l )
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

  /**
   * Override to detect mouse clicks on tab icons
   * @return
   */
  protected MouseListener createMouseListener() {
    return new MyMouseHandler();
  }

  /**
   * Stolen from BasicTabbedPaneUI (was private, and therefore inaccessible)
   */
  private void ensureCurrentLayout() {
    if (!tabPane.isValid()) {
      tabPane.validate();
    }
    /* If tabPane doesn't have a peer yet, the validate() call will
    * silently fail.  We handle that by forcing a layout if tabPane
    * is still invalid.  See bug 4237677.
    */
    if (!tabPane.isValid()) {
      TabbedPaneLayout layout = (TabbedPaneLayout)tabPane.getLayout();
      layout.calculateLayoutInfo();
    }
  }

  /**
   * Stolen from BasicTabbedPaneUI (was private and therefore inaccessible)
   * @param x
   * @param y
   * @return
   */
  private int getTabAtLocation(int x, int y) {
    ensureCurrentLayout();

    int tabCount = tabPane.getTabCount();
    for (int i = 0; i < tabCount; i++) {
      if (rects[i].contains(x, y)) {
        return i;
      }
    }
    return -1;
  }

  protected Rectangle getIconBounds( int tabIndex )
  {
    Rectangle iconRect = new Rectangle();
    iconRect.x = 0;
    iconRect.y = 0;
    int tabPlacement = tabPane.getTabPlacement();
    boolean isSelected = tabPane.getSelectedIndex() == tabIndex;
    Graphics g = tabPane.getGraphics();
    FontMetrics metrics;
    try
    {
      Font font = tabPane.getFont();
      metrics = g.getFontMetrics(font);
    }
    finally
    {
      g.dispose();
    }
    Icon icon = getIconForTab( tabIndex );
    String title = tabPane.getTitleAt(tabIndex);
    Rectangle tabRect = rects[tabIndex];
    Rectangle textRect = new Rectangle();
    textRect.x = 0;
    textRect.y = 0;

    SwingUtilities.layoutCompoundLabel((JComponent) tabPane,
                                           metrics, title, icon,
                                           SwingUtilities.CENTER,
                                           SwingUtilities.CENTER,
                                           SwingUtilities.CENTER,
                                           SwingUtilities.TRAILING,
                                           tabRect,
                                           iconRect,
                                           textRect,
                                           textIconGap);
    int xNudge = getTabLabelShiftX(tabPlacement, tabIndex, isSelected);
    int yNudge = getTabLabelShiftY(tabPlacement, tabIndex, isSelected);
    iconRect.x += xNudge;
    iconRect.y += yNudge;
    return iconRect;
  }

  protected class MyMouseHandler extends MouseHandler
  {
    public void mousePressed(MouseEvent e) {
      if (!tabPane.isEnabled()) {
        return;
      }
//      System.out.println( "mouse pressed at "+ e.getX()+","+e.getY());
      int tabIndex = getTabAtLocation(e.getX(), e.getY());
      if (tabIndex >= 0 && tabPane.isEnabledAt(tabIndex)) {
        if (tabIndex == tabPane.getSelectedIndex()) {
          if (tabPane.isRequestFocusEnabled()) {
            tabPane.requestFocus();
            tabPane.repaint(getTabBounds(tabPane, tabIndex));
          }
        } else {
          tabPane.setSelectedIndex(tabIndex);
        }
        //EXTRA logic to detect if the icon has been clicked
        notifyIfIconClicked( e.getX(), e.getY(), tabIndex );
      }
    }

    protected void notifyIfIconClicked( int x, int y, int tabIndex )
    {
      //find the mouse click location relative to the selected tab
      Rectangle tabRect = rects[ tabIndex ];
//      int relX = x - tabRect.x;
//      int relY = y - tabRect.y;

      Rectangle iconRect = getIconBounds( tabIndex );
      if( iconRect.contains( x, y ) )
      {
        notifyUndocked( tabPane.getComponentAt( tabIndex ) );
      }
    }
  }
}


