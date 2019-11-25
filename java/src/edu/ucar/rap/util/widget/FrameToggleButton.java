// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import javax.swing.JToggleButton;
import java.awt.Frame;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.event.WindowListener;
import java.awt.event.WindowEvent;

/**
 * A JToggleButton that stays in sync with the visibility of a Frame.  When the
 * Frame is visible, this button is enabled.  When this button is clicked and is
 * not currently activated, it makes the JFrame visible.  So the Frame visibility
 * changes this button's activated state and vice versa.
 * <p>Company: UCAR/NCAR</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class FrameToggleButton extends JToggleButton
{
  private Frame _frame = null;
  private ButtonListener _buttonListener = new ButtonListener();
  private FrameListener _frameListener = new FrameListener();

  public FrameToggleButton( Frame f )
  {
    setFrame( f );
    addMouseListener( _buttonListener );
  }

  public Frame getFrame()
  {
    return _frame;
  }

  public void setFrame( Frame frame )
  {
    //deregister the previous frame
    if( _frame != null )
    {
      _frame.removeWindowListener( _frameListener );
    }
    _frame = frame;
    _frame.addWindowListener( _frameListener );
  }

  private class ButtonListener implements MouseListener
  {
    public void mousePressed( MouseEvent e ){}
    public void mouseClicked( MouseEvent e ){
      boolean frameVisible = _frame.isVisible();
      setSelected( !frameVisible );
      if( !frameVisible ){
        _frame.setVisible( true );
      }
      else{
        //remove the listener so we don't get an event when the window becomes
        //invisible
        _frame.removeWindowListener( _frameListener );
        _frame.setVisible( false );
        _frame.addWindowListener( _frameListener );
      }
      setSelected( !frameVisible );
    }
    public void mouseReleased( MouseEvent e ){}
    public void mouseExited( MouseEvent e ){}
    public void mouseEntered( MouseEvent e ){}
  }

  private class FrameListener implements WindowListener{
    public void windowClosing( WindowEvent we ){
      //when the frame is closed, we want to set ourselves unselected
      setSelected( false );
    }
    public void windowClosed( WindowEvent we )
    {
      //when the frame is closed, we want to set ourselves unselected
      setSelected( false );
    }
    public void windowOpened( WindowEvent we ){}
    public void windowIconified( WindowEvent we ){}
    public void windowDeiconified( WindowEvent we ){}
    public void windowDeactivated( WindowEvent we ){}
    public void windowActivated( WindowEvent we ){}
  }
}


