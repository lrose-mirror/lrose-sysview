// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Frame;
import java.awt.Graphics;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.PopupMenu;
import java.awt.Rectangle;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;

import java.util.Enumeration;


/********************************************************************
 * class ProcviewObject -- Base class for objects appearing on
 *                         the Procview display.  This class must
 *                         be extended to be useful.
 *
 * @author Nancy Rehak
 */

public abstract class ProcviewObject
  implements ActionListener
{
  ///////////////
  // Constants //
  ///////////////

  /**
   * Values used for identifying individual object types
   * during construction.
   */

  public static final int PROCESS_OBJECT = 1;
  public static final int SERVER_OBJECT = 2;
  public static final int FLOW_LINE_OBJECT = 3;
  public static final int ANNOTATION_OBJECT = 4;
  public static final int POLYLINE_OBJECT = 5;
  public static final int DIAGRAM_OBJECT = 6;
  
  /**
   * Strings used in diagram files to identify the different
   * diagram objects.
   */

  public static final String FILE_INSTANCE_STRING = "PROCVIEW_INSTANCE";
  public static final String FILE_PROCESS_STRING = "PROCESS";
  public static final String FILE_SERVER_STRING = "SERVER";
  public static final String FILE_FLOW_LINE_STRING = "FLOW_LINE";
  public static final String FILE_ANNOTATION_STRING = "ANNOTATION";
  public static final String FILE_POLYLINE_STRING = "POLYLINE";
  public static final String FILE_DIAGRAM_BEGIN_STRING = "DIAGRAM_BEGIN";
  public static final String FILE_DIAGRAM_END_STRING = "DIAGRAM_END";
  
  /**
   * Status values for the objects.
   */

  public static final int STATUS_OKAY = 100;
  public static final int STATUS_IMPAIRED = 101;
  public static final int STATUS_DOWN = 102;
  
  /**
   * Priority values for the objects.
   */

  public static final int PRIORITY_NONE = 500;
  public static final int PRIORITY_LOW = 501;
  public static final int PRIORITY_MEDIUM = 502;
  public static final int PRIORITY_HIGH = 503;
  public static final int PRIORITY_EXTREME = 504;
  
  /**
   * Priority value strings for the objects.  These are the strings
   * that are used in the ASCII diagram files for the priority level.
   */

  public static final String PRIORITY_NONE_STRING = "PRIORITY_NONE";
  public static final String PRIORITY_LOW_STRING = "PRIORITY_LOW";
  public static final String PRIORITY_MEDIUM_STRING = "PRIORITY_MEDIUM";
  public static final String PRIORITY_HIGH_STRING = "PRIORITY_HIGH";
  public static final String PRIORITY_EXTREME_STRING = "PRIORITY_EXTREME";
  

  ///////////////////////////
  // Common object members //
  ///////////////////////////

  /**
   * The object's status.
   *
   * @see edu.ucar.rap.procview.ProcviewObject#STATUS_OKAY
   * @see edu.ucar.rap.procview.ProcviewObject#STATUS_IMPAIRED
   * @see edu.ucar.rap.procview.ProcviewObject#STATUS_DOWN
   */

  protected int _status = STATUS_DOWN;
  
  /**
   * The object's priority.  The priority is used when determining
   * the status of a composite object based on its children's statuses.
   *
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_NONE
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_LOW
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_MEDIUM
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_HIGH
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_EXTREME
   */

  protected int _priority;
  
  /**
   * The parent ProcviewObject for this object.
   */

  protected ProcviewObject _parent;
  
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
  

  ///////////////////////
  // Popup menu fields //
  ///////////////////////

  /**
   * The popup menu for this object.
   */

  protected PopupMenu _popupMenu;
  
  /**
   * The menu items in the popup menu.
   */

  protected MenuItem _showInfoItem;
  protected MenuItem _deleteObjectItem;
  

  //////////////////
  // Constructors //
  //////////////////

  /**********************************
   * Constructor.
   *
   * @param parent      the parent object for this object.
   * @param location    the location of this object on the canvas.
   */

  public ProcviewObject(ProcviewObject parent, Point location)
  {
    this(parent, location.x, location.y);
  }


  /**********************************
   * Constructor.
   *
   * @param parent      the parent diagram for this object.
   * @param location_x  the X location of this object on the canvas.
   * @param location_y  the Y location of this object on the canvas.
   */

  public ProcviewObject(ProcviewObject parent, int location_x, int location_y)
  {
    _parent = parent;
    _location = new Point(location_x, location_y);
    _boundingBox = new Rectangle();
    
    _editable = true;
    
    // Create the popup menu items

    _showInfoItem = new MenuItem("Show info");
    _showInfoItem.addActionListener(this);
    
    _deleteObjectItem = new MenuItem("Delete object");
    _deleteObjectItem.addActionListener(this);
   
    // Create the popup menu for this object.  Check for a null
    // canvas because the canvas is not yet created for DiagramObjects
    // at this point.  The DiagramObject constructor must have a call
    // to createPopup() to make up for this.

    if (getCanvas() != null)
      createPopup();
  }


  //////////////////////////////
  // Default distance methods //
  //////////////////////////////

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

  
  /*****************************
   * Repaint the canvas containing this object.
   *
   * @param clear_flag   indicates if the canvas should be cleared prior
   *                       to the repaint.
   */

  public void repaint(boolean clear_flag)
  {
    ProcviewCanvas canvas = getCanvas();
    
    if (canvas != null)
    {
      if (clear_flag)
	canvas.clear();
      
      canvas.repaint();
    }
  }


  ////////////////////
  // Event handlers //
  ////////////////////

  /********************************
   * Creates the popup menu for this object.
   */

  protected abstract void createPopup();


  /********************************
   * Updates the selectability of the different popup menu items
   * based on the object's current edit state.
   */

  private void updatePopupItems()
  {
    _deleteObjectItem.setEnabled(_editable);
  }


  /****************************
   * Handles mouse event on this object.
   *
   * @param event   the mouse event that occurred.
   */

  public void handleMouseEvent(MouseEvent event)
  {
    switch (event.getID())
    {
    case MouseEvent.MOUSE_CLICKED :
    case MouseEvent.MOUSE_PRESSED :
      handlePopup(event);
      break;
    } // endswitch - event.getID()
  }
  

  /***************************
   * Checks if the mouse event was a trigger for the popup menu.
   *
   * @param e     mouse event.
   */

  protected void handlePopup(MouseEvent e)
  {
    if (e.isPopupTrigger())
      _popupMenu.show(getCanvas(), e.getX(), e.getY());
  }


  ///////////////////////////////////
  // ActionListener Implementation //
  ///////////////////////////////////

  /************************
   * Called by system when a popup menu choice is activated.
   *
   * @param e       event which activated the popup menu choice.
   */

  public void actionPerformed(ActionEvent e)
  {
    MenuItem item = (MenuItem)e.getSource();

    if (item == _deleteObjectItem)
    {
      _parent.removeChild(this);
      repaint(true);
    }
    else if (item == _showInfoItem)
    {
      showInfo((Frame)getCanvas().getParent().getParent());
    }
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  public abstract String toString();


  /*******************************
   * Converts a priority value to its string equivalent.
   *
   * @param priority     the priority level to convert.
   *
   * @return             the String equivalent of the priority level.
   *
   * @exception InvalidPriorityException
   *                     if an invalid priority value is given.
   *                                 
   */

  public static String priorityToString(int priority)
    throws InvalidPriorityException
  {
    switch (priority)
    {
    case PRIORITY_NONE :
      return PRIORITY_NONE_STRING;
      
    case PRIORITY_LOW :
      return PRIORITY_LOW_STRING;
      
    case PRIORITY_MEDIUM :
      return PRIORITY_MEDIUM_STRING;
      
    case PRIORITY_HIGH :
      return PRIORITY_HIGH_STRING;
      
    case PRIORITY_EXTREME :
      return PRIORITY_EXTREME_STRING;
    }
    
    throw(new InvalidPriorityException(priority));
  }
  

  /*******************************
   * Converts a priority string to its value.
   *
   * @param priority_string  the priority string to convert
   *
   * @return    the priority level for the given string.
   *
   * @exception InvalidPriorityException
   *               if the string given does not represent a valid
   *                 priority string.
   */

  public static int priorityFromString(String priority_string)
    throws InvalidPriorityException
  {
    if (priority_string.equals(PRIORITY_NONE_STRING))
      return PRIORITY_NONE;
    
    if (priority_string.equals(PRIORITY_LOW_STRING))
      return PRIORITY_LOW;
    
    if (priority_string.equals(PRIORITY_MEDIUM_STRING))
      return PRIORITY_MEDIUM;
    
    if (priority_string.equals(PRIORITY_HIGH_STRING))
      return PRIORITY_HIGH;
    
    if (priority_string.equals(PRIORITY_EXTREME_STRING))
      return PRIORITY_EXTREME;
    
    throw(new InvalidPriorityException(priority_string));
  }
  

  //////////////////////////////
  // Composite object methods //
  //////////////////////////////

  /**
   * Methods for manipulating children (for Composite pattern).
   * These methods only need be overridden by composite
   * ProcviewObjects.  They are implemented here to do nothing,
   * which is what non-composite objects should do.
   */

  /*******************************
   * Adds a child to the composite ProcviewObject.
   *
   * @param child      child object to add to composite.
   *
   * @author Nancy Rehak
   */

  public void addChild(ProcviewObject child) {}
  

  /*******************************
   * Removes a child from the composite ProcviewObject.
   *
   * @param child      child object to remove from composite.
   *
   * @author Nancy Rehak
   */

  public void removeChild(ProcviewObject child) {}
  

  /*******************************
   * Gets an enumeration of the children of the composite object.
   *
   * @return an Enumeration of the composite object's children.
   *
   * @author Nancy Rehak
   */

  public Enumeration getChildren()
  {
    return null;
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /*******************************
   * Returns true if the given point is inside the object,
   * false otherwise.
   *
   * @return true if the point is inside the object, false otherwise.
   *
   * @author Nancy Rehak
   */

  public boolean isInside(Point pt)
  {
    return(_boundingBox.contains(pt));
  }
  

  /****************************
   * Shows the current object information.
   */

  public void showInfo(Frame frame)
  {
    System.out.println(this);
  }


  /****************************
   * Updates the status of the object based on the status information
   * received.  By default, nothing is done with the status information.
   * It is the responsibility of the individual objects to have code
   * to update their status based on any status information that would
   * affect them.
   *
   * @param  status_info   status information received.
   */

  public void updateStatus(Object status_info) { }
  

  ////////////////////
  // Access methods //
  ////////////////////

  /**********************
   * Set the object's priority level.
   *
   * @param priority    the object's priority.
   *
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_NONE
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_LOW
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_MEDIUM
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_HIGH
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_EXTREME
   *
   * @exception InvalidPriorityException
   *                    if an invalid priority value is given.
   */

  public void setPriority(int priority)
    throws InvalidPriorityException
  {
    if (priority != PRIORITY_NONE &&
	priority != PRIORITY_LOW &&
	priority != PRIORITY_MEDIUM &&
	priority != PRIORITY_HIGH &&
	priority != PRIORITY_EXTREME)
      throw(new InvalidPriorityException(priority));
    
    _priority = priority;
  }


  /**********************
   * Set the object's priority level based on the given priority string.
   *
   * @param priority_string    the object's priority.
   *
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_NONE_STRING
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_LOW_STRING
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_MEDIUM_STRING
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_HIGH_STRING
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_EXTREME_STRING
   *
   * @exception InvalidPriorityException
   *                           if the given string does not represent
   *                             a valid priority value.
   */

  public void setPriority(String priority_string)
    throws InvalidPriorityException
  {
    _priority = priorityFromString(priority_string);
  }


  /**********************
   * Set the object's location.
   *
   * @param pt        the object's new location.
   */

  public void setLocation(Point pt)
  {
    _location = pt;
  }


  /************************
   * Set the object's X location.
   *
   * @param x_loc      the object's new X location.
   */

  public void setXLocation(int x_loc)
  {
    _location.x = x_loc;
  }


  /**************************
   * Set the object's Y location.
   *
   * @param y_loc       the object's new Y location.
   */

  public void setYLocation(int y_loc)
  {
    _location.y = y_loc;
  }


  /**********************
   * Set the object's edit state.
   *
   * @param  state    new edit state for the object.
   */

  public void setEditState(boolean state)
  {
    // Set the field indicating the current edit state

    _editable = state;

    // Update the popup menu item states

    updatePopupItems();
    
  }
  

  /**********************
   * Get the object's status.
   *
   * @return        the object's status.
   *
   * @see edu.ucar.rap.procview.ProcviewObject#STATUS_OKAY
   * @see edu.ucar.rap.procview.ProcviewObject#STATUS_IMPAIRED
   * @see edu.ucar.rap.procview.ProcviewObject#STATUS_DOWN
   */

  public int getStatus()
  {
    return(_status);
  }


  /**********************
   * Get the object's priority.
   *
   * @return        the object's priority.
   *
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_NONE
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_LOW
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_MEDIUM
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_HIGH
   * @see edu.ucar.rap.procview.ProcviewObject#PRIORITY_EXTREME
   */

  public int getPriority()
  {
    return(_priority);
  }


  /**********************
   * Get the object's parent.
   *
   * @return        the object's parent.
   */

  public ProcviewObject getParent()
  {
    return(_parent);
  }


  /**********************
   * Get the object's location.
   *
   * @return        the object's location.
   */

  public Point getLocation()
  {
    return(_location);
  }


  /************************
   * Get the object's X location.
   *
   * @return      the object's X location.
   */

  public int getXLocation()
  {
    return(_location.x);
  }


  /**************************
   * Get the object's Y location.
   *
   * @return       the object's Y location.
   */

  public int getYLocation()
  {
    return(_location.y);
  }


  /*******************************
   * Gets the object's current bounding box.
   *
   * @return     the object's current bounding box.
   */

  public Rectangle getBoundingBox()
  {
    return(_boundingBox);
  }


  /*******************************
   * Gets the canvas for this object.
   */

  public ProcviewCanvas getCanvas()
  {
    return _parent.getCanvas();
  }
  
}  // end of class ProcviewObject
