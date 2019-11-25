// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.swing;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.event.*;
import java.awt.Point;
import javax.swing.event.PopupMenuListener;


/**
 * This class enforces a relationship between a JPopupMenu and a JToggleButton,
 * where the toggle button is selected (darker) when the popup is open and not
 * selected when it is not.  When the toggle button is clicked, the popup is shown
 * in a location relative to the button based on one of the modes (NW, NE, SW,
 * or SE ).  The end result is similar to the Windows start menu button and its
 * associated popup menu.
 *
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class TogglePopupAssociation
{
  public static final int NORTH_WEST_MODE = 1;
  public static final int NORTH_EAST_MODE = 2;
  public static final int SOUTH_WEST_MODE = 3;
  public static final int SOUTH_EAST_MODE = 4;

  private int _popupLocationMode = NORTH_WEST_MODE;
  private JPopupMenu _popupMenu;
  private JToggleButton _toggleButton;

  private boolean _hideNext = false;
  private boolean _mouseInside = false;

  /**
   *
   * @param popup
   * @param button
   * @param popupLocationMode the location of the popup to be shown, relative to
   * the toggle button.  If NORTH_WEST_MODE is used, for example, the popup menu
   * will be shown above and to the left of the button
   */
  public TogglePopupAssociation( JPopupMenu popup, JToggleButton button, int popupLocationMode )
  {
    _popupMenu = popup;
    _toggleButton = button;
    _popupLocationMode = popupLocationMode;
    _toggleButton.addActionListener(new ToggleButtonActionListener() );
    _toggleButton.addMouseListener( new ToggleButtonMouseListener() );
    _popupMenu.addPopupMenuListener( new PopupMenuPopupListener() );
  }

  public void togglePopupVisibility()
  {
    if( !_toggleButton.isSelected() || _hideNext )
    {
      _toggleButton.setSelected( false );
    }
    else
    {
      //before the menu is shown, it does not have a size
      if( _popupMenu.getHeight() == 0 )
      {
        _popupMenu.setSize( _popupMenu.getPreferredSize() );
      }
      Point location = getLocationForPopup( _popupLocationMode );
      _popupMenu.show( _toggleButton.getParent(), location.x, location.y );
    }
    _hideNext = false;
  }

  protected Point getLocationForPopup( int mode )
  {
    Point location = _toggleButton.getLocation();
    //NORTH
    if( _popupLocationMode == NORTH_EAST_MODE ||
        _popupLocationMode == NORTH_WEST_MODE )
    {
      location.y -= _popupMenu.getHeight();
    }
    //SOUTH
    else
    {
      location.y += _toggleButton.getHeight();
    }
    //WEST
    if( _popupLocationMode == NORTH_WEST_MODE ||
        _popupLocationMode == SOUTH_WEST_MODE )
    {
      location.x -= ( _popupMenu.getWidth() - _toggleButton.getWidth() );
    }
    return location;
  }

  private class ToggleButtonActionListener implements ActionListener
  {
    public void actionPerformed(ActionEvent e)
    {
      togglePopupVisibility();
    }
  }

  private class ToggleButtonMouseListener implements MouseListener
  {
    public void mousePressed( MouseEvent e ) {}
    public void mouseReleased( MouseEvent e ) {}
    // something else registered for MousePressed
    public void mouseClicked(MouseEvent e) {
      if ( !SwingUtilities.isLeftMouseButton(e) )
        return;
      togglePopupVisibility();
    }

    public void mouseEntered(MouseEvent e) {
      _mouseInside = true;
    }
    public void mouseExited(MouseEvent e) {
      _mouseInside = false;
    }
  }

  private class PopupMenuPopupListener implements PopupMenuListener
  {
    public void popupMenuCanceled( PopupMenuEvent e ){}
    public void popupMenuWillBecomeVisible( PopupMenuEvent e ){}
    public void popupMenuWillBecomeInvisible( PopupMenuEvent e )
    {
      _hideNext = _mouseInside;
      _toggleButton.setSelected( false );
    }
  }
}
