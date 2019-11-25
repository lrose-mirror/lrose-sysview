// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * TextBoxObject
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.lang.Math;
import java.net.InetAddress;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.*;

import edu.ucar.rap.sysview.params.Parameters;

/**
 * Class representing drawable box objects in the SysView diagram.
 *
 * @author Nancy Rehak
 */
public class TextBoxObject extends SysViewObject
{

  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * Width of box object.
   */
  private int _objectWidth =
     Parameters.getInstance().textbox.defaultWidth.getValue();
   // Integer.getInteger("rap.sysview.textbox_width", 100).intValue();

  /**
   * Height of box object.
   */
  private int _objectHeight =
      Parameters.getInstance().textbox.defaultHeight.getValue();
    //Integer.getInteger("rap.sysview.textbox_height", 50).intValue();

  /**
   * Arc width for box object.
   * This is used to determine how * "rounded" the corners of the object are.
   */
  private static int _objectArcWidth =
      Parameters.getInstance().textbox.cornerRadius.getValue();
    //Integer.getInteger("rap.sysview.textbox_arc_width",
      //                 0).intValue();

  /**
   * Arc height for box object.  This is used to determine how
   * "rounded" the corners of the object are.
   */
  private static int _objectArcHeight =
    Parameters.getInstance().textbox.cornerRadius.getValue();
  //Integer.getInteger("rap.sysview.textbox_arc_height",
    //                   0).intValue();

  /**
   * Default beginning X location for the box object.
   */
  private static final int X_START = 50;

  /**
   * Default beginning Y location for the box object.
   */
  private static final int Y_START = 100;

  private static Logger _logger = Logger.getLogger(TextBoxObject.class.getName());

  /////////////////////////
  // Text Box information //
  /////////////////////////

  /**
   * Text component
   */
  private JTextArea _textBox = new JTextArea();


  ///////////////////
  // Render colors //
  ///////////////////

  /**
   * Color to be used for drawing an outline around the process object
   * and for writing the text information.
   */
  private Color _outlineColor =
      Parameters.getInstance().textbox.outlineColor.getValue();
    //Color.getColor("rap.sysview.textbox_outline_color", Color.black);

  /**
   * Font to be used for writing the process text information.
   */
  private Font _font =
      Font.decode(Parameters.getInstance().textbox.fontName.getValue());
    //Font.getFont("rap.sysview.textbox_font", new Font("Dialog",
      //                                                Font.PLAIN, 12));

  private String _fontString = _font.toString();

  /**
   * Fill Color
   */
  private Color _fillColor =
    Parameters.getInstance().textbox.fillColor.getValue();
  //Color.getColor("rap.sysview.textbox_fill_color", Color.darkGray);

  private String _fillColorStr =
  Parameters.getInstance().textbox.cornerRadius.toString();
  //"0x646464"; // dark gray

  /**
   * Location for drawing text box info
   */
  private int _gXLoc = X_START;
  private int _gYLoc = Y_START;

  //////////////////
  // Constructors //
  //////////////////

  /**
   * "Null" constructor.  This creates a TextBoxObject object with
   * the default values.
   *
   * @param parent      the parent object for this object.
   */
  public TextBoxObject(DiagramObject parent)
  {
    this(parent, X_START, Y_START);

  }  // end of TextBoxObject()


