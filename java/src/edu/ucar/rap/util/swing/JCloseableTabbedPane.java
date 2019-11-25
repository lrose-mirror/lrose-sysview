// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//$Id: JCloseableTabbedPane.java,v 1.3 2012/09/25 16:51:55 gaydos Exp $
//

package edu.ucar.rap.util.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.Icon;
import javax.swing.JTabbedPane;

/**
 * Borrowed from http://forum.java.sun.com/thread.jspa?forumID=57&threadID=337070
 * 
 * A JTabbedPane which has a close ('X') icon on each tab.
 * 
 * To add a tab, use the method addTab(String, Component)
 * 
 * To have an extra icon on each tab (e.g. like in JBuilder, showing the file
 * type) use the method addTab(String, Component, Icon). Only clicking the 'X'
 * closes the tab.
 */
public class JCloseableTabbedPane extends JTabbedPane implements MouseListener
{
  /**
   *
   */
  public JCloseableTabbedPane()
  {
    super();
    addMouseListener(this);
  }

  /* (non-Javadoc)
   * @see javax.swing.JTabbedPane#addTab(java.lang.String, java.awt.Component)
   */
  public void addTab(String title, Component component)
  {
    this.addTab(title, component, null);
  }

  /**
   * Add tab with X.
   * @param title
   * @param component
   * @param extraIcon
   */
  public void addTab(String title, Component component, Icon extraIcon)
  {
    super.addTab(title, new CloseTabIcon(extraIcon), component);
  }

  /**
   * Close the tab.
   * @param e
   */
  public void mouseClicked(MouseEvent e)
  {
    int tabNumber = getUI().tabForCoordinate(this, e.getX(), e.getY());
    if (tabNumber < 0)
    {
      return;
    }
    Rectangle rect = ((CloseTabIcon) getIconAt(tabNumber)).getBounds();
    if (rect.contains(e.getX(), e.getY()))
    {
      // the tab is being closed
      removeTabAt(tabNumber);
    }
  }

  /**
   * Not implemented.
   */
  public void mouseEntered(MouseEvent e)
  {
  }

  /**
   * Not implemented.
   */
  public void mouseExited(MouseEvent e)
  {
  }

  /**
   * Not implemented.
   */
  public void mousePressed(MouseEvent e)
  {
  }

  /**
   * Not implemented.
   */
  public void mouseReleased(MouseEvent e)
  {
  }

  /**
   * The class which generates the 'X' icon for the tabs. The constructor
   * accepts an icon which is extra to the 'X' icon, so you can have tabs like
   * in JBuilder. This value is null if no extra icon is required.
   */
  private static class CloseTabIcon implements Icon
  {
    private static final int DEFUALT_WIDTH  = 16;
    private static final int DEFUALT_HEIGHT = 16;

    private int  x_pos;
    private int  y_pos;
    private int  width;
    private int  height;
    private Icon fileIcon;

    /**
     * 
     * @param fileIcon
     */
    public CloseTabIcon(Icon fileIcon)
    {
      this.fileIcon = fileIcon;
      width  = DEFUALT_WIDTH;
      height = DEFUALT_HEIGHT;
    }
    
    
    /**
     * Paint the X
     */
    public void paintIcon(Component c, Graphics g, int x, int y)
    {
      this.x_pos = x;
      this.y_pos = y;

      Color col = g.getColor();

      g.setColor(Color.black);
      int y_p = y + 2;
      //Draw X
      g.drawLine(x + 1, y_p, x + 12, y_p);
      g.drawLine(x + 1, y_p + 13, x + 12, y_p + 13);
      g.drawLine(x, y_p + 1, x, y_p + 12);
      g.drawLine(x + 13, y_p + 1, x + 13, y_p + 12);
      g.drawLine(x + 3, y_p + 3, x + 10, y_p + 10);
      g.drawLine(x + 3, y_p + 4, x + 9, y_p + 10);
      g.drawLine(x + 4, y_p + 3, x + 10, y_p + 9);
      g.drawLine(x + 10, y_p + 3, x + 3, y_p + 10);
      g.drawLine(x + 10, y_p + 4, x + 4, y_p + 10);
      g.drawLine(x + 9, y_p + 3, x + 3, y_p + 9);
      g.setColor(col);
      if (fileIcon != null)
      {
        fileIcon.paintIcon(c, g, x + width, y_p);
      }
    }

    /**
     * 
     */
    public int getIconWidth()
    {
      return width + (fileIcon != null ? fileIcon.getIconWidth() : 0);
    }

    /**
     * 
     */
    public int getIconHeight()
    {
      return height;
    }

    /**
     * 
     * @return
     */
    public Rectangle getBounds()
    {
      return new Rectangle(x_pos, y_pos, width, height);
    }
  }
}


