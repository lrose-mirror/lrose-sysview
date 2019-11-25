// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by dumont on Jul 11, 2007 
 */
package edu.ucar.rap.util.swing;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.plaf.basic.*;

/**
 * This class is a JPanel extension which contains an arrow button in the upper left corner for
 * collapsing and restoring the contents of the JPanel. Layout should not be set and contents should
 * not be added directly to this CollapsibleJPanel, but should instead be added to its contentPane,
 * accessed with getContentPane().
 */
public class CollapsibleJPanel extends JPanel {

  private JButton _openButton;
  private JButton _closeButton;
  private JPanel _contentPane;

  private List<ChangeListener> _listeners = new ArrayList<ChangeListener>();

  private boolean _enableChecking = false;

  /**
   * Standard constructor. Creates the panel, content pane, and buttons.
   */
  public CollapsibleJPanel() {

    // Create the buttons and their listeners
    _openButton = new BasicArrowButton( SwingConstants.SOUTH );
    _closeButton = new BasicArrowButton( SwingConstants.NORTH );
    _openButton.setVisible( false );
    _contentPane = new JPanel();
    ActionListener buttonHandler = new ActionListener() {
      public void actionPerformed( ActionEvent e ) {
        boolean openPanel = _openButton.isVisible();
        _closeButton.setVisible( openPanel );
        _openButton.setVisible( !openPanel );
        _contentPane.setVisible( openPanel );
        if( !openPanel ) {
          Dimension closedSize = new Dimension( getWidth(), _openButton.getPreferredSize()
              .height + getInsets().top + getInsets().bottom );
          setPreferredSize( closedSize );
          setMinimumSize( closedSize );
          setMaximumSize( closedSize );
          setSize( closedSize );
        } else {
          setPreferredSize( null );
          setMinimumSize( null );
          setMaximumSize( null );
        }

        invalidate();
        notifyListeners();
      }
    };
    _openButton.addActionListener( buttonHandler );
    _closeButton.addActionListener( buttonHandler );

    // Lay out the components
    _enableChecking = false;
    setLayout( new BorderLayout(0,0) );
    JPanel buttonPanel = new JPanel( null );
    buttonPanel.setOpaque( false );
    Dimension buttonSize = _openButton.getPreferredSize();
    buttonPanel.setPreferredSize( buttonSize );
    buttonPanel.setSize( buttonSize );
    _openButton.setBounds( 0, 0, buttonSize.width, buttonSize.height );
    _closeButton.setBounds( 0, 0, buttonSize.width, buttonSize.height );
    buttonPanel.add( _openButton );
    buttonPanel.add( _closeButton );
    add( buttonPanel, BorderLayout.WEST );
    add( _contentPane, BorderLayout.CENTER );
    _enableChecking = true;
  }

  /**
   * Throws a runtime error to indicate that the caller attempted to add a component directly to
   * this CollapsibleJPanel rather than its content pane. If this class needs to directly add to
   * the JPanel, checking can be disabled.
   *
   * @param comp         the Component to add
   * @param constraints  the Object containing layout constraints
   * @param index        the integer location at which to add the object
   */
  protected void addImpl( Component comp, Object constraints, int index ) {
    if( _enableChecking ) {
      throw new AWTError( "Cannot add components directly to a CollapsiblePanel!" +
                          " Instead, add to the container obtained from getContentPane()." );
    } else {
      super.addImpl( comp, constraints, index );
    }
  }

  /**
   * Throws a runtime error to indicate that the caller attempted to set the layout for the
   * CollapsibleJPanel rather than its content pane. If this class needs to directly set the layout,
   * checking can be disabled.
   *
   * @param mgr  the LayoutManager to set
   */
  public void setLayout( LayoutManager mgr ) {
    if( _enableChecking ) {
      throw new AWTError( "Cannot set the layout of a CollapsiblePanel!" +
                          " Instead, set the layout of the container obtained from getContentPane()." );
    } else {
      super.setLayout( mgr );
    }
  }

  /**
   * Returns the container into which all content for this panel should be placed.
   *
   * @return the container for things in this collapsible panel
   */
  public Container getContentPane() {
    return _contentPane;
  }

  /**
   * Adds an object to be notified whenever the open/collapsed state of this object changes. This is
   * a convenient way of being notified when layout should change. The notification occurs after the
   * new state of this object has been implemented.
   *
   * @param listener  the ChangeListener object to notify of changes.
   */
  public void addChangeListener( ChangeListener listener ) {
    _listeners.add( listener );
  }

  /**
   * Notifies ChangeListeners that the panel has been collapsed or opened. This ooccurs after the
   * new state of this object has been implemented.
   */
  private void notifyListeners() {
    ChangeEvent event = new ChangeEvent( this );
    for( ChangeListener listener : _listeners ) {
      listener.stateChanged( event );
    }
  }

  /**
   * Returns the current state of this panel, open or collapsed.
   *
   * @return a boolean set to true if the panel is open, false if it is collapsed
   */
  public boolean isOpen() {
    return _closeButton.isVisible();
  }
}


