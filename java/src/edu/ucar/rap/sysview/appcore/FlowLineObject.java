// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * FlowLineObject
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
import java.util.NoSuchElementException;
import java.util.StringTokenizer;
import java.util.*;
import java.util.logging.*;

import edu.ucar.rap.euclid.Geometry;
import edu.ucar.rap.rapplot.RapDraw;
import edu.ucar.rap.sysview.params.Parameters;


/********************************************************************
 * Class representing flow line objects in the SysView diagram.
 *
 * @author Nancy Rehak
 */

public class FlowLineObject extends SysViewObject
  implements Cloneable,
             MouseListener,
             MouseMotionListener
{
  /**
   * The logger for the class
   */

  private static Logger _logger = Logger.getLogger(FlowLineObject.class.getName());

  /**
   * Vector of points in the flow line.
   */

  Vector _points;

  /**
   * Arrow head position
   */

  // No arrow head
  //    -----
  public static final int ARROW_HEAD_NONE = 0;

  // Tail of arrow (end) - Default
  //    ----->
  public static final int ARROW_HEAD_TAIL = 1;

  // Head of arrow (start)
  //    <-----
  public static final int ARROW_HEAD_HEAD = 2;

  // Double arrow heads
  //    <---->
  public static final int ARROW_HEAD_DOUBLE  = 3;

  private int myArrowHeadType;

  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * Color to be used for drawing flow lines.
   */

  private Color _drawColor =
    Color.getColor("rap.sysview.flow_line_color", Color.black);

  /**
   * Color to be used for drawing an outline of the flow lines.
   */

  private Color _outlineColor =
    Color.getColor("rap.sysview.flow_line_outline_color", Color.black);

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

  private boolean _fillArrowhead = Parameters.getInstance().flowline.fillArrowHead.getValue();
    //Boolean.getBoolean("rap.sysview.flow_line_fill_arrowhead");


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

  public FlowLineObject(DiagramObject parent)
  {
    super(parent, -1, -1);

    // Create the vector that will contain the points in the flow line.

    _points = new Vector();

    // Get the arrowhead angle from the properties
    Parameters p = Parameters.getInstance();
    Float arrowhead_angle = new Float(p.flowline.arrowHeadAngle.getValue());
      //Float.valueOf(System.getProperty("rap.sysview.flow_line_arrowhead_angle",
      //                                 "30.0"));
    _arrowheadAngle = arrowhead_angle.floatValue();

    // Get the arrowhead length from the properties

    Float arrowhead_length =new Float(p.flowline.arrowHeadLength.getValue());
    //  Float.valueOf(System.getProperty("rap.sysview.flow_line_arrowhead_len",
      //                                 "10.0"));
    _arrowheadLength = arrowhead_length.floatValue();

    myArrowHeadType = ARROW_HEAD_TAIL;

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

  public FlowLineObject(DiagramObject parent,
                        MouseListener mouse_listener,
                        MouseMotionListener mouse_motion_listener)
  {
    this(parent);

    // Save the mouse listeners so they can be restored

    _savedMouseListener = mouse_listener;
    _savedMouseMotionListener = mouse_motion_listener;

    // Set up the new canvas mouse listeners

    JPanel canvas = getCanvas();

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
   *     <point x> <point y>, <point x> <point y>, ... [,<description>]
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */
  public FlowLineObject(DiagramObject parent, String file_line) {
    this(parent);

    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");
    String token = null;

    // Set my draw "on-top" flag
    token = tokenizer.nextToken();
    if (token == null) token = "true";
    onTop(Boolean.valueOf(token));

    // Get my arrow head position
    if (tokenizer.hasMoreElements()) {
      token = tokenizer.nextToken();
      if (token == null) token = "1"; // Set it to 1, whatever that means...
      setArrowHeadType(Integer.parseInt(token));
    }

    while (tokenizer.hasMoreElements())
    {
      token = (String)tokenizer.nextElement();

      // Check whether this is the description
      if (token.charAt(0) == '"') {
        setDescription(decodeNL(token.substring(1,token.length()-1)));
        break;
      }

      // Or a set of points
      int point_x, point_y;
      StringTokenizer point_tokens = new StringTokenizer(token, " ");

      token = point_tokens.nextToken();
      if (token == null) token = "0";
      point_x = Integer.parseInt(token);
      token = point_tokens.nextToken();
      if (token == null) token = "0";
      point_y = Integer.parseInt(token);

      addVertex(point_x, point_y);
    }
  }

  public FlowLineObject(DiagramObject parent, FlowLineConfig config)
  {
    this(parent);
    try
    {
      onTop( Boolean.valueOf( config.onTop ) );
      setArrowHeadType(Integer.parseInt(config.arrow));
      setDescription( decodeNL(config.description ));
      Vector points = config.vertices;
      if( points.size() < 2 )
      {
        throw new Exception( "Need more than one vertex to make a FlowLine." );
      }
      Iterator it = points.iterator();
      while( it.hasNext() )
      {
        VertexConfig vc = (VertexConfig) it.next();
        int x = Integer.parseInt( vc.xloc );
        int y = Integer.parseInt( vc.yloc );
        addVertex( x, y );
      }
    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "Can't configure FlowLine Object in Diagram", t );
    }
  }

  /**********************************
   * Creates a new FlowLineObject which is a copy of this FlowLineObject.
   * This is done by calling the constructor and passing it its parent
   * and string representation. This is essentially the same mechanism
   * used when creating an object read from a file.
   *
   * @return   new SysViewObject which is a copy of this
   */

  public SysViewObject copy() {

    // make a new copy of this object
    FlowLineObject copy = new FlowLineObject(this.getParent(), this.toString());

    return copy;
  }

  public Config makeConfig()
  {
    FlowLineConfig config = new FlowLineConfig();
    config.onTop = "" + this.onTop();
    config.arrow = "" + this.getArrowHeadType();
    config.description = "" + this.getDescription();
    Enumeration points = _points.elements();
    while (points.hasMoreElements())
    {
      Point p = (Point) points.nextElement();
      VertexConfig vc = new VertexConfig( p );
      config.vertices.add( vc );
    }
    return config;
  }

  /****************************
   * Edit the object definition
   *
   */

  protected void editObj(JFrame frame)
  {
    // Create the appropriate popup
    FlowLinePopup popup =
      new FlowLinePopup(this,
                        frame,
                        "Edit FlowLine",
                        getCanvas(),
                        true);

    popup.createEditWindow(100, 150);
    popup.setDataFields();
    popup.setVisible(true);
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
      updateBoundingBox();
    }
  }

  /****************************
   * Updates the internal bounding box information based on the
   * object's current location and size.
   */

  private void updateBoundingBox()
  {
    Enumeration point_enum = _points.elements();
    Point point = (Point)point_enum.nextElement();
    _boundingBox.x = point.x;
    _boundingBox.y = point.y;
    _boundingBox.width = 0;
    _boundingBox.height = 0;

    while (point_enum.hasMoreElements()) {
      point = (Point)point_enum.nextElement();

      if (point.x < _boundingBox.x)
      {
        _boundingBox.width += _boundingBox.x - point.x;
        _boundingBox.x = point.x;
      }
      else if (point.x > _boundingBox.x + _boundingBox.width)
      {
        _boundingBox.width = point.x - _boundingBox.x;
      }

      if (point.y < _boundingBox.y)
      {
        _boundingBox.height += _boundingBox.y - point.y;
        _boundingBox.y = point.y;
      }
      else if (point.y > _boundingBox.y + _boundingBox.height)
      {
        _boundingBox.height = point.y - _boundingBox.y;
      }
      super.setLocation(new Point(_boundingBox.x, _boundingBox.y));

    }
  }

  /**********************
   * Set the object's location. This method overrides the
   * <code>setLocation</code> method in the <code>SysViewObject</code>
   * class to shift the object's points to their new absolute locations.
   *
   * @param pt        the object's new location.
   */

  public void setLocation(Point pt)
  {
    // shift all of the existing points to their new locations
    int shift_x = pt.x - _boundingBox.x;
    int shift_y = pt.y - _boundingBox.y;
    Point point;
    Enumeration point_enum = _points.elements();
    while (point_enum.hasMoreElements()) {
      point = (Point)point_enum.nextElement();
      point.translate(shift_x, shift_y);
    }
    updateBoundingBox();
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

    Enumeration point_enum = _points.elements();

    Point prev_point = (Point)point_enum.nextElement();

    while (point_enum.hasMoreElements())
    {
      Point curr_point = (Point)point_enum.nextElement();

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

    Enumeration point_enum = _points.elements();

    if (point_enum.hasMoreElements())
      prev_point = (Point)point_enum.nextElement();
    else
      return;

    g.setColor(_drawColor);

    while (point_enum.hasMoreElements())
    {
      curr_point = (Point)point_enum.nextElement();

      g.drawLine(prev_point.x, prev_point.y,
                 curr_point.x, curr_point.y);

      prev_point = curr_point;
    }  // endwhile

    // Draw an arrow for the last segment

    int num_points = _points.size();

    if (num_points > 1)
    {
      if ((myArrowHeadType == ARROW_HEAD_DOUBLE) ||
          (myArrowHeadType == ARROW_HEAD_TAIL))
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

      if ((myArrowHeadType == ARROW_HEAD_DOUBLE) ||
          (myArrowHeadType == ARROW_HEAD_HEAD))
      {
        if (_fillArrowhead)
          RapDraw.fillArrow(g,
                            (Point)_points.elementAt(1),
                            (Point)_points.elementAt(0),
                            _arrowheadAngle, _arrowheadLength);
        else
          RapDraw.drawArrow(g,
                            (Point)_points.elementAt(1),
                            (Point)_points.elementAt(0),
                            _arrowheadAngle, _arrowheadLength);
      }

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

    Point prev_point, curr_point;
    int shift_x = pt.x - _boundingBox.x;
    int shift_y = pt.y - _boundingBox.y;

    Enumeration point_enum = _points.elements();

    if (point_enum.hasMoreElements())
      prev_point = (Point)point_enum.nextElement();
    else
      return;

    g.setColor(_outlineColor);

    while (point_enum.hasMoreElements())
    {
      curr_point = (Point)point_enum.nextElement();

      g.drawLine(prev_point.x + shift_x, prev_point.y + shift_y,
                 curr_point.x + shift_x, curr_point.y + shift_y);

      prev_point = curr_point;
    }

    // Draw any arrows
    int num_points = _points.size();

    if (num_points > 1)
    {
      if ((myArrowHeadType == ARROW_HEAD_DOUBLE) ||
          (myArrowHeadType == ARROW_HEAD_TAIL))
      {
        Point start = new Point((Point)_points.elementAt(num_points-2));
        Point end   = new Point((Point)_points.elementAt(num_points-1));
        start.translate(shift_x,shift_y);
        end.translate(shift_x,shift_y);
        g.drawLine(start.x, start.y, end.x, end.y);
        RapDraw.drawArrow(g, start, end,
                          _arrowheadAngle, _arrowheadLength);
      }

      if ((myArrowHeadType == ARROW_HEAD_DOUBLE) ||
          (myArrowHeadType == ARROW_HEAD_HEAD))
      {
        Point start = new Point((Point)_points.elementAt(1));
        Point end   = new Point((Point)_points.elementAt(0));
        start.translate(shift_x,shift_y);
        end.translate(shift_x,shift_y);
        g.drawLine(start.x, start.y, end.x, end.y);
        RapDraw.drawArrow(g, start, end,
                          _arrowheadAngle, _arrowheadLength);
      }
    }
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /********************************
   * Returns a string representation of the FlowLineObject object.  This
   * is the string which must be written to the file representing the
   * SysView diagram.
   *
   * @return       string representation of object.
   */

  public String toString()
  {
    return (SysViewObject.FILE_FLOW_LINE_STRING + " " + super.toString() + ","
            + myArrowHeadType + "," + verticesToString() + ",\""
            + encodeNL(getDescription()) + "\"");
  }

  public String verticesToString()
  {
    // Prevent invalid string from being written to file.
    //
    if (_points.size() < 2) {
      addVertex(0, 0);
      addVertex(100, 100);
    }

    Point last_point = (Point)_points.lastElement();
    String return_string = "";

    Enumeration point_enum = _points.elements();

    while (point_enum.hasMoreElements())
    {
      Point point = (Point)point_enum.nextElement();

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
    JPanel canvas = getCanvas();
    Graphics graphics = canvas.getGraphics();
    try {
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

          if (_lastPt != null) {
            graphics.drawLine(_lastPt.x, _lastPt.y, _tempPt.x, _tempPt.y);
          }
          graphics.setPaintMode();
        }

        _mouseClicked = false;
        _tempPt = null;

        // Repaint the canvas
        canvas.repaint();

        // Restore the canvas mouse handlers
        canvas.removeMouseListener(this);
        canvas.removeMouseMotionListener(this);

        if (_savedMouseListener != null) {
          canvas.addMouseListener(_savedMouseListener);
        }
        if (_savedMouseMotionListener != null) {
          canvas.addMouseMotionListener(_savedMouseMotionListener);
        }
      } else {
        /*
         * This is a single click.  Add the new vertex to the flow
         * line object and draw this line segment.
         */

        Point current_point = e.getPoint();

        // Check to see if the shift key is being held down
        if (e.isShiftDown() && _lastPt != null) {
          current_point = Geometry.constrainPointOnLine(_lastPt.x, _lastPt.y,
                                                        current_point);
        }

        addVertex(current_point);
        if (_lastPt != null) {
          graphics.drawLine(_lastPt.x, _lastPt.y,
                            current_point.x, current_point.y);
        }
        _lastPt = current_point;
        _mouseClicked = true;
      }
    } finally {
      graphics.dispose();
    }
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
    try {
      graphics.setXORMode(Color.white);
      graphics.setColor(_drawColor);

      // Erase the previous line
      if (_tempPt != null && _lastPt != null) {
        graphics.drawLine(_lastPt.x, _lastPt.y, _tempPt.x, _tempPt.y);
      }

      // Draw a temporary line to the current location
      if (_mouseClicked) {
        Point current_point = e.getPoint();

        // Check to see if the shift key is being held down
        if (e.isShiftDown() && _lastPt != null) {
          current_point = Geometry.constrainPointOnLine(_lastPt.x, _lastPt.y,
                                                        current_point);
        }

        _tempPt = current_point;

        graphics.drawLine(_lastPt.x, _lastPt.y, _tempPt.x, _tempPt.y);
      }
      graphics.setPaintMode();
    } finally {
      graphics.dispose();
    }
  }

  public void mouseDragged(MouseEvent e) {}

  ////////////////////
  // Access Methods //
  ////////////////////

  // Validate the arrow head type before setting

  public void setArrowHeadType(int type)
  {
    switch (type)
    {
      case ARROW_HEAD_NONE :
      case ARROW_HEAD_TAIL :
      case ARROW_HEAD_HEAD :
      case ARROW_HEAD_DOUBLE :
        myArrowHeadType = type;
        break;

      default :
        myArrowHeadType = ARROW_HEAD_TAIL;
        break;
    }
  }

  public int getArrowHeadType()
  {
    return myArrowHeadType;
  }

  public void reverseArrowHead()
  {
    if (myArrowHeadType == ARROW_HEAD_TAIL)
    {
      myArrowHeadType = ARROW_HEAD_HEAD;
    }
    else if (myArrowHeadType == ARROW_HEAD_HEAD)
    {
      myArrowHeadType = ARROW_HEAD_TAIL;
    }
  }

  // Set the flow direction to the left
  public void flowLeft()
  {
    try {
      Point firstElement = (Point)_points.firstElement();
      Point lastElement = (Point)_points.lastElement();

      if (firstElement.x < lastElement.x) {

        // FlowLine was drawn "left-to-right"
        myArrowHeadType = ARROW_HEAD_HEAD;

      } else if (firstElement.x > lastElement.x) {

        // FlowLine was drawn "right-to-left"
        myArrowHeadType = ARROW_HEAD_TAIL;

      }
    }

    catch (NoSuchElementException e)
    {
      return;
    }
  }

  // Set the flow direction to the right
  public void flowRight()
  {
    try {
      Point firstElement = (Point)_points.firstElement();
      Point lastElement = (Point)_points.lastElement();

      if (firstElement.x < lastElement.x) {

        // FlowLine was drawn "left-to-right"
        myArrowHeadType = ARROW_HEAD_TAIL;

      } else if (firstElement.x > lastElement.x) {

        // FlowLine was drawn "right-to-left"
        myArrowHeadType = ARROW_HEAD_HEAD;

      }
    }

    catch (NoSuchElementException e)
    {
      return;
    }
  }

}  // end of class FlowLineObject


