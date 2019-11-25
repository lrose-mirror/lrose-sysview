// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * AnnotationObject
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

import java.util.logging.*;

import edu.ucar.rap.sysview.params.Parameters;


/********************************************************************
 * Class representing annotation objects in the SysView diagram.
 *
 * @author Nancy Rehak
 */
public class AnnotationObject extends SysViewObject {

  /**
   * The named logger.
   */

  private static Logger _logger = Logger.getLogger(AnnotationObject.class.getName());
  /**
   * The annotation string.
   */

  String _annot;

  /**
   * First position for graphical object during drag.
   */

  private Point _firstPoint;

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
  public AnnotationObject(DiagramObject parent) {
    super(parent, -1, -1);

    _annot = "";
    Parameters p = Parameters.getInstance();      
    setColor(p.annotation.textColor.toString());

    setFont(p.annotation.fontName.getValue());

  }  // end of AnnotationObject()


  /**********************************
   * Creates an AnnotationObject from a String read from an input file.  The
   * String must be of the form:
   *     <x loc>,<y loc>,<color>,<font>,<string>[,<string>]
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */
  public AnnotationObject(DiagramObject parent, String file_line) {
    this(parent);

    // Note that we aren't using a StringTokenizer to pull apart
    // the file_line.  This is done because the annotation string
    // may contain the separator, a comma, and we don't want to
    // lose the text after any comma in the annotation.  Since we
    // have to figure out where the annotation begins on the line
    // anyway, we might as well parse the line while we do this.
    // APD This *can* be done just as easily with a StringTokenizer, and
    // it should be modified to do so in the future
    int comma_loc;
    String loc_string;

    // Pull off the on-top flag

    comma_loc = file_line.indexOf(',');
    loc_string = file_line.substring(0, comma_loc);
    onTop(Boolean.valueOf(loc_string));
    file_line = file_line.substring(comma_loc + 1);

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

    // If this is a new style file
    if (file_line.length() > 0 && file_line.charAt(0) == '"') {

      // Pull off the annotation
      comma_loc = file_line.indexOf("\",\"");
      if (comma_loc > 2) {
        setAnnotation(file_line.substring(1, comma_loc));
      }
      file_line = file_line.substring(comma_loc+2);

      // Pull off the description (the rest of the line)
      if (file_line.length() > 2) {
        setDescription(decodeNL(file_line.substring(1, file_line.length()-1)));
      }
    }
    // If this is an old style file
    else {

      // Pull off the annotation
      setAnnotation(file_line);
    }
  }

    public AnnotationObject(DiagramObject parent, AnnotationConfig config)
    {
      this(parent);
      try
      {
        onTop( Boolean.valueOf( config.onTop ) );
	setXLocation(Integer.parseInt( config.xloc ));
	setYLocation(Integer.parseInt( config.yloc ));
        setColor( config.color );
        setFont( config.font );
        setAnnotation( config.annotation );
        setDescription( decodeNL(config.description ));

      }
      catch( Throwable t )
      {
        _logger.log(Level.SEVERE, "Can't configure Annotation Object in Diagram", t );
      }
    }


  /**********************************
   * Creates a new AnnotationObject which is a copy of this AnnotationObject.
   * This is done by calling the constructor and passing it its parent
   * and string representation. This is essentially the same mechanism
   * used when creating an object read from a file.
   *
   * @return   new SysViewObject which is a copy of this
   */

  public SysViewObject copy() {

    // make a new copy of this object
    AnnotationObject copy = new AnnotationObject(this.getParent(), this.toString());
    return copy;
  }