  /**
   * Creates a TextBoxObject from a String read from an input file.  The
   * String must be of the form:
   *     <X loc>,<Y loc>,<object width>, <object height>,<fill color>, <font>,
   *     <text> [,<description>]
   *
   * @param parent          the parent objec5 for this object.
   * @param file_line       the line read from the input file.
   */
  public TextBoxObject(DiagramObject parent, String file_line)
  {
    this(parent, 0, 0);

    int cNdx=-1;
    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");
    String token = null;

    token = tokenizer.nextToken();
    if (token == null) token = "true";
    onTop(Boolean.valueOf(token));
    cNdx = file_line.indexOf(",", cNdx+1);

    token = tokenizer.nextToken();
    if (token == null) token = "0";
    setXLocation(Integer.parseInt(token));
    cNdx = file_line.indexOf(",", cNdx+1);

    token = tokenizer.nextToken();
    if (token == null) token = "0";
    setYLocation(Integer.parseInt(token));
    cNdx = file_line.indexOf(",", cNdx+1);

    token = tokenizer.nextToken();
    if (token == null) token = "0";
    objectWidth(Integer.parseInt(token));
    cNdx = file_line.indexOf(",", cNdx+1);

    token = tokenizer.nextToken();
    if (token == null) token = "0";
    objectHeight(Integer.parseInt(token));
    cNdx = file_line.indexOf(",", cNdx+1);

    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setFillColor(token);
    cNdx = file_line.indexOf(",", cNdx+1);

    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setFont(token);
    cNdx = file_line.indexOf(",", cNdx+1);

    int textEnd = file_line.indexOf(",\"");
    if (textEnd == -1) {
      setText(decodeNL(file_line.substring(cNdx+1)));
    } else {
      setText(decodeNL(file_line.substring(cNdx+1, textEnd)));
      setDescription(decodeNL(
                             file_line.substring(textEnd + 1, file_line.length()-1)));
    }
  }

