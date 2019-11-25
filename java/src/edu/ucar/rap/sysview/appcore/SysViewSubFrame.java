// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:19:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewSubFrame
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

import java.util.Enumeration;
import java.util.Vector;
import java.util.logging.*;
import java.io.IOException;

import edu.ucar.rap.graphics.AskDialog;
import edu.ucar.rap.graphics.ImageUtilities;

/**
 * Class representing a sub window used by the SysView application.
 *
 * @author Nancy Rehak, Arnaud Dumont
 */
public class SysViewSubFrame extends SysViewFrame implements ActionListener {

  /**
   * Diagram menu and items
   */
  protected JMenu _diagramMenu;
  protected JMenuItem _printItem, _exportItem, _closeItem;

  /**
   * Diagram menu item listener
   */
  protected DiagramMenuListener _diagramMenuListener = new DiagramMenuListener();

  /**
   * The logger for the class
   */
  private static Logger _logger = Logger.getLogger(SysViewSubFrame.class.getName());

  //////////////////
  // Constructors //
  //////////////////

  /**
   * SysViewSubFrame constructor.
   *
   * @param title      default title string for the frame
   * @param diagram    the Diagram being displayed in the frame
   * @param edit_flag  a boolean indicating if this frame is initially editable
   * @param display_last_query_time
   *                   flag indicating whether to display the last query time
   */
  public SysViewSubFrame(String title, DiagramObject diagram,
                         boolean edit_flag, boolean display_last_query_time) {
    super(title, diagram, display_last_query_time);

    // Start off in the correct mode. Because this sets the menu states, it
    // must be called after fillMenus above.
    if (edit_flag)
      setMenuMode(SysViewDiagram.EDIT_MODE);
    else
      setMenuMode(SysViewDiagram.RUN_MODE);

  }

  /**
   * Adds navigation buttons for traversing the diagrams to the navigation
   * button panel.
   *
   * @return the panel containing the navigation buttons
   */
  protected Container addNavigationButtons() {
    // Create a vector of the names of all parent diagrams.  Note that the
    // check for fitting the buttons across the window has been removed.
    // This was done because it corrupts the parent/child structure used for
    // generating automatic Web pages and causes a null pointer exception.
    Vector diagrams = new Vector();
    DiagramObject currDiag = this._diagram;
    while (currDiag != _diagram.getTopDiagram()) {
      diagrams.insertElementAt(currDiag.getLabel(), 0);
      currDiag = (DiagramObject)currDiag.getParent();
    }
    diagrams.insertElementAt(_diagram.getTopDiagram().getLabel(), 0);

    // Create the button panel
    JPanel buttonPanel = new JPanel();
    GridBagLayout layout = new GridBagLayout();
    GridBagConstraints constraints = new GridBagConstraints();
    buttonPanel.setLayout(layout);

    // Add the Location label
    JLabel location = new JLabel(" Diagram: ");
    location.setFont(new Font("Dialog", Font.BOLD, 12));
    int inset = 0;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.insets = new Insets(inset, 3, 0, 0);
    buttonPanel.add(location, constraints);

    // Add the buttons to the panel
    Enumeration diagram_enum = diagrams.elements();
    constraints.insets = new Insets(inset, 0, 0, 0);
    while (diagram_enum.hasMoreElements()) {
      Image image = getIconImage().getScaledInstance(-1, 15,
                                                     Image.SCALE_SMOOTH);
      ImageIcon icon = new ImageIcon(image);
      JButton button = new JButton((String)diagram_enum.nextElement(), icon);
      buttonPanel.add(button, constraints);
      if(diagram_enum.hasMoreElements()) {
        button.addActionListener(this);
        inset += 10;
        constraints.insets = new Insets(inset, 0, 0, 2);
        buttonPanel.add(new ArrowIcon(), constraints);
      } else {
        button.setFont(new Font("Dialog", Font.BOLD, 12));
      }
    }

    return buttonPanel;
  }

