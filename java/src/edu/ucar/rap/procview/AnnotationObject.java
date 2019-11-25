// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.PopupMenu;

import java.awt.event.MouseEvent;


/********************************************************************
 * Class representing annotation objects in the Procview diagram.
 *
 * @author Nancy Rehak
 */

public class AnnotationObject extends ProcviewObject
{
  /**
   * The annotation string.
   */

  String _annot;

  /**
   * Last position for graphical object during drag.
   */

  private Point _lastPoint;
  

  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * The name of the color to use for the annotation.
   */

  String _colorString;

  /**
   * Color to be used for rendering annotations.
   */

  private Color _annotColor;

  /**
   * The name of the font to use for the annotation.
   */

  String _fontString;

  /**
   * Font to be used for rendering annotations.
   */

  private Font _annotFont;


  //////////////////
  // Constructors //
  //////////////////

  /**********************************
   * "Null" constructor.  This creates an AnnotationObject object with
   * no text.
   *
   * @param parent    the parent diagram for this object.
   */

  public AnnotationObject(ProcviewObject parent)
  {
    super(parent, -1, -1);

    _annot = "";
    _status = STATUS_OKAY;
    
    // Set the object priority -- annotations shouldn't affect diagram status

    try
    {
      setPriority(PRIORITY_NONE);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    
    setColor(System.getProperty("rap.procview.annotation_color",
                                "0x000000"));

    setFont(System.getProperty("rap.procview.annotation_font",
                               "Dialog-plain-12"));

  }  // end of AnnotationObject()


  /**********************************
   * Creates an AnnotationObject from a String read from an input file.  The
   * String must be of the form:
   *     <x loc>,<y loc>,<color>,<font>,<string>
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */

  public AnnotationObject(ProcviewObject parent, String file_line)
  {
    this(parent);

    // Note that we aren't using a StringTokenizer to pull apart
    // the file_line.  This is done because the annotation string
    // may contain the separator, a comma, and we don't want to
    // lose the text after any comma in the annotation.  Since we
    // have to figure out where the annotation begins on the line
    // anyway, we might as well parse the line while we do this.

    int comma_loc;
    String loc_string;

    // Pull off the X location

    comma_loc = file_line.indexOf(',');
    loc_string = file_line.substring(0, comma_loc);
    setXLocation(Integer.parseInt(loc_string));
    file_line = file_line.substring(comma_loc + 1);

    // Pull off the Y location

    comma_loc = file_line.indexOf(',');
    loc_string = file_line.substring(0, comma_loc);
    setYLocation(Integer.parseInt(loc_string));
    file_line = file_line.substring(comma_loc + 1);

    // Pull off the color

    comma_loc = file_line.indexOf(',');
    loc_string = file_line.substring(0, comma_loc);
    setColor(loc_string);
    file_line = file_line.substring(comma_loc + 1);

    // Pull off the font

    comma_loc = file_line.indexOf(',');
    loc_string = file_line.substring(0, comma_loc);
    setFont(loc_string);
    file_line = file_line.substring(comma_loc + 1);

    // Save the annotation text

    setAnnotation(file_line);

  }


  /////////////////////
  // Drawing methods //
  /////////////////////

  /***********************
   * Draws the annotation object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */

  public void draw(Graphics g)
  {
    draw(g, _location);
  }  // end of draw()


  /***********************
   * Draws the annotation object on the given graphic at the given
   * location.
   *
   * @param g       Graphics object to use for drawing.
   * @param pt      center point where annotation should be displayed.
   */

  public void draw(Graphics g, Point pt)
  {
    g.setColor(_annotColor);
    g.setFont(_annotFont);

    int start_x = pt.x - _boundingBox.width / 2;
    int start_y = pt.y + _boundingBox.height / 2;

    g.drawString(_annot, start_x, start_y);

  }  // end of draw()


  /**************************
   * Draws the outline of the object on the given Graphics at the object's
   * current location.
   *
   * @param g       Graphics object to use for drawing.
   */

  public void drawOutline(Graphics g)
  {
    draw(g, _location);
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
    draw(g, pt);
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
      
    case MouseEvent.MOUSE_RELEASED :
      if (_editable)
      {
	setLocation(event.getPoint());
	repaint(true);
      }
      
      handlePopup(event);
      break;
      
    case MouseEvent.MOUSE_DRAGGED :
      if (_editable)
      {
	Graphics graphics = getCanvas().getGraphics();
      
	graphics.setXORMode(Color.white);

	if (_lastPoint != null)
	  drawOutline(graphics, _lastPoint);
	_lastPoint = event.getPoint();
	drawOutline(graphics, _lastPoint);
      
	graphics.setPaintMode();
      
	graphics.dispose();
      }
      break;
    
    } // endswitch - event.getID()
    
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /****************************
   * Updates the bounding box for the annotation based on it's current
   * string and font.
   */

  private void updateBoundingBox()
  {
    Graphics g = getCanvas().getGraphics();
    
    g.setFont(_annotFont);
    
    FontMetrics font_metrics = g.getFontMetrics();

    _boundingBox.width = font_metrics.stringWidth(_annot);
    _boundingBox.height = font_metrics.getHeight();

    _boundingBox.x = _location.x - _boundingBox.width / 2;
    _boundingBox.y = _location.y - _boundingBox.height / 2;
    
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /********************************
   * Returns a string representation of the AnnotationObject object.  This
   * is the string which must be written to the file representing the
   * Procview diagram.
   *
   * @return       string representation of object.
   */

  public String toString()
  {
    return(ProcviewObject.FILE_ANNOTATION_STRING + " " +
           _location.x + "," + _location.y + "," +
           _colorString + "," + _fontString + "," + _annot);
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /*****************************
   * Sets the annotation to the given value.
   *
   * @param annotation     new annotation.
   */

  public void setAnnotation(String annotation)
  {
    _annot = annotation.trim();

    updateBoundingBox();
    
  }  // end of setAnnotation()


  /*****************************
   * Sets the annotation color to the given value.
   *
   * @param color_string     new annotation color string.
   */

  public void setColor(String color_string)
  {
    _colorString = color_string;

    _annotColor = Color.decode(color_string);
  }  // end of setColor()


  /*****************************
   * Sets the annotation font to the given value.
   *
   * @param font_string     new annotation font string.
   */

  public void setFont(String font_string)
  {
    _fontString = font_string;

    _annotFont = Font.decode(font_string);

    updateBoundingBox();
    
  }  // end of setFont()


  /******************************
   * Sets the current location.
   */

  public void setLocation(Point loc)
  {
    super.setLocation(loc);

    updateBoundingBox();
  }


  /******************************
   * Sets the current X location.
   */

  public void setXLocation(int x_loc)
  {
    super.setXLocation(x_loc);

    updateBoundingBox();
  }


  /******************************
   * Sets the current Y location.
   */

  public void setYLocation(int y_loc)
  {
    super.setYLocation(y_loc);

    updateBoundingBox();
  }


  /******************************
   * Gets the current annotation string.
   */

  public String getAnnotation()
  {
    return(_annot);
  }


}  // end of class AnnotationObject
