// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewMainFrame
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

import java.io.IOException;
import java.util.logging.*;

import edu.ucar.rap.graphics.AskDialog;
import edu.ucar.rap.graphics.ImageUtilities;
import edu.ucar.rap.sysview.params.*;

/**
 * Class representing the main window used by the SysView application.
 *
 * @author Nancy Rehak, Arnaud Dumont
 */
public class SysViewMainFrame extends SysViewFrame {

  ////////////
  // Logger //
  ////////////

  private static Logger _logger = Logger.getLogger(SysViewMainFrame.class.getName());

  //////////////////
  // Constructors //
  //////////////////

  /**
   * SysViewMainFrame constructor.
   *
   * @param title    default title string for the frame.
   * @param diagram  diagram being displayed in the frame.
   * @param edit_flag  a boolean indicating if this frame is initially editable
   * @param display_last_query_time
   *                  flag indicating whether to display the last query time
   */
  public SysViewMainFrame(String title, DiagramObject diagram,
                          boolean edit_flag, boolean display_last_query_time) {

    super(title, diagram, display_last_query_time);

    // Start off in the correct mode. Because this sets the menu states, it
    // must be called after fillMenus above.
    if (edit_flag)
      setMenuMode(SysViewDiagram.EDIT_MODE);
    else
      setMenuMode(SysViewDiagram.RUN_MODE);

    // add listener for resizing and moving
	    
    addComponentListener(new MoveResizeListener());

 }

  /**
   * Adds navigation buttons for traversing the diagrams to the navigation
   * button panel.
   *
   * @return  a panel containing a title and navigation buttons
   */
  protected Container addNavigationButtons() {
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    JLabel location = new JLabel(" Diagram: ");
    location.setFont(new Font("Dialog", Font.BOLD, 12));
    buttonPanel.add(location);

    if (_diagram == null) {
	System.err.println("_diagram is null");
    }
    if (getIconImage() == null) {
	System.err.println("getIconImage() is null");
    }

    Image image = getIconImage().getScaledInstance(-1, 15,
                                                   Image.SCALE_SMOOTH);
    ImageIcon icon = new ImageIcon(image);
    JButton button = new JButton(_diagram.getLabel(), icon);
    button.setFont(new Font("Dialog", Font.BOLD, 12));
    buttonPanel.add(button);

    return buttonPanel;
  }

  /**
   * Displays the parent frame of this frame, which in this case is itself.
   */
  public void showParent() {
    display();
  }

  /**
   * Displays the parent frame of this sub-frame with the given name. This
   * does not close any frames.
   *
   * @param  name  the String whose label the frame should match to be shown
   */
  public void showParent(String name) {
    if (_diagram.getLabel().equals(name)) {
      display();
    } else {
      String msg = "No frame with the label \"" + name + "\" found!";
      _logger.log(Level.SEVERE, msg);
    }
  }

  /**
   * Returns the Frame of the top level Diagram.
   * @return  the SysViewMainFrame which is the top level frame
   */
  public SysViewMainFrame getTopLevel() {
    return this;
  }

  /**
   * Shows the Frame of the top level Diagram.
   */
  public void showTopLevel() {
    display();
    closeAllChildren();
  }

  /**
   * Catches user attempt to exit by closing the main window and
   * prompts for a confirmation.
   * @param  e  the WindowEvent which was generated
   */
  public void windowClosing(WindowEvent e)
  {

    String title = "Quit?";
    String message[] = {
      "Are you sure you want to quit?"
    };
    this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    int result = JOptionPane.showConfirmDialog
      (this, message, title,
       JOptionPane.YES_NO_OPTION,
       JOptionPane.WARNING_MESSAGE);
    if (result == JOptionPane.YES_OPTION) {
      SysViewDiagram.getInstance().stopAllThreads();
      System.exit(0);
    }
  }

  /**
   * Catches user attempt to iconify the main window and closes the window
   * @param  e  the WindowEvent which was generated
   */
  public void windowIconified(WindowEvent e) {
    //  windowClosing(e);
  }

  ////////////////////////////////////////////////////
  // Move/resize listener
  // Set window parameters accordingly
  
  private class MoveResizeListener extends ComponentAdapter
  {
    
    public void componentMoved(ComponentEvent e) {
      Parameters params = Parameters.getInstance();
      int paramX = params.diagram.windowX.getValue();
      int paramY = params.diagram.windowY.getValue();
      if (paramX != getX() || paramY != getY()) {
	params.diagram.windowX.setValue(getX());
	params.diagram.windowY.setValue(getY());
      }
    }
    
    public void componentResized(ComponentEvent e) {
      Parameters params = Parameters.getInstance();
      int paramWidth = params.diagram.windowWidth.getValue();
      int paramHeight = params.diagram.windowHeight.getValue();
      if (paramWidth != getWidth() || paramHeight != getHeight()) {
	params.diagram.windowWidth.setValue(getWidth());
	params.diagram.windowHeight.setValue(getHeight());
      }
    }
    
  }
  
}