  /**
   * Displays the parent frame of this sub-frame.
   */
  public void showParent() {
    DiagramObject parent = _diagram.getParent();
    if (parent == null) {
      String msg = "Error: Trying to show null parent.";
      _logger.log(Level.SEVERE, msg);
      return;
    }
    parent.getFrame().display();
    setVisible(false);
  }

  /**
   * Displays the parent frame of this sub-frame with the given name. This
   * closes the current frame if it is open.
   *
   * @param  name  the String whose label the frame should match to be shown
   */
  public void showParent(String name) {
    if (_diagram.getLabel().equals(name)) {
      display();
    } else {
      DiagramObject parent = _diagram.getParent();
      if (parent == null) {
        String msg = "Error: Trying to show null parent.";
        _logger.log(Level.SEVERE, msg);
        return;
      }
      parent.getFrame().showParent(name);
      setVisible(false);
    }
  }

  /**
   * Shows the Frame of the top level Diagram.
   */
  public void showTopLevel() {

    SysViewMainFrame topLevelFrame = getTopLevel();
    topLevelFrame.display();
    topLevelFrame.closeAllChildren();
  }

  /**
   * Returns the Frame of the top level Diagram.
   * @return  the SysViewMainFrame which is the top level frame
   */
  public SysViewMainFrame getTopLevel() {

    // Get the top level DiagramObject.
    DiagramObject topLevel = _diagram.getTopDiagram();
    if (topLevel == null) {
      String msg = "Error: Trying to show null top level.";
      _logger.log(Level.SEVERE, msg);
      return null;
    }

    if ( !(topLevel instanceof DiagramObject) ) {
      String msg = "Error: Top level object is not a DiagramObject.";
      _logger.log(Level.SEVERE, msg);
      return null;
    }

    // Get its Frame.
    SysViewMainFrame topLevelFrame = (SysViewMainFrame)topLevel.getFrame();

    return topLevelFrame;
  }


  //////////////////
  // Event Handlers
  //////////////////

  /**
   * Implements the ActionListener for the File menu items.
   * This is where we actually capture the menu selection event and
   * process it.
   *
   * @author Nancy Rehak
   */
  class DiagramMenuListener implements ActionListener {

    /**
     * Called by the Java Virtual Machine when an ActionEvent
     * occurs in the File menu.
     *
     * @param  event  the event information.
     */
    public void actionPerformed(ActionEvent event)
    {
      try
      {
        JMenuItem item = (JMenuItem)event.getSource();

        if (item == _printItem) {
          Printer.getInstance().print(_frame);
        } else if (item == _exportItem) {
          Printer.getInstance().export(_frame);
        } else if (item == _closeItem) {
          setVisible(false);
        }
        else
        {
          _logger.warning( "SysViewSubFrame.DiagramMenuListener.actionPerformed");
        }
      }
      catch( Throwable t )
      {
        _logger.log(Level.SEVERE, "SysViewSubFrame.DiagramMenuListener.actionPerformed", t );
      }
    }
  }


  /**
   * Handles events from the navigation buttons.
   * @param  event  the ActionEvent issued by the button press
   */
  public void actionPerformed(ActionEvent event)
  {
    try
    {
      if (event.getSource() instanceof JButton) {
        showParent(event.getActionCommand());
        setVisible(false);
      }
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewSubFrame.actionPerformed", t );
    }
  }

  /**
   * Catches user attempt to exit by closing this window and
   * closes the frame.
   * @param  e  the WindowEvent which was generated
   */
  public void windowClosing(WindowEvent e) {
    setVisible(false);
  }

  /**
   * A JLabel containing an arrow as it's icon
   */

  public class ArrowIcon extends JLabel {
    ArrowIcon() {
      Image arrowImage = SysViewImages.getArrow();
      ImageIcon arrowIcon = new ImageIcon(arrowImage);
      setIcon(arrowIcon);
    }
  }

}


