// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewCanvas
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import java.util.Enumeration;
import java.util.logging.*;
import java.util.*;

import edu.ucar.rap.sysview.params.Parameters;

/***********************************************************************
 * Class implementing the canvas where the sysview diagram is displayed.
 *
 * @author Nancy Rehak
 */

public class SysViewCanvas extends JPanel
    implements ActionListener, MouseListener, MouseMotionListener, KeyListener

{
  /**
   * Logger
   */

  private static Logger _logger = Logger.getLogger(SysViewCanvas.class.getName());

  /**
   * The SysView object list displayed in this canvas.
   */

  DiagramObject _diagram;

  /**
   * Currently selected object in the canvas.
   */

  protected SysViewObject _selectedObject = null;
  protected SysViewObject _prevSelectedObject = null;

  ///////////////////////////
  // Rendering information //
  ///////////////////////////

  /**
   * Flag indicating if the grid (used for guidance when drawing) should
   * be drawn.
   */

  private boolean _gridOn;

  /**
   * Color for rendering grid.
   */

  private Color _gridColor =
        Parameters.getInstance().diagram.gridColor.getValue();
  //Color.getColor("rap.sysview.grid_color", Color.gray);

  /**
   * Intervals for rendering grid lines.
   */

  private static int _gridXInterval =
          Parameters.getInstance().diagram.gridRes.getValue();
    //Integer.getInteger("rap.sysview.grid_x_interval", 50).intValue();

  private static int _gridYInterval =
      Parameters.getInstance().diagram.gridRes.getValue();
//    Integer.getInteger("rap.sysview.grid_y_interval", 50).intValue();

  ///////////////////////
  // Popup menu fields //
  ///////////////////////

  /**
   * The popup menu for this object.
   */

  protected JPopupMenu _pasteMenu;

  /**
   * The menu items in the popup menu.
   */

  protected JMenuItem _pasteObjectItem;

  /**
   * The location of the popup menu.
   */

  protected Point _menuLocation;

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Constructor.
   */
  public SysViewCanvas(DiagramObject diagram)
  {
    super();

    // Save the diagram

    _diagram = diagram;

    // Initialize the mouse handlers

    addMouseListener(this);
    addMouseMotionListener(this);
    addKeyListener(this);

    // create the popup menu
    _pasteObjectItem = new JMenuItem("Paste Object");
    _pasteObjectItem.addActionListener(this);
    _pasteMenu = new JPopupMenu();
    _pasteMenu.add(_pasteObjectItem);
    add(_pasteMenu);
  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Paints the SysView diagram in the canvas.
   *
   * @param g the graphic object to be used for drawing.
   */
  private void _paint(Graphics g)
  {
    if (_gridOn) {
      draw_grid(g);
    }
    _diagram.drawChildren(g);
  }

  /**
   * overload paintComponent
   *
   * @param g the graphic object to be used for drawing.
   */
  
  public void paintComponent (Graphics g) {
    super.paintComponent(g);
    _paint(g);
  }
    
  /**
   * Clears the canvas.
   */
  public void clear()
  {
    Graphics g = getGraphics();
    if(g != null) {
      try {
        Dimension size = getSize();

        g.clearRect(0, 0, size.width, size.height);
      } finally {
        g.dispose();
      }
    }
  }

  /**
   * Override the <code>doLayout</code> method in <code>Component</code>
   * so that the objects are sized properly before being drawn.
   */
  public void doLayout() {

    Enumeration child_enum = _diagram.getChildren();
    while (child_enum.hasMoreElements()) {
      SysViewObject object = (SysViewObject)child_enum.nextElement();
      object.doLayout();
    }

    super.doLayout();
  }

  /**
   * Draws the grid used for guidance when editing.
   *
   * @param g the graphic object to be used for drawing.
   */
  private void draw_grid(Graphics g)
  {
    g.setColor(_gridColor);

    Dimension canvas_size = getSize();

    // Draw the vertical lines

    int x;

    // for (x = 50; x < canvas_size.width; x += 50)
     for (x = _gridXInterval; x < canvas_size.width; x += _gridXInterval)
      g.drawLine(x, 0,
                 x, canvas_size.height);

    // Draw the horizontal lines

    int y;

    //for (y = 50; y < canvas_size.height; y += 50)
    for (y = _gridYInterval; y < canvas_size.height; y += _gridYInterval)
      g.drawLine(0, y,
                 canvas_size.width, y);
  }

  //////////////////////////////////
  // MouseListener implementation //
  //////////////////////////////////

  /**
   * Method called by the Java Virtual Machine when a mouse clicked
   * event occurs in the canvas.
   *
   * @param e the event information.
   */
  public void mouseClicked(MouseEvent e)
  {
    try
    {
      if (_selectedObject != null)
        _selectedObject.handleMouseEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mouseClicked", t );
    }
  }

  /**
   * Method called by the Java Virtual Machine when a mouse entered
   * event occurs in the canvas.
   *
   * @param e the event information.
   */
  public void mouseEntered(MouseEvent e)
  {
    try
    {
      if (_selectedObject != null)
        _selectedObject.handleMouseEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mouseEntered", t );
    }
  }

  /**
   * Method called by the Java Virtual Machine when a mouse exited
   * event occurs in the canvas.
   *
   * @param e the event information.
   */
  public void mouseExited(MouseEvent e)
  {
    try
    {
      if (_selectedObject != null)
        _selectedObject.handleMouseEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mouseExited", t );
    }
  }

  /**
   * Method called by the Java Virtual Machine when a mouse pressed
   * event occurs in the canvas.
   *
   * @param e the event information.
   */
  public void mousePressed(MouseEvent e)
  {
    try
    {
      // see if the user clicked on an object
      _selectedObject = _diagram.findChild(e.getPoint());

      if (_selectedObject != null) {
        // object selected, so pass event to that object
        _selectedObject.handleMouseEvent(e);
      } else {
        // no object selected, show the past popup
        if(e.isPopupTrigger()) {
          _menuLocation = new Point(e.getX(), e.getY());
          _pasteMenu.show(this, e.getX(), e.getY());
        }
      }
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mousePressed", t );
    }
  }

  /**
   * Method called by the Java Virtual Machine when a mouse released
   * event occurs in the canvas.
   *
   * @param e the event information.
   */
  public void mouseReleased(MouseEvent e)
  {
    try
    {
      if (_selectedObject != null)
      {
        _selectedObject.handleMouseEvent(e);
	_prevSelectedObject = _selectedObject;
        _selectedObject = null;
      }
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mouseReleased", t );
    }
    requestFocusInWindow();

  }


  ////////////////////////////////////////
  // MouseMotionListener implementation //
  ////////////////////////////////////////

  /**
   * Method called by the Java Virtual Machine when a mouse dragged
   * event occurs in the canvas.
   *
   * @param e the event information.
   */
  public void mouseDragged(MouseEvent e)
  {
    try
    {
      if (_selectedObject != null)
        _selectedObject.handleMouseEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mouseDragged", t );
    }
  }


  /*******************************
   * Method called by the Java Virtual Machine when a mouse moved
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseMoved(MouseEvent e)
  {
    try
    {
      if (_selectedObject != null)
        _selectedObject.handleMouseEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.mouseMoved", t );
    }
  }

  //////////////////////////////////
  // KeyListener implementation //
  //////////////////////////////////

  /**
   * Method called by the Java Virtual Machine when a key pressed
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void keyPressed(KeyEvent e)
  {
    try
    {
      if (_prevSelectedObject != null)
	_prevSelectedObject.handleKeyEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.keyPressed", t );
    }
  }

  /**
   * Method called by the Java Virtual Machine when a key released
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void keyReleased(KeyEvent e)
  {
    try
    {
      if (_prevSelectedObject != null)
	_prevSelectedObject.handleKeyEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.keyReleased", t );
    }
  }

  /**
   * Method called by the Java Virtual Machine when a key typed
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void keyTyped(KeyEvent e)
  {
    try
    {
      if (_prevSelectedObject != null)
	_prevSelectedObject.handleKeyEvent(e);
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.keyTyped", t );
    }
  }

  ///////////////////////////////////
  // ActionListener implementation //
  ///////////////////////////////////

  /*******************************
   * Method called by the Java Virtual Machine when a mouse
   * click is detected on an action component.
   *
   * @param e the event information.
   */

  public void actionPerformed(ActionEvent e)
  {
    try
    {
      if(e.getSource() == _pasteObjectItem) {
        Clipboard.getInstance().paste(_diagram, _menuLocation);
        repaint();
      }
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "SysViewCanvas.actionPerformed", t );
    }
  }

  ////////////////////
  // Access Methods //
  ////////////////////

  public Dimension getPreferredSize()
  {
    if (_diagram == null)
      return new Dimension(300, 300);
    else
      return _diagram.getDimensions();
  }


  public Dimension getMinimumSize()
  {
    if (_diagram == null)
      return new Dimension(300, 300);
    else
      return _diagram.getDimensions();
  }


  public Dimension getMaximumSize()
  {
    if (_diagram == null)
      return new Dimension(300, 300);
    else
      return _diagram.getDimensions();
  }


  public SysViewObject getDiagram()
  {
    return _diagram;
  }


  public MouseListener getMouseListener()
  {
    return this;
  }


  public MouseMotionListener getMouseMotionListener()
  {
    return this;
  }


  /***********************
   * Sets the current grid display state.  Note that the grid will not
   * display in Run mode regardless of the grid state value.
   *
   * @param state        the new state for the grid.
   */

  public void setGridState(boolean state)
  {
    _gridOn = state;

    if (_gridOn)
      repaint();
    else
    {
      clear();
      repaint();
    }

  }

}  // end of class ProviewCanvas


