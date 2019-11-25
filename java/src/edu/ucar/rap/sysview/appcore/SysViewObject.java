// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewObject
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

import java.util.*;
import java.util.logging.*;

/**
 * class SysViewObject -- Base class for objects appearing on
 *                         the SysView display.  This class must
 *                         be extended to be useful.
 *
 * @author Nancy Rehak
 */
public abstract class SysViewObject implements Cloneable {
  ///////////////
  // Constants //
  ///////////////

  /**
   * Values used for identifying individual object types
   * during construction.
   */

  public static final int PROCESS_OBJECT = 1;
  public static final int DATASET_OBJECT = 2;
  public static final int FLOW_LINE_OBJECT = 3;
  public static final int ANNOTATION_OBJECT = 4;
  public static final int POLYLINE_OBJECT = 5;
  public static final int DIAGRAM_OBJECT = 6;
  public static final int TEXTBOX_OBJECT = 7;

  /**
   * Strings used in diagram files to identify the different
   * diagram objects.
   */

  public static final String FILE_INSTANCE_STRING = "SYSVIEW_INSTANCE";
  public static final String FILE_PROCESS_STRING = "PROCESS";
  public static final String FILE_DATASET_STRING = "DATASET";
  public static final String FILE_FLOW_LINE_STRING = "FLOW_LINE";
  public static final String FILE_ANNOTATION_STRING = "ANNOTATION";
  public static final String FILE_POLYLINE_STRING = "POLYLINE";
  public static final String FILE_DIAGRAM_BEGIN_STRING = "DIAGRAM_BEGIN";
  public static final String FILE_DIAGRAM_END_STRING = "DIAGRAM_END";
  public static final String FILE_TEXTBOX_STRING = "TEXT_BOX";

  ///////////////////////////
  // Common object members //
  ///////////////////////////

  /**
   * The parent SysViewObject for this object.
   */
  protected DiagramObject _parent;

  /**
   * The location for the graphical depiction of the object.
   */
  protected Point _location;

  /**
   * The bounding box for the graphical depiction of the object.
   */
  protected Rectangle _boundingBox;

  /**
   * Flag indicating if the object is currently editable.
   */
  protected boolean _editable;

  /**
   * Flag indicating whether this object should be drawn "on top"
   */
  private Boolean _onTop;

  /**
   * First position of object during drag.
   */
  private Point _firstPoint;

  /**
   * Last position of object during drag.
   */
  private Point _lastPoint;

  /**
   * A Description of the object
   */
  private String _description;

  ///////////////////////
  // Popup menu fields //
  ///////////////////////

  /**
   * The popup menu for this object.
   */
  protected JPopupMenu _popupMenu;

  /**
   * Menu items in the popup menu.
   */
  protected JMenuItem _copyObjectItem;
  protected JMenuItem _cutObjectItem;
  protected JMenuItem _editObjectItem;

  ////////////
  // Logger //
  ////////////

  private static Logger _logger =
    Logger.getLogger(SysViewObject.class.getName());

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Constructor.
   *
   * @param parent      the parent object for this object.
   * @param location    the location of this object on the canvas.
   */
  public SysViewObject(DiagramObject parent, Point location) {
    this(parent, location.x, location.y);
  }

  /**
   * Constructor.
   *
   * @param parent      the parent diagram for this object.
   * @param location_x  the X location of this object on the canvas.
   * @param location_y  the Y location of this object on the canvas.
   */
  public SysViewObject(DiagramObject parent, int location_x, int location_y) {
    _parent = parent;
    _location = new Point(location_x, location_y);
    _boundingBox = new Rectangle();

    _onTop = new Boolean("true");

    _editable = true;

    createPopup();
  }

  /**
   * Makes a copy of this object. This abstract method must be implemented in
   * the derived classes.
   */
  public abstract SysViewObject copy();

