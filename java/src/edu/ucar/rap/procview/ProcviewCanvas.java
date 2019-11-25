// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;


/***********************************************************************
 * Class implementing the canvas where the procview diagram is displayed.
 *
 * @author Nancy Rehak
 */

public class ProcviewCanvas extends Canvas
  implements MouseListener, MouseMotionListener
{
  /**
   * The Procview object list displayed in this canvas.
   */

  DiagramObject _diagram;

  /**
   * Currently selected object in the canvas.
   */

  protected ProcviewObject _selectedObject = null;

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
    Color.getColor("rap.procview.grid_color", Color.gray);

  /**
   * Intervals for rendering grid lines.
   */

  private int _gridXInterval =
    Integer.getInteger("rap.procview.grid_x_interval", 50).intValue();

  private int _gridYInterval =
    Integer.getInteger("rap.procview.grid_y_interval", 50).intValue();


  //////////////////
  // Constructors //
  //////////////////

  /********************************
   * Constructor.
   */

  public ProcviewCanvas(DiagramObject diagram)
  {
    super();

    // Save the diagram

    _diagram = diagram;

    // Initialize the mouse handlers

    addMouseListener(this);
    addMouseMotionListener(this);
    
  }  // end of ProcviewCanvas()


  /////////////////////
  // Utility methods //
  /////////////////////

  /********************************
   * Paints the Procview diagram in the canvas.
   *
   * @param g the graphic object to be used for drawing.
   */

  public void paint(Graphics g)
  {
    if (_gridOn)
      draw_grid(g);

    _diagram.drawChildren(g);
  }  // end of paint()


  /********************************
   * Paints the Procview diagram in the canvas, to avoid flashing.
   *
   * @param g the graphic object to be used for drawing.
   */

  public void update(Graphics g)
  {
    paint(g);
  }  // end of update()


  /********************************
   * Clears the canvas.
   */

  public void clear()
  {
    Graphics g = getGraphics();
    Dimension size = getSize();
    
    g.clearRect(0, 0, size.width, size.height);
  }  // end of clear()


  /********************************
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

    for (x = 50; x < canvas_size.width; x += 50)
      g.drawLine(x, 0,
                 x, canvas_size.height);

    // Draw the horizontal lines

    int y;

    for (y = 50; y < canvas_size.height; y += 50)
      g.drawLine(0, y,
                 canvas_size.width, y);
  }


  //////////////////////////////////
  // MouseListener implementation //
  //////////////////////////////////

  /*******************************
   * Method called by the Java Virtual Machine when a mouse clicked
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseClicked(MouseEvent e)
  {
    if (_selectedObject != null)
      _selectedObject.handleMouseEvent(e);
  }


  /*******************************
   * Method called by the Java Virtual Machine when a mouse entered
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseEntered(MouseEvent e)
  {
    if (_selectedObject != null)
      _selectedObject.handleMouseEvent(e);
  }


  /*******************************
   * Method called by the Java Virtual Machine when a mouse exited
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseExited(MouseEvent e)
  {
    if (_selectedObject != null)
      _selectedObject.handleMouseEvent(e);
  }


  /*******************************
   * Method called by the Java Virtual Machine when a mouse pressed
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mousePressed(MouseEvent e)
  {
    _selectedObject = _diagram.findChild(e.getPoint());
    
    if (_selectedObject != null)
      _selectedObject.handleMouseEvent(e);
  }


  /*******************************
   * Method called by the Java Virtual Machine when a mouse released
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseReleased(MouseEvent e)
  {
    if (_selectedObject != null)
    {
      _selectedObject.handleMouseEvent(e);
      _selectedObject = null;
    }
  }


  ////////////////////////////////////////
  // MouseMotionListener implementation //
  ////////////////////////////////////////

  /*******************************
   * Method called by the Java Virtual Machine when a mouse dragged
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseDragged(MouseEvent e)
  {
    if (_selectedObject != null)
      _selectedObject.handleMouseEvent(e);
  }


  /*******************************
   * Method called by the Java Virtual Machine when a mouse moved
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseMoved(MouseEvent e)
  {
    if (_selectedObject != null)
      _selectedObject.handleMouseEvent(e);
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


  public ProcviewObject getDiagram()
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
