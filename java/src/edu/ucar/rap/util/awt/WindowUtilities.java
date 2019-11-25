// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 15:0:13
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.awt;

import java.awt.*;

/**
 * Window utilities
 * @author Aaron Braeckel
 *
 */

public class WindowUtilities
{

  /**
   * Find the Window that contains the given Component.  Returns null if the
   * Component does not have a parent that is a Window
   * @param c
   * @return
   */
  public static Window getParentWindow( Component c ){
    Container parent = c.getParent();
    while( parent != null &&
           ! (parent instanceof Window ) )
    {
      parent = parent.getParent();
    }
    return (Window)parent;
  }

  /**
   * Set either the horizontal or vertical location of a window relative to another (typically parent) window.
   * For example, if the horizontal dimension is to be set, the sub-window's x location would be the
   * (parent window's x location + parent window's width + 1).
   *
   * @param parentWindow
   * @param subWindow
   * @param setHorizontal if true, the horizontal location will be set relative to the parent.  If false,
   * the vertical location will be set relative to the parent
   * @param overlapWithParentIfScreenTooSmall if true, will check the available screen area and will
   * set the location to overlap with the parent if there is not enough width to show both windows
   * on screen.  For example, if the parent's width is 500, the subwindow's width is 500, and there are
   * only 800 horizontal pixels available, the sub-window's location will be set such that the two
   * windows overlap by 200 pixels or so.  This ensures that there is no portion of the sub-window
   * that is offscreen
   * @param useParentsOtherDimension if true, the other dimension (either vertical or horizontal) is
   * set as-is on the sub-window.  For example, if the horizontal dimension is getting set relative
   * to the parent and this setting were set to true, the VERTICAL dimension of the child would be
   * set to be identical to the parent
   */
  public static void setWindowLocationRelative( Window parentWindow, Window subWindow, boolean setHorizontal, boolean overlapWithParentIfScreenTooSmall, boolean useParentsOtherDimension )
  {
    if( parentWindow == null ){
      throw new NullPointerException( "Parent window may not be null" );
    }
    if( parentWindow == null ){
      throw new NullPointerException( "Sub-window may not be null" );
    }
    int xLoc = 0;
    int yLoc = 0;
    Toolkit toolkit = Toolkit.getDefaultToolkit();
    Insets screenInsets = toolkit.getScreenInsets( GraphicsEnvironment.
          getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration() );

    //set horizontal loc
    if( setHorizontal )
    {
      int availX = (int)toolkit.getScreenSize().getWidth() - (screenInsets.left + screenInsets.right);
      //if there isn't enough room, let the windows overlap
      if( overlapWithParentIfScreenTooSmall && availX < (parentWindow.getWidth() + subWindow.getWidth() ) )
      {
        xLoc = (toolkit.getScreenSize().width - screenInsets.right) - subWindow.getWidth();
      }
      else
      {
        xLoc = parentWindow.getX() + parentWindow.getWidth() + 1;
      }

      if( useParentsOtherDimension )
      {
        yLoc = parentWindow.getY();
      }
    }
    //set vertical location
    else
    {
      int availY = (int)toolkit.getScreenSize().getHeight() - (screenInsets.top + screenInsets.bottom);
      //if there isn't enough room, let the windows overlap
      if( overlapWithParentIfScreenTooSmall && availY < (parentWindow.getHeight() + subWindow.getHeight() ) )
      {
        yLoc = (toolkit.getScreenSize().height - screenInsets.bottom) - subWindow.getHeight();
      }
      else
      {
        yLoc = parentWindow.getY() + parentWindow.getHeight() + 1;
      }

      if( useParentsOtherDimension )
      {
        xLoc = parentWindow.getX();
      }
    }

    //only set the location if it's different than its current setting
    if( xLoc != subWindow.getX() || yLoc != subWindow.getY() )
    {
      subWindow.setLocation( xLoc, yLoc );
    }
  }

  /**
   * Centers the target window at the center of the relativeWindow or at the center of the screen, if null.
   *
   * @param targetWindow          the Window to center
   * @param relativeWindow  a Window at who's center to center the target window. May be null.
   */
  public static void centerWindow( Window targetWindow, Window relativeWindow ) {
    Dimension preferredSize = targetWindow.getPreferredSize();
    if( preferredSize.width == 0 && preferredSize.height == 0 ) {
      preferredSize = new Dimension(800,800 );
    }
    Point centerPoint;
    if (relativeWindow == null || !relativeWindow.isShowing() || relativeWindow.getLocationOnScreen() == null) {
      centerPoint = GraphicsEnvironment.getLocalGraphicsEnvironment().getCenterPoint();
    } else {
      centerPoint = relativeWindow.getLocationOnScreen();
      centerPoint.translate( relativeWindow.getWidth()/2, relativeWindow.getHeight()/2 );
    }
    targetWindow.setLocation(Math.max(0, centerPoint.x - preferredSize.width / 2), Math.max(0, centerPoint.y - preferredSize.height / 2));
  }
}
