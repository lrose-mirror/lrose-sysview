// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 2005 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// * Created by gaydos on 5/30/13

package edu.ucar.rap.util.widget;

import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import javax.swing.JCheckBoxMenuItem;

/**
 * This JMenuItem adds a checkbox to indicate whether the associated JFrame is visible or not.
 * Checking or clearing the menu item will show/hide the JFrame, and showing/hiding the frame (e.g. by closing the window)
 * will set/clear the checkbox in the JMenuItem
 */
public class FrameToggleCheckBoxMenuItem extends JCheckBoxMenuItem
{

  private Frame _frame;
  private ComponentListener _frameComponentListener = new FrameComponentListener();

  public FrameToggleCheckBoxMenuItem( String text, Frame f )
  {
    super( text );

    _frame = f;

    // change the state of the Frame to match if the checkbox is checked or cleared
    addActionListener( new ActionListener()
    {
      @Override
      public void actionPerformed( ActionEvent e )
      {
        boolean visible = _frame.isVisible();
        _frame.setVisible( !visible );
        setSelected( !visible );
      }
    } );

    // change the state of the checkbox if the Frame is modified externally
    _frame.addComponentListener( _frameComponentListener );
  }

  public void clear()
  {
    _frame.removeComponentListener( _frameComponentListener );
    _frame.dispose();
    _frame = null;
  }

  private class FrameComponentListener implements ComponentListener
  {
    public void componentResized( final ComponentEvent e ) {}
    public void componentMoved( final ComponentEvent e ) {}
    public void componentShown( final ComponentEvent e )
    {
      setSelected( true );
    }

    public void componentHidden( final ComponentEvent e )
    {
      setSelected( false );
    }
  }
}