  public Config makeConfig()
  {
    AnnotationConfig config = new AnnotationConfig();
    config.onTop = "" + this.onTop();
    config.xloc = "" + this.getXLocation();
    config.yloc = "" + this.getYLocation();
    config.color = "" + this.getColor();
    config.font = "" + this.getFont();
    config.annotation = "" + this.getAnnotation();
    config.description = "" + this.getDescription();
    return config;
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


  /////////////////////
  // Utility methods //
  /////////////////////

  /**********************************
   * Method to lay out this component once the graphics peer
   * has been created. This method should be called by the
   * overriden <code>doLayout</code> method in the SysViewCanvas
   * <code>Component</code> so that the objects are sized properly
   * just prior to being drawn.
   */
  public void doLayout() {
    Graphics g = getCanvas().getGraphics();
    if(g == null) {
      System.err.println("No peer graphics context available for " + this);
      return;
    }
    try {
      g.setColor(_annotColor);
      g.setFont(_annotFont);
      updateBoundingBox();
    } finally {
      g.dispose();
    }
  }

  /****************************
   * Updates the bounding box for the annotation based on it's current
   * string and font. This method should only be called when the object is
   * showing (isShowing) to ensure that font metrics are available for sizing.
   */
  private void updateBoundingBox()
  {
    Graphics g = getCanvas().getGraphics();
    if(g != null) {
      try {
        g.setFont(_annotFont);

        FontMetrics font_metrics = g.getFontMetrics();

        _boundingBox.width = font_metrics.stringWidth(_annot);
        _boundingBox.height = font_metrics.getHeight();

        _boundingBox.x = _location.x - _boundingBox.width / 2;
        _boundingBox.y = _location.y - _boundingBox.height / 2;
      } finally {
        g.dispose();
      }
    }
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /********************************
   * Returns a string representation of the AnnotationObject object.  This
   * is the string which must be written to the file representing the
   * SysView diagram.
   *
   * @return       string representation of object.
   */

  public String toString()
  {
    return(SysViewObject.FILE_ANNOTATION_STRING + " " + super.toString() + ","
           + _location.x + "," + _location.y + ","
           + _colorString + "," + _fontString + ",\"" + _annot + "\",\""
           + encodeNL(getDescription()) + "\"");
  }


  /****************************
   * Edit the object definition
   *
   */

  protected void editObj(JFrame frame)
  {
    // Create the appropriate popup
    AnnotationPopup popup =
      new AnnotationPopup(this,
                          frame,
                          "Edit Annotation",
                          getCanvas(),
                          true);

    popup.createEditWindow(100, 150);
    popup.setDataFields();
    popup.setVisible(true);
  }

  ////////////////////
  // Access methods //
  ////////////////////

  /******************************
   * Gets the current annotation string.
   */

  public String getAnnotation()
  {
    return(_annot);
  }

  /*****************************
   * Sets the annotation to the given value.
   *
   * @param annotation     new annotation.
   */

  public void setAnnotation(String annotation)
  {
    _annot = annotation.trim();

    if (isShowing()) {
      updateBoundingBox();
    }
  }  // end of setAnnotation()


  /*****************************
   * Get/Sets the annotation color to the given value.
   *
   * @param color_string     new annotation color string.
   */

  public void setColor(String color_string)
  {
    _colorString = color_string;

    _annotColor = Color.decode(color_string);
  }  // end of setColor()

  public String getColor()
  {
    return (_colorString);
  }

  /*****************************
   * Get/Sets the annotation font to the given value.
   *
   * @param font_string     new annotation font string.
   */

  public void setFont(String font_string)
  {
    _fontString = font_string;

    _annotFont = Font.decode(font_string);

    if (isShowing()) {
      updateBoundingBox();
    }
  }  // end of setFont()

  public String getFont()
  {
    return (_fontString);
  }

  /******************************
   * Sets the current location.
   */

  public void setLocation(Point loc)
  {
    super.setLocation(loc);

    if (isShowing()) {
      updateBoundingBox();
    }
  }


  /******************************
   * Sets the current X location.
   */

  public void setXLocation(int x_loc)
  {
    super.setXLocation(x_loc);

    if (isShowing()) {
      updateBoundingBox();
    }
  }


  /******************************
   * Sets the current Y location.
   */

  public void setYLocation(int y_loc)
  {
    super.setYLocation(y_loc);

    if (isShowing()) {
      updateBoundingBox();
    }
  }




}  // end of class AnnotationObject