  public TextBoxObject(DiagramObject parent, TextBoxConfig config)
  {
    this(parent);
    try
    {
      onTop( Boolean.valueOf( config.onTop ) );
      setXLocation(Integer.parseInt( config.xloc ));
      setYLocation(Integer.parseInt( config.yloc ));
      objectWidth(Integer.parseInt( config.width ));
      objectHeight(Integer.parseInt( config.height ));
      setFillColor( config.color );
      setFont( config.font );
      setText( decodeNL(config.text ));
      //        setText( config.text );
      setDescription( decodeNL(config.description ));
      //        setDescription( config.description );

    }
    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "Can't configure TextBox Object in Diagram", t );
    }
  }

  /**
   * Creates a TextBoxObject object with the given field values.
   *
   * @param parent       the parent object for this object.
   * @param x_loc        process object X location.
   * @param y_loc        process object Y location.
   */
  public TextBoxObject(DiagramObject parent, int x_loc, int y_loc) {
    super(parent, x_loc, y_loc);

    //    updateBoundingBox();
  }

  /**
   * Creates a TextBoxObject object with the given field values.
   *
   * @param parent       the parent object for this object.
   * @param xLoc         process object X location.
   * @param yLoc         process object Y location.
   * @param color        a String representing the color with which to fill
   */
  public TextBoxObject(DiagramObject parent, int xLoc, int yLoc, String color)
  {
    this(parent, xLoc, yLoc);

    // Set the object values
    _fillColor = Color.getColor(color);
  }

  /**
   * Creates a new TextBoxObject which is a copy of this TextBoxObject.
   * This is done by calling the constructor and passing it its parent
   * and string representation. This is essentially the same mechanism
   * used when creating an object read from a file.
   *
   * @return   new SysViewObject which is a copy of this
   */
  public SysViewObject copy() {

    // make a new copy of this object
    TextBoxObject copy = new TextBoxObject(this.getParent(), this.toString());

    return copy;
  }

  public Config makeConfig()
  {
    TextBoxConfig config = new TextBoxConfig();
    config.onTop = "" + this.onTop();
    config.xloc = "" + this.getXLocation();
    config.yloc = "" + this.getYLocation();
    config.width = "" + this.objectWidth();
    config.height = "" + this.objectHeight();
    config.color = "" + this.getFillColor();
    config.font = "" + this.getFont();
    config.text = "" + this.getText();
    config.description = "" + this.getDescription();
    return config;
  }

  /**
   * Edit the object definition
   *
   */
  protected void editObj(JFrame frame)
  {
    // Create the appropriate popup
    TextBoxPopup popup =
      new TextBoxPopup(this,
                       frame,
                       "Edit TextBox",
                       getCanvas(),
                       true);

    popup.createEditWindow(100, 150);
    popup.setDataFields();
    popup.setVisible(true);
  }

  /////////////////////
  // Drawing methods //
  /////////////////////

  /**
   * Draws the process object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */
  public void draw(Graphics g)
  {
    // Draw the rectangle
    g.setColor(_fillColor);

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0)
      g.fillRect(_boundingBox.x,
                 _boundingBox.y,
                 _boundingBox.width,
                 _boundingBox.height);
    else
      g.fillRoundRect(_boundingBox.x,
                      _boundingBox.y,
                      _boundingBox.width,
                      _boundingBox.height,
                      _objectArcWidth, _objectArcHeight);

    drawOutline(g);

    // Label the rectangle with the process name and instance

    g.setFont(_font);

    drawObjectInfo(g);

  } // end of draw()


  /**
   * Draws the outline of the object on the given Graphics at the given
   * location.
   *
   * @param g       Graphics object to use for drawing.
   */
  public void drawOutline(Graphics g)
  {
    drawOutline(g, _boundingBox.x, _boundingBox.y);
  }

  public void drawOutline(Graphics g, int x, int y)
  {
    g.setColor(_outlineColor);

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0)
      g.drawRect(x, y,
                 _boundingBox.width,
                 _boundingBox.height);
    else
      g.drawRoundRect(x, y,
                      _boundingBox.width,
                      _boundingBox.height,
                      _objectArcWidth, _objectArcHeight);
  }


  public void drawOutline(Graphics g, Point pt)
  {
    drawOutline(g, pt.x - _objectWidth / 2, pt.y - _objectHeight / 2);
  }

  /////////////////////
  // Utility methods //
  /////////////////////

  //
  // Set the starting location for drawing the text box info
  //

  protected void setGXYLoc()
  {
    if (_textBox.getText().length() == 0) {
      return;
    }

    StringTokenizer tokenizer = new StringTokenizer(_textBox.getText(), "\n");
    Vector strings = new Vector();
    String curStr;

    int longest = 0;
    int lNdx = -1;
    int cNdx = 0;

    while (tokenizer.hasMoreTokens()) {
      curStr = (String)tokenizer.nextElement();
      strings.addElement(curStr);
      if (curStr.length() > longest) {
        longest = curStr.length();
        lNdx = cNdx;
      }
      cNdx++;
    }

    FontMetrics font_metrics = getCanvas().getGraphics().getFontMetrics(_font);

    if (longest > 0) {
      _gXLoc = _location.x - (font_metrics.stringWidth((String)strings.elementAt(lNdx)) +6)/2;
      _gYLoc = _location.y - ( (strings.size()-1) * font_metrics.getHeight() )/2;
    }

  }

  protected void drawObjectInfo(Graphics g)
  {
    if (_textBox.getText().length() == 0) {
      return;
    }

    StringTokenizer tokenizer = new StringTokenizer(_textBox.getText(), "\n");
    Vector strings = new Vector();
    String curStr;

    FontMetrics font_metrics = getCanvas().getGraphics().getFontMetrics(_font);
    int draw_x = _gXLoc;
    int draw_y = _gYLoc;
    int y_step = font_metrics.getHeight()+1;

    while(tokenizer.hasMoreTokens())
    {
      curStr = (String)tokenizer.nextElement();
      g.drawString(curStr, draw_x, draw_y);
      draw_y += y_step;
    }
  }


  /**
   * Adjust (if necessary) the _objectHeight
   * to accomodate the displayable text box
   * parameter
   */
  protected void adjustObjSize()
  {
    if (_textBox.getText().length() == 0) {
      return;
    }

    int font_height = getCanvas().getGraphics().getFontMetrics(_font).getHeight();

    if ( (Math.abs(_location.x - _gXLoc) + 10) * 2 > _objectWidth) {
      _objectWidth = (Math.abs(_location.x - _gXLoc) + 10) *2;
    }
    if ( ((Math.abs(_location.y - _gYLoc) * 2) + font_height + 10) > _objectHeight) {
      _objectHeight = Math.abs(_location.y - _gYLoc)*2 + font_height + 10;
    }
  }


  /**
   * Updates the object's bounding box information based on the
   * object's current location and size.
   */
  private void updateBoundingBox()
  {
    // make sure this object is even on the screen before trying to lay it out
    // according to the font metrics
    //    if(isShowing()) {
    //      setGXYLoc();
    //    }

    _boundingBox.setBounds(_location.x - _objectWidth / 2,
                           _location.y - _objectHeight / 2,
                           _objectWidth, _objectHeight);
  }

  /**
   * Returns a string representation of the TextBoxObject object.  This
   * is the string which must be written to the file representing the
   * SysView diagram.
   *
   * @return       string representation of object.
   */
  public String toString()
  {
    String string = SysViewObject.FILE_TEXTBOX_STRING + " " + super.toString()
      + "," + _location.x + "," + _location.y + ","
      + _objectWidth + "," + _objectHeight + "," + getFillColor()
      + "," + _fontString + "," + encodeNL(getText()) + ",\""
      + encodeNL(getDescription()) + "\"";
    return string;
  }

  /**
   * Set the Text Component to the specified string
   * Adjust the object height and width as necessary
   * Set the (x,y) pos for drawing the object
   */
  protected void setText(String str)
  {
    // Strip beginning/ending quotes
    str.trim();
    if ( (str.indexOf('"') == 0) &&
         (str.lastIndexOf('"') == (str.length()-1))) {
      String tempStr = str.substring(1, str.length()-2);
      str = tempStr;
    }
    _textBox.setText(str);

    if(isShowing()) {
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    }
  }

  protected String getText()
  {
    return (_textBox.getText());
  }

  protected void setFillColor(String str)
  {
    _fillColorStr = str;
    _fillColor = Color.decode(str);
  }

  protected String getFillColor()
  {
    return _fillColorStr;
  }

  protected void setFont(String font_str)
  {
    _fontString = font_str;
    _font = Font.decode(font_str);
  }

  protected String getFont()
  {
    return (_fontString);
  }

  /**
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
      g.setColor(_fillColor);
      g.setFont(_font);
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    } finally {
      g.dispose();
    }
  }

  /**
   * Set the object's location.
   *
   * @param pt        the object's new location.
   */
  public void setLocation(Point pt)
  {
    super.setLocation(pt);

    if (isShowing()) {
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    }
  }


  /**
   * Set the object's X location.
   *
   * @param x_loc      the object's new X location.
   */
  public void setXLocation(int x_loc)
  {
    super.setXLocation(x_loc);

    if (isShowing()) {
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    }
  }


  /**
   * Set the object's Y location.
   *
   * @param y_loc       the object's new Y location.
   */
  public void setYLocation(int y_loc)
  {
    super.setYLocation(y_loc);

    if (isShowing()) {
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    }
  }

  /**
   * Set the object width
   *
   * @param width        new _objectWidth
   */
  public void objectWidth(int width)
  {
    _objectWidth = width;
    if (isShowing()) {
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    }
  }

  /**
   * Get the object width
   */
  public int objectWidth()
  {
    return (_objectWidth);
  }

  /**
   * Set the object height
   *
   * @param height        new _objectHeight
   */
  public void objectHeight(int height)
  {
    _objectHeight = height;
    if (isShowing()) {
      setGXYLoc();
      adjustObjSize();
      updateBoundingBox();
    }
  }

  /**
   * Get the object height
   *
   */
  public int objectHeight()
  {
    return (_objectHeight);
  }

}  // end of class TextBoxObject








