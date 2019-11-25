// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.PopupMenu;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import java.util.Enumeration;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;
import java.util.Vector;

import edu.ucar.rap.euclid.Geometry;

import edu.ucar.rap.rapplot.RapDraw;


/********************************************************************
 * Class representing flow line objects in the Procview diagram.
 *
 * @author Nancy Rehak
 */

public class FlowLineObject extends ProcviewObject
  implements MouseListener, MouseMotionListener
{
  /**
   * Vector of points in the flow line.
   */

  Vector _points;


  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * Color to be used for drawing flow lines.
   */

  private Color _drawColor =
    Color.getColor("rap.procview.flow_line_color", Color.black);

  /**
   * Angle of arrowhead.
   */

  private double _arrowheadAngle;

  /**
   * Length of arrowhead.
   */

  private double _arrowheadLength;

  /**
   * Flag indicating if the arrowhead should be filled.
   */

  private boolean _fillArrowhead =
    Boolean.getBoolean("rap.procview.flow_line_fill_arrowhead");


  /////////////////////
  // Mouse listeners //
  /////////////////////

  /**
   * The saved canvas mouse listeners.  These need to be saved so we
   * can restore the mouse listeners after the user has entered a new
   * flow line object using the mouse.
   */

  private MouseListener _savedMouseListener;
  private MouseMotionListener _savedMouseMotionListener;

  
  //////////////////
  // Constructors //
  //////////////////

  /**********************************
   * "Null" constructor.  This creates a FlowLineObject object with
   * no points.
   *
   * @param parent     the parent diagram for this object.
   */

  public FlowLineObject(ProcviewObject parent)
  {
    super(parent, -1, -1);
    
    // Set the object priority -- flow lines shouldn't affect diagram status

    try
    {
      setPriority(PRIORITY_NONE);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    
    // Set the object status -- flow lines are always okay.

    _status = STATUS_OKAY;
    
    // Create the vector that will contain the points in the flow line.

    _points = new Vector();

    // Get the arrowhead angle from the properties

    Float arrowhead_angle =
      Float.valueOf(System.getProperty("rap.procview.flow_line_arrowhead_angle",
                                       "30.0"));
    _arrowheadAngle = arrowhead_angle.floatValue();

    // Get the arrowhead length from the properties

    Float arrowhead_length =
      Float.valueOf(System.getProperty("rap.procview.flow_line_arrowhead_len",
                                       "10.0"));
    _arrowheadLength = arrowhead_length.floatValue();

  }  // end of FlowLineObject()


  /**********************************
   * Creates a FlowLineObject from mouse input by the user.  Restores
   * the mouse handlers for the canvas to the given mouse handlers
   * when the user's input is finished.
   *
   * @param parent          the parent diagram for this object.
   * @param mouse_listener  the mouse listener for the canvas.
   * @param mouse_motion_listener
   *                        the mouse motion listener for the canvas.
   */

  public FlowLineObject(ProcviewObject parent,
			MouseListener mouse_listener,
			MouseMotionListener mouse_motion_listener)
  {
    this(parent);

    // Save the mouse listeners so they can be restored

    _savedMouseListener = mouse_listener;
    _savedMouseMotionListener = mouse_motion_listener;
    
    // Set up the new canvas mouse listeners

    Canvas canvas = getCanvas();
    
    if (_savedMouseListener != null)
      canvas.removeMouseListener(_savedMouseListener);
    if (_savedMouseMotionListener != null)
      canvas.removeMouseMotionListener(_savedMouseMotionListener);

    canvas.addMouseListener(this);
    canvas.addMouseMotionListener(this);
  }
  

  /**********************************
   * Creates a FlowLineObject from a String read from an input file.  The
   * String must be of the form:
   *     <point x> <point y>, <point x> <point y>, ...
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */

  public FlowLineObject(ProcviewObject parent, String file_line)
  {
    this(parent);

    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");

    while (tokenizer.hasMoreElements())
    {
      int point_x, point_y;

      String point_string = (String)tokenizer.nextElement();

      StringTokenizer point_tokens = new StringTokenizer(point_string, " ");

      point_x = Integer.parseInt(point_tokens.nextToken());
      point_y = Integer.parseInt(point_tokens.nextToken());

      addVertex(point_x, point_y);
    }

  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /******************************
   * Adds a vertex to the end of the flow line.
   *
   * @param pt        Point to add.
   */

  public void addVertex(Point pt)
  {
    addVertex(pt.x, pt.y);
  }


  /******************************
   * Adds a vertex to the end of the flow line.
   *
   * @param x     X coordinate.
   * @param y     Y coordinate.
   */

  public void addVertex(int x, int y)
  {
    boolean first_point = false;

    // Make sure the new point isn't too close to the last point

    try
    {
      Point last_point = (Point)_points.lastElement();

      double x_diff = (double)(last_point.x - x);
      double y_diff = (double)(last_point.y - y);

      double distance = Math.sqrt((x_diff * x_diff) + (y_diff * y_diff));

      if (distance < 10.0)
        return;
    }
    catch (NoSuchElementException e)
    {
      first_point = true;
    }

    // Add the point to the array

    Point pt = new Point(x, y);

    _points.addElement(pt);

    // Update the bounding box

    if (first_point)
    {
      _boundingBox.setLocation(pt);
      _boundingBox.setSize(1, 1);
    }
    else
    {
      if (x < _boundingBox.x)
      {
        _boundingBox.width += _boundingBox.x - x;
        _boundingBox.x = x;
      }
      else if (x > _boundingBox.x + _boundingBox.width)
      {
        _boundingBox.width = x - _boundingBox.x;
      }

      if (y < _boundingBox.y)
      {
        _boundingBox.height += _boundingBox.y - y;
        _boundingBox.y = y;
      }
      else if (y > _boundingBox.y + _boundingBox.height)
      {
        _boundingBox.height = y - _boundingBox.y;
      }

    }  // endelse - first_point

  }


  /*****************************
   * Returns the distance of this object from the given point.
   *
   * @param pt         point for determining distance.
   *
   * @return           the distance from the point to the object.
   */

  public int distance(Point pt)
  {
    return(distance(pt.x, pt.y));
  }


  /*****************************
   * Returns the distance of this object from the given point.
   *
   * @param point_x    X coordinate of point for determining distance.
   * @param point_y    Y coordinate of point for determining distance.
   *
   * @return           the distance from the point to the object.
   */

  public int distance(int point_x, int point_y)
  {
    Point proj_point = new Point(point_x, point_y);

    double min_distance = 99999;

    Enumeration enumer = _points.elements();

    Point prev_point = (Point)enumer.nextElement();

    while (enumer.hasMoreElements())
    {
      Point curr_point = (Point)enumer.nextElement();

      // Project the given point onto the current line segment

      edu.ucar.rap.euclid.Vector line_proj =
        Geometry.perpProjection(prev_point, curr_point, proj_point);

      // If the projected point is on the line segment, use the distance
      // from the point to the projected point as the distance.  If the
      // projected point isn't on the line segment, the distance should
      // be the distance between the point and the closest segment end
      // point

      double x_diff, y_diff;
      double distance;

      if (Geometry.pointOnSegment(line_proj,
                                  new edu.ucar.rap.euclid.Vector(prev_point),
                                  new edu.ucar.rap.euclid.Vector(curr_point)))
      {
        x_diff = (double)(line_proj.x - point_x);
        y_diff = (double)(line_proj.y - point_y);

        distance = Math.sqrt((x_diff * x_diff) + (y_diff * y_diff));
      }
      else
      {
	double xdiff1 = point_x - prev_point.x;
	double ydiff1 = point_y - prev_point.y;
	double dist1 = Math.sqrt((xdiff1 * xdiff1) + (ydiff1 * ydiff1));
	
	double xdiff2 = point_x - curr_point.x;
	double ydiff2 = point_y - curr_point.y;
	double dist2 = Math.sqrt((xdiff2 * xdiff2) + (ydiff2 * ydiff2));
	
	distance = Math.min(dist1, dist2);
      }

      if (distance < min_distance)
        min_distance = distance;

      // Save the previous point

      prev_point = curr_point;
    }

    return((int)Math.round(min_distance));

  }  // end of distance()

  /****************************
   * Returns true if the given point is inside the flow line object,
   * false otherwise.
   *
   * @param pt        point to check.
   *
   * @return          true if the given point is inside the server
   *                    object, false otherwise.
   */

  public boolean isInside(Point pt)
  {
    if (distance(pt) < 5)
      return(true);

    return(false);
  } // end of isInside()


  /////////////////////
  // Drawing methods //
  /////////////////////

  /***********************
   * Draws the flow line object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */

  public void draw(Graphics g)
  {
    Point prev_point, curr_point;

    Enumeration enumer = _points.elements();

    if (enumer.hasMoreElements())
      prev_point = (Point)enumer.nextElement();
    else
      return;
    
    g.setColor(_drawColor);

    while (enumer.hasMoreElements())
    {
      curr_point = (Point)enumer.nextElement();

      g.drawLine(prev_point.x, prev_point.y,
                 curr_point.x, curr_point.y);

      prev_point = curr_point;
    }  // endwhile

    // Draw an arrow for the last segment

    int num_points = _points.size();

    if (num_points > 1)
    {
      if (_fillArrowhead)
        RapDraw.fillArrow(g,
                          (Point)_points.elementAt(num_points-2),
                          (Point)_points.elementAt(num_points-1),
                          _arrowheadAngle, _arrowheadLength);
      else
        RapDraw.drawArrow(g,
                          (Point)_points.elementAt(num_points-2),
                          (Point)_points.elementAt(num_points-1),
                          _arrowheadAngle, _arrowheadLength);
    }

  }  // end of draw()


  /**************************
   * Draws the outline of the object on the given Graphics at the object's
   * current location.
   *
   * @param g       Graphics object to use for drawing.
   */

  public void drawOutline(Graphics g)
  {
    draw(g);
  }


  /**************************
   * Draws the outline of the object on the given Graphics at the given
   * location.
   *
   * @param g       Graphics object to use for drawing.
   * @param pt      location for outline drawing.
   */

  public void drawOutline(Graphics g, Point pt)
  {
    draw(g);
  }


  ////////////////////
  // Event handlers //
  ////////////////////

  /********************************
   * Creates the popup menu for this object.
   */

  protected void createPopup()
  {
    _popupMenu = new PopupMenu();

    _popupMenu.add(_deleteObjectItem);

    getCanvas().add(_popupMenu);
    
    return;
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /********************************
   * Returns a string representation of the FlowLineObject object.  This
   * is the string which must be written to the file representing the
   * Procview diagram.
   *
   * @return       string representation of object.
   */

  public String toString()
  {
    String return_string;
    Point last_point = (Point)_points.lastElement();

    return_string = ProcviewObject.FILE_FLOW_LINE_STRING;

    Enumeration enumer = _points.elements();

    while (enumer.hasMoreElements())
    {
      Point point = (Point)enumer.nextElement();

      return_string = return_string + " " + String.valueOf(point.x) +
        " " + String.valueOf(point.y);

      if (point != last_point)
        return_string = return_string + ",";

    }  // endwhile

    return(return_string);
  }


  //////////////////////////////////
  // MouseListener implementation //
  //////////////////////////////////

  // Variables for drawing temporary line when creating flow lines

  private Point _lastPt = null;

  private Point _tempPt = null;

  private boolean _mouseClicked = false;

  /*******************************
   * Method called by the Java Virtual Machine when a mouse clicked
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseClicked(MouseEvent e)
  {
    Canvas canvas = getCanvas();
    
    Graphics graphics = canvas.getGraphics();

    if (e.getClickCount() > 1)
    {
      /*
       * This is a double click.  End the flow line here.
       * Restore the canvas mouse listeners.
       */

      // Erase any temporary line

      if (_tempPt != null)
      {
        graphics.setXORMode(Color.white);
        graphics.setColor(_drawColor);

	if (_lastPt != null)
	  graphics.drawLine(_lastPt.x, _lastPt.y,
			    _tempPt.x, _tempPt.y);

        graphics.setPaintMode();
      }

      _mouseClicked = false;
      _tempPt = null;

      // Repaint the canvas

      canvas.repaint();
      
      // Restore the canvas mouse handlers

      canvas.removeMouseListener(this);
      canvas.removeMouseMotionListener(this);
      
      if (_savedMouseListener != null)
	canvas.addMouseListener(_savedMouseListener);
      if (_savedMouseMotionListener != null)
	canvas.addMouseMotionListener(_savedMouseMotionListener);
    }
    else
    {
      /*
       * This is a single click.  Add the new vertex to the flow
       * line object and draw this line segment.
       */

      Point current_point = e.getPoint();

      // Check to see if the shift key is being held down

      if (e.isShiftDown() && _lastPt != null)
      {
        current_point = Geometry.constrainPointOnLine(_lastPt.x, _lastPt.y,
                                                      current_point);
      }

      addVertex(current_point);

      if (_lastPt != null)
        graphics.drawLine(_lastPt.x, _lastPt.y,
			  current_point.x, current_point.y);

      _lastPt = current_point;

      _mouseClicked = true;
    }

    graphics.dispose();
  }


  public void mouseEntered(MouseEvent e) {}
  public void mouseExited(MouseEvent e) {}
  public void mousePressed(MouseEvent e) {}
  public void mouseReleased(MouseEvent e) {}
  
  ////////////////////////////////////////
  // MouseMotionListener implementation //
  ////////////////////////////////////////

  /*******************************
   * Method called by the Java Virtual Machine when a mouse moved
   * event occurs in the canvas.
   *
   * @param e the event information.
   */

  public void mouseMoved(MouseEvent e)
  {
    Graphics graphics = getCanvas().getGraphics();

    graphics.setXORMode(Color.white);
    graphics.setColor(_drawColor);

    // Erase the previous line
    
    if (_tempPt != null && _lastPt != null)
      graphics.drawLine(_lastPt.x, _lastPt.y,
			_tempPt.x, _tempPt.y);

    // Draw a temporary line to the current location

    if (_mouseClicked)
    {
      Point current_point = e.getPoint();

      // Check to see if the shift key is being held down

      if (e.isShiftDown() && _lastPt != null)
      {
        current_point = Geometry.constrainPointOnLine(_lastPt.x, _lastPt.y,
                                                      current_point);
      }

      _tempPt = current_point;

      graphics.drawLine(_lastPt.x, _lastPt.y,
			_tempPt.x, _tempPt.y);

    }

    graphics.setPaintMode();
    graphics.dispose();
  }

  public void mouseDragged(MouseEvent e) {}


  ////////////////////
  // Access Methods //
  ////////////////////

}  // end of class FlowLineObject