  /**
   * Creates a default popup menu with default menu items for this object.
   * Subclasses may add items to the popup menu in their own constructors.
   */
  protected void createPopup() {
    if(_popupMenu != null) {
      System.err.println("Attempting to create popup menu twice for \""
                         + this + "\"");
      return;
    }

    _popupMenu = new JPopupMenu();

    _copyObjectItem = new JMenuItem("Copy Object");
    _copyObjectItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          Clipboard.getInstance().copy(SysViewObject.this);
        }
      });
    _popupMenu.add(_copyObjectItem);

    _cutObjectItem = new JMenuItem("Cut Object");
    _cutObjectItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          Clipboard.getInstance().copy(SysViewObject.this);
          _parent.removeChild(SysViewObject.this);
          _parent.repaint(true);
        }
      });
    _popupMenu.add(_cutObjectItem);

    _editObjectItem = new JMenuItem("Edit Object");
    _editObjectItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          editObj(getParent().getFrame());
        }
      });
    _popupMenu.add(_editObjectItem);

    if (_parent != null) {
      _parent.getCanvas().add(_popupMenu);
    }

    return;
  }

  //////////////////////////////
  // Default distance methods //
  //////////////////////////////

  /**
   * Returns the distance of this object from the given point.
   *
   * @param pt         point for determining distance.
   *
   * @return           the distance from the point to the object.
   */
  public int distance(Point pt) {
    return(distance(pt.x, pt.y));
  }

  /**
   * Returns the distance of this object from the given point.
   *
   * @param point_x    X coordinate of point for determining distance.
   * @param point_y    Y coordinate of point for determining distance.
   *
   * @return           the distance from the point to the object.
   */
  public int distance(int point_x, int point_y) {
    double x_diff = point_x - _location.x;
    double y_diff = point_y - _location.y;

    return((int)Math.sqrt(x_diff * x_diff + y_diff * y_diff));
  }  // end of distance()


  /////////////////////
  // Drawing methods //
  /////////////////////

  public abstract void draw(Graphics g);
  public abstract void drawOutline(Graphics g);
  public abstract void drawOutline(Graphics g, Point pt);

  /**
   * Repaint the canvas containing this object.
   *
   * @param clear_flag   indicates if the canvas should be cleared prior
   *                       to the repaint.
   */
  public void repaint(boolean clear_flag) {
    SysViewCanvas canvas = getCanvas();

    if (canvas != null) {
      if (clear_flag) {
	canvas.clear();
      }
      canvas.repaint();
    }
  }

  /**
   * Updates the selectability of the different popup menu items
   * based on the object's current edit state.
   */
  private void updatePopupItems() {
    _editObjectItem.setEnabled(_editable);
    _cutObjectItem.setEnabled(_editable);
    _copyObjectItem.setEnabled(_editable);
  }

  ////////////////////
  // Event handlers //
  ////////////////////

  /**
   * Handles mouse event on this object.
   *
   * @param event   the mouse event that occurred.
   */
  public void handleMouseEvent(MouseEvent event) {

    // first check for popup

    if (event.isPopupTrigger()) {
      setFirstPoint(null);
      setLastPoint(null);
      _popupMenu.show(getParent().getCanvas(), event.getX(), event.getY());
      return;
    }

    switch (event.getID()) {
      
      case MouseEvent.MOUSE_CLICKED :
      case MouseEvent.MOUSE_PRESSED :
        setFirstPoint(event.getPoint());
        setLastPoint(event.getPoint());
        break;
        
      case MouseEvent.MOUSE_RELEASED :
        if (_editable) {
          if (_firstPoint != null && _lastPoint != null &&
              !_lastPoint.equals(_firstPoint)) {
            Point newLoc =
              new Point(_location.x + (_lastPoint.x - _firstPoint.x),
                        _location.y + (_lastPoint.y - _firstPoint.y));
            setLocation(newLoc);
            repaint(true);
            if (_parent != null)
              _parent.repaint(true);
          }
          setFirstPoint(null);
          setLastPoint(null);
        }
        break;

      case MouseEvent.MOUSE_DRAGGED :
        // only respond to dragging with left button
        if (_editable && _firstPoint != null && _lastPoint != null)
        {
          Graphics graphics = _parent.getCanvas().getGraphics();
          try {
            graphics.setXORMode(Color.white);
            if (!_lastPoint.equals( _firstPoint)) {
              Point newLoc =
                new Point(_location.x + (_lastPoint.x - _firstPoint.x),
                          _location.y + (_lastPoint.y - _firstPoint.y));
              drawOutline(graphics, newLoc);
            }
            _lastPoint = event.getPoint();
            Point newLoc =
              new Point(_location.x + (_lastPoint.x - _firstPoint.x),
                        _location.y + (_lastPoint.y - _firstPoint.y));
            drawOutline(graphics, newLoc);

            graphics.setPaintMode();
          } finally {
            graphics.dispose();
          }
        }
        break;

    } // endswitch - event.getID()
  }

  /**
   * Handles key event on this object.
   *
   * @param event   the mouse event that occurred.
   */
  public void handleKeyEvent(KeyEvent event) {

    if (!_editable) {
      return;
    }

    if (event.getID() != KeyEvent.KEY_RELEASED) {
      return;
    }

    // only use arrow keys

    if (event.getKeyCode() != KeyEvent.VK_UP &&
        event.getKeyCode() != KeyEvent.VK_DOWN &&
        event.getKeyCode() != KeyEvent.VK_LEFT &&
        event.getKeyCode() != KeyEvent.VK_RIGHT) {
      return;
    }

    switch(event.getKeyCode()) {
      case KeyEvent.VK_UP : {
        Point newLoc =
          new Point(_location.x, _location.y - 1);
        setLocation(newLoc);
        break;
      }
      case KeyEvent.VK_DOWN : {
        Point newLoc =
          new Point(_location.x, _location.y + 1);
        setLocation(newLoc);
        break;
      }
      case KeyEvent.VK_LEFT : {
        Point newLoc =
          new Point(_location.x - 1, _location.y);
        setLocation(newLoc);
        break;
      }
      case KeyEvent.VK_RIGHT : {
        Point newLoc =
          new Point(_location.x + 1, _location.y );
        setLocation(newLoc);
        break;
      }
    } // endswitch - event.getKeyCode()

    repaint(true);
    if (_parent != null)
      _parent.repaint(true);

  }

  //////////////////////
  // Printing methods //
  //////////////////////
  public String toString() {
    return _onTop.toString();
  }


  //////////////////////////////
  // Composite object methods //
  //////////////////////////////

  /**
   * Methods for manipulating children (for Composite pattern).
   * These methods only need be overridden by composite
   * SysViewObjects.  They are implemented here to do nothing,
   * which is what non-composite objects should do.
   */

  /**
   * Adds a child to the composite SysViewObject.
   *
   * @param child      child object to add to composite.
   *
   * @author Nancy Rehak
   */
  public void addChild(SysViewObject child) {}


  /**
   * Removes a child from the composite SysViewObject.
   *
   * @param child      child object to remove from composite.
   *
   * @author Nancy Rehak
   */
  public void removeChild(SysViewObject child) {}


  /**
   * Gets an enumeration of the children of the composite object.
   *
   * @return an Enumeration of the composite object's children.
   *
   * @author Nancy Rehak
   */
  public Enumeration getChildren() {
    return null;
  }


  /**
   * Create and return the correct subclass of Config
   */
  public abstract Config makeConfig();

  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Returns true if the given point is inside the object,
   * false otherwise.
   *
   * @return true if the point is inside the object, false otherwise.
   */
  public boolean isInside(Point pt) {
    return(_boundingBox.contains(pt));
  }


  /**
   * Shows the current object information.
   */
  protected void showInfo(JFrame frame) {
    System.out.println(this);
  }

  /**
   * Edit the object definition
   */
  protected void editObj(JFrame frame) {}

  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Set the object's parent.
   *
   * @param  parent  the object's parent.
   */
  public void setParent(DiagramObject parent) {
    _parent = parent;
  }

  /**
   * Set the object's location.
   *
   * @param pt        the object's new location.
   */
  public void setLocation(Point pt) {
    _location = pt;
  }

  /**
   * Set the object's X location.
   *
   * @param x_loc      the object's new X location.
   */
  public void setXLocation(int x_loc) {
    _location.x = x_loc;
  }

  /**
   * Set the object's Y location.
   *
   * @param y_loc       the object's new Y location.
   */
  public void setYLocation(int y_loc) {
    _location.y = y_loc;
  }

  /**
   * Set the object's edit state.
   *
   * @param  state    new edit state for the object.
   */
  public void setEditState(boolean state) {
    // Set the field indicating the current edit state
    _editable = state;

    // Update the popup menu item states
    updatePopupItems();
  }

  /**
   * Sets the description field
   *
   * @param  desc  a String to store as the object's description
   */
  protected void setDescription(String desc) {
    _description = desc;
  }

  /**
   * Gets the description field
   *
   * @return  the String which describes the object, or a blank string if the
   * description is null.
   */
  protected String getDescription() {
    if (_description == null) {
      return "";
    } else {
      return _description;
    }
  }

  /**
   * Encodes newline characters so that they can be stored in a single line
   * string. This is especially useful for SysView file formatting.
   *
   * @param   str  a String to encode
   * @return  a String which is identical to the argument, except that newlines
   *          have been encoded as ^NL^.
   */
  public static String encodeNL(String str) {
    String tempStr = "";

    int ndx=0;
    int pNdx=0;

    while ((ndx = str.indexOf('\n', pNdx)) != -1) {
      tempStr = tempStr.concat(str.substring(pNdx, ndx));
      tempStr = tempStr.concat("^NL^");
      pNdx = ndx + 1;
    }

    tempStr = tempStr.concat(str.substring(pNdx));

    return tempStr;
  }

  /**
   * Decodes newline characters from a single line so that the string can be
   * formatted on several lines. This is useful for decoding SysView files.
   *
   * @param   str  a String to decode
   * @return  a String which is identical to the argument, except that newlines
   *          which appeared as <NL> or ^NL^ are now inserted in the string.
   *          <NL> was used in the pre-xml format config files.
   */
  protected String decodeNL(String str) {
    String tempStr = "";

    int ndx=0;
    int pNdx=0;

    while (((ndx = str.indexOf("<NL>", pNdx)) != -1)){
      tempStr = tempStr.concat(str.substring(pNdx,ndx));
      tempStr = tempStr.concat("\n");
      pNdx = ndx + 4;
    }
    tempStr = tempStr.concat(str.substring(pNdx));

    str = tempStr;
    tempStr = "";
    pNdx=0;
    while (((ndx = str.indexOf("^NL^", pNdx)) != -1)){
      tempStr = tempStr.concat(str.substring(pNdx,ndx));
      tempStr = tempStr.concat("\n");
      pNdx = ndx + 4;
    }

    tempStr = tempStr.concat(str.substring(pNdx));

    return tempStr;
  }

  /**
   * Remove the popup menu from the canvas on which it lives. This is used by
   * the copy methods to reassign a copied object to a new canvas.
   */
  public void removePopup() {
    if (_parent != null) {
      _parent.getCanvas().remove(_popupMenu);
    }
  }

  /**
   * Adds the popup menu to the canvas on which it currently lives. This is
   * used by the copy methods to reassign a copied object to a new canvas.
   */
  public void addPopup() {
    if (_parent != null) {
      _parent.getCanvas().add(_popupMenu);
    }
  }

  /////////////////////////////
  // Status accessor methods //
  /////////////////////////////

  /**
   * Get the object's status.
   *
   * @return  the object's graphic status or STATUS_OK if the object is
   *          stateless
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN
   */

  public int getStatus()
  {
    return SysViewStatus.STATUS_OK;
  }

  /**
   * Updates the status of the object based on the status information received.
   * It is the responsibility of the individual objects to have code to update
   * their status based on any status information that would affect them.
   *
   * @param  statusInfo  an Object containing status information
   */

  public void updateStatus(Vector statusInfo)
  {
    return;
  }

  /**
   * Sets the object's status to STATUS_OK or STATUS_DISABLED, depending on the
   * value of the boolean argument.
   *
   * @param  state  a boolean value where:
   *             true sets the object's priority and status to STATUS_OK
   *             false sets the object's priority and status to STATUS_DISABLED
   */

  public void setEnabled(boolean state)
  {
    return;
  }

  /**
   * Gets the object's status.
   *
   * @return  false if the object has a status and it is STATUS_DISABLED
   *          true otherwise
   */

  public boolean isEnabled()
  {
    return true;
  }

  /**
   * Get the object's status as a string.
   *
   * @return  a String representation of the object's status or
   * "No Status" if the object is stateless.
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK_STRING
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED_STRING
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED_STRING
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN_STRING
   */

  public String getStatusString()
  {
    return "No Status";
  }

  /**
   * Get the object's status color.
   *
   * @return  the Color with which to render this object, based on its status
   */

  public Color getStatusColor()
  {
    return null;
  }

  /**
   * Get the object's status used for determining the status of its parent
   * diagram. While an object may have more than four statuses, this method
   * should return one of the four statuses which a diagram can represent.
   *
   * @return  the object's status for a diagram or STATUS_OK if the object is
   *          stateless
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN
   */

  public int getDiagramStatus()
  {
    return SysViewStatus.STATUS_OK;
  }

  /**
   * Get the object's priority.
   *
   * @return  the object's priority or PRIORITY_NONE if the object is stateless
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_NONE
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_LOW
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_MEDIUM
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_HIGH
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_EXTREME
   */

  public int getPriority()
  {
    return SysViewStatus.PRIORITY_NONE;
  }

  /**
   * Updates the priority of the object.
   *
   * @param  priority  an int representing the priority value to set
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_NONE
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_LOW
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_MEDIUM
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_HIGH
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_EXTREME
   */

  public void setPriority(int priority)
  {
    return;
  }

  /**
   * Get the object's priority as a string.
   *
   * @return  a String representation of the object's priority or
   * "No priority" if the object is stateless
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_NONE
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_LOW
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_MEDIUM
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_HIGH
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_EXTREME
   */

  public String getPriorityString() {
    return "No priority";
  }

  /**
   * Get the object's parent.
   *
   * @return        the object's parent diagram.
   */
  public DiagramObject getParent() {
    return(_parent);
  }

  /**
   * Get the object's parent.
   *
   * @return        the object's parent.
   */
  public DiagramObject getTopDiagram() {
    return _parent.getTopDiagram();
  }

  /**
   * Get the object's location.
   *
   * @return        the object's location.
   */
  public Point getLocation() {
    return(_location);
  }

  /**
   * Get the object's X location.
   *
   * @return      the object's X location.
   */
  public int getXLocation() {
    return(_location.x);
  }

  /**
   * Get the object's Y location.
   *
   * @return       the object's Y location.
   */
  public int getYLocation() {
    return(_location.y);
  }

  /**
   * Lay out the object's size, color, etc. This method does nothig and
   * should be overriden by any derived clases which need to use it.
   */
  public void doLayout() { }

  /**
   * Gets the object's current bounding box.
   *
   * @return     the object's current bounding box.
   */
  public Rectangle getBoundingBox() {
    return(_boundingBox);
  }

  /**
   * Gets the canvas for this object.
   */
  public SysViewCanvas getCanvas() {
    if (_parent == null) {
      return null;
    } else {
      return _parent.getCanvas();
    }
  }

  /**
   * Gets if this object is currently drawn.
   */
  public boolean isShowing() {
    SysViewCanvas canvas = getCanvas();
    if (canvas == null) {
      return false;
    } else {
      return canvas.isShowing();
    }
  }

  // Get/Set the first/last points for mouse handler

  protected void setFirstPoint(Point mousePoint)
  {
    _firstPoint = mousePoint;
  }

  protected Point getFirstPoint()
  {
    return _firstPoint;
  }

  protected void setLastPoint(Point mousePoint)
  {
    _lastPoint = mousePoint;
  }

  public Point getLastPoint()
  {
    return _lastPoint;
  }

  public Boolean onTop()
  {
    return _onTop;
  }

  public void onTop(Boolean onTop)
  {
    _onTop = onTop;
  }
}






