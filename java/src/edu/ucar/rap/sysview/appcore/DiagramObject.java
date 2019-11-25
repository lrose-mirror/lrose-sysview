// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DiagramObject
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.lang.Boolean;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import java.util.*;
import java.util.logging.*;

import edu.ucar.rap.xml.*;
import edu.ucar.rap.sysview.params.Parameters;

/**
 * Class representing diagram composite objects in the SysView diagram.
 *
 * @author Nancy Rehak
 */
public class DiagramObject extends MonitoredObject
{

  /////////////////////////////
  // Object rendering values //
  /////////////////////////////

  /**
   * Menu items in the popup menu.
   */
  private JMenuItem _enablerItem;

  /**
   * Base frame for rendering diagram.
   */

  private SysViewFrame _frame;

  /**
   * Canvas for rendering diagram.
   */

  private SysViewCanvas _canvas;

  /**
   * Icon images.
   */
  private Image _image = null;
  private int _imageWidth = 0;
  private int _imageHeight = 0;
  private Image _imageOk = null;
  private Image _imageImpaired = null;
  private Image _imageDisabled = null;
  private Image _imageDown = null;

  /**
   * Diagram label.  This is the name that appears in the frame
   * title and is used on the icon.
   */
  private String _label;

  /**
   * Font to be used for rendering the diagram label.
   */
  private Font _labelFont =
  Font.decode(Parameters.getInstance().diagram.labelFontName.getValue());

  /**
   * Color to be used for rendering the label.
   */
  private Color _labelColor =
    Parameters.getInstance().diagram.labelColor.getValue();
  //Color.getColor("rap.sysview.diagram_label_color", Color.black);

  /**
   * The children of the diagram.
   */
  private Vector _children = new Vector();

  /**
   * Current grid state based on user selection.  The grid will not
   * be displayed when _editable is false, even if this flag is true.
   */
  private boolean _gridOn;

  /**
   * Flag indicating whether the last mapper query time should be displayed.
   *
   */
  private static boolean _displayLastQueryTime =
      Parameters.getInstance().diagram.displayLastQueryTime.getValue();

  /////////////
  // Logging //
  /////////////
  
  private static 
    Logger _logger = Logger.getLogger(DiagramObject.class.getName());
  
  //////////////////
  // Constructors //
  //////////////////

  /**
   * "Null" constructor.  This creates a DiagramObject object with
   * the default values.
   *
   * @param parent     the parent diagram for this object.
   */
  public DiagramObject(DiagramObject parent) {
    this(parent, 
	 Parameters.getInstance().diagram.windowX.getValue(),
	 Parameters.getInstance().diagram.windowY.getValue(),
	 Parameters.getInstance().diagram.windowX.getValue(),
	 Parameters.getInstance().diagram.windowY.getValue(),
	 Parameters.getInstance().diagram.windowWidth.getValue(),
	 Parameters.getInstance().diagram.windowHeight.getValue(),
         SysViewStatus.PRIORITY_HIGH,
         SysViewStatus.STATUS_DOWN, "", "", (String)null);
  }

  /**
   * Constructor which creates the diagram object at the given
   * location.
   *
   * @param parent      the parent diagram for this object.
   * @param location    location for the diagram object.
   */
  public DiagramObject(DiagramObject parent, Point location) {
    this(parent, location.x, location.y,
         Parameters.getInstance().diagram.windowX.getValue(),
         Parameters.getInstance().diagram.windowY.getValue(),
         Parameters.getInstance().diagram.windowWidth.getValue(),
	 Parameters.getInstance().diagram.windowHeight.getValue(),
         SysViewStatus.PRIORITY_HIGH,
         SysViewStatus.STATUS_DOWN, "", "", (String)null);
  }

  /**
   * Constructor which creates the diagram object at the given
   * location.
   *
   * @param parent         the DiagramObject parent diagram for this object
   * @param location_x     the integer X coord of the location of the diagram in the parent
   * @param location_y     the integer Y coord of the location of the diagram in the parent
   * @param windowX        the integer X location of the diagram window
   * @param windowY        the integer Y location of the diagram window
   * @param windowWidth    the integer width of the diagram window
   * @param windowHeight   the integer height of the diagram window
   * @param priority       the integer representing the diagram's priority
   * @param status         the integer representing the diagram's status
   * @param label          the String to use as the diagram's label
   * @param infoLink       the String to use as a url for info in the web dump
   * @param description    a String description of the diagram
   */
  public DiagramObject(DiagramObject parent,
                       int location_x, int location_y,
                       int windowX, int windowY,
                       int windowWidth, int windowHeight,
                       int priority, int status,
                       String label, String infoLink, String description) {

    super(parent, location_x, location_y);
    _status = new DiagramStatus(this);

    // Set the diagram's priority and status
    try {
      _status.setPriority(priority);
      _status.setStatus(status);
    }
    catch (Throwable e)
    {
      _logger.log(Level.SEVERE, "DiagramObject ", e );
    }

    // the popup menu must be created after status is set
    addPopupMenuItems();
    _label = label;

    // Create the base frame
    if (parent == null) {
      _frame = new SysViewMainFrame(_label, this, true,
				    _displayLastQueryTime);
    } else {
      _frame = new SysViewSubFrame(_label, this, true,
				   _displayLastQueryTime);
    }

    _canvas = _frame.getCanvas();

    if (_editable && _gridOn) {
      _canvas.setGridState(true);
    } else {
      _canvas.setGridState(false);
    }

    // Set the diagram and frame's label string and the description
    setLabel(label);
    setWindowLocation(windowX, windowY);
    setWindowWidth(windowWidth);
    setWindowHeight(windowHeight);
    setInfoLink(infoLink);
    if (description != null) {
      description = decodeNL(description);
    }
    setDescription(description);

    // Set the images for the object

    _imageOk = SysViewImages.getOk();
    _imageImpaired = SysViewImages.getImpaired();
    _imageDisabled = SysViewImages.getDisabled();
    _imageDown = SysViewImages.getDown();

    // Update the object's image and bounding box
    updateImage();

  }

  /**
   * Creates a DiagramObject from a String read from an input file.  The
   * String must be of the form:
   *     <X loc>,<Y loc>,<window width>,<window height>,<ok gif>,
   *     <impaired gif>,<down gif>,<priority>,<status>,<label>[,<description>]
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */

  public DiagramObject makeDiagramObject(DiagramObject parent,
                                         String file_line) {

    // Note that we aren't using a StringTokenizer to pull apart
    // the file_line.  This is done because the diagram label, which
    // comes at the end of the diagram begin line, may contain the
    // separator, a comma, and we don't want to lose the text after
    // any comma in the label.  Since we have to figure out where the
    // label begins on the line anyway, we might as well parse the
    // line while we do this.
    // APD This *can* be done just as easily with a StringTokenizer, and
    // it should be modified to do so in the future

    int xLoc, yLoc, windowX, windowY, windowWidth, windowHeight;
    int priority = 0;
    int status = 0;
    String label, description;
    String infoLink = new String("");
    int comma_loc;
    String token_string;

    // Read the X location
    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    xLoc = Integer.parseInt(token_string);
    file_line = file_line.substring(comma_loc + 1);

    // Read the Y location
    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    yLoc = Integer.parseInt(token_string);
    file_line = file_line.substring(comma_loc + 1);

    // Set the window X and Y
    windowX = 0;
    windowY = 0;

    // Read the window width
    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    windowWidth = Integer.parseInt(token_string);
    file_line = file_line.substring(comma_loc + 1);

    // Read the window height
    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    windowHeight = Integer.parseInt(token_string);
    file_line = file_line.substring(comma_loc + 1);

    // Read the priority
    comma_loc = file_line.indexOf(',');
    try {
      priority = SysViewStatus.stringToPriority(file_line.substring(0, comma_loc));
    } catch (InvalidPriorityException e) {
      // old-style line, with diagram types, so move past them
      file_line = file_line.substring(comma_loc + 1);
      comma_loc = file_line.indexOf(',');
      file_line = file_line.substring(comma_loc + 1);
      comma_loc = file_line.indexOf(',');
      file_line = file_line.substring(comma_loc + 1);
      comma_loc = file_line.indexOf(',');
      try {
        priority = SysViewStatus.stringToPriority(file_line.substring(0, comma_loc));
      } catch (InvalidPriorityException e2) {
        _logger.log(Level.SEVERE, "DiagramObject.makeDiagramObject ", e2);
      }
    }

    file_line = file_line.substring(comma_loc + 1);

    // Read the status
    comma_loc = file_line.indexOf(',');
    try {
      status = SysViewStatus.stringToStatus(
              file_line.substring(0, comma_loc));
    }
    catch (InvalidStatusException e) {
      _logger.log(Level.SEVERE, "DiagramObject.makeDiagramObject ", e );
    }
    file_line = file_line.substring(comma_loc + 1);

    // If this is a new style file
    if (file_line.length() > 0 && file_line.charAt(0) == '"') {

      // Read the label
      comma_loc = file_line.indexOf("\",");
      if (comma_loc > 2) {
        label = file_line.substring(1, comma_loc);
      } else {
        label = (String)null;
      }
      file_line = file_line.substring(comma_loc+2);

      // If this is an even newer file! (gosh this should be replaced with XML)
      if (file_line.length() > 0 && file_line.charAt(0) != '"') {

        // Read the infoLink
        comma_loc = file_line.indexOf(',');
        if (comma_loc > 1) {
          infoLink = file_line.substring(0, comma_loc);
        }
        file_line = file_line.substring(comma_loc+1);
      }

      // Read the description (the rest of the line)
      if (file_line.length() > 2) {
        description = decodeNL(file_line.substring(1, file_line.length()-1));
      } else {
        description = (String)null;
      }
    }
    // If this is an old style file
    else {

      // Read the label
      comma_loc = file_line.length();
      if (comma_loc > 0) {
        label = file_line;
      } else {
        label = (String)null;
      }

      // Description is null
      description = (String)null;
    }

    // Now create the diagram and update the bounding box and image
    DiagramObject obj =
      new DiagramObject(parent, xLoc, yLoc,
			windowX, windowY,
                        windowWidth, windowHeight,
                        priority, status, label, infoLink,
                        description);
    obj.updateImage();
    return obj;

  }

  /**
   * Should never get here because DiagramObjects are treated as a special case
   * in DiagramConfig()
   */
  public Config makeConfig()
  {
    return null;
  }

  /**
   * Creates a new DiagramObject which is a copy of this DiagramObject.
   * This is done by calling the constructor and passing it its parent
   * and string representation. This is essentially the same mechanism
   * used when creating an object read from a file.
   *
   * @return   new DiagramObject which is a copy of this
   */
  public SysViewObject copy() {

    // print the current diagram's info to create a copy
    String objectInfo = this.toString();
    String diagram = objectInfo.substring(
            SysViewObject.FILE_DIAGRAM_BEGIN_STRING.length(),
            objectInfo.indexOf("\n"));
    diagram = diagram.trim();
    DiagramObject copy = makeDiagramObject(this.getParent(), diagram);

    // make the remaining info into a reader
    String contents = objectInfo.substring(objectInfo.indexOf("\n"));
    StringReader stringReader = new StringReader(contents);
    LineNumberReader lineReader = new LineNumberReader(stringReader);

    // use the file loading mechanism to construct the diagram's contents
    try {
      copy.loadFromFile(lineReader);
    } catch (java.io.IOException e) {
      _logger.log(Level.WARNING, "DiagramObject.copy ", e );
    }

    // return the copy
    return copy;

  }

  /**
   * Adds other popup menu items to those already added by the SysViewObject
   * base class. All SysViewObjects have Copy, Cut, and Edit in their popups
   * by default.
   */
  protected void addPopupMenuItems() {

    if (_status.isEnabled()) {
      _enablerItem = new JMenuItem("Disable Object");
    } else {
      _enablerItem = new JMenuItem("Enable Object");
    }
    _enablerItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          setEnabled(_enablerItem.getText().equals("Enable Object"));
        }
      });
    _popupMenu.add(_enablerItem);

  }

  /////////////////
  // Destructors //
  /////////////////

  /**
   * Disposes of the system resources used by the object.  This object
   * should not be used after this is called.
   */
  public void dispose() {
    _frame.dispose();
  }

  /////////////////////
  // Drawing methods //
  /////////////////////

  /**
   * Draws the diagram object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */

  public void draw(Graphics g) {

    // Prepare and draw the image
    if (_image != null) {
      g.drawImage(_image, _location.x - (_imageWidth / 2),
                  _location.y - (_imageHeight / 2),
                  getTopDiagram().getCanvas());
    }

    // Draw the label
    g.setFont(_labelFont);
    g.setColor(_labelColor);

    FontMetrics label_metrics = g.getFontMetrics();

    g.drawString(_label,
                 _location.x -
                 (label_metrics.stringWidth(_label) / 2),
                 _location.y + (_imageHeight / 2) + label_metrics.getHeight());

  }

  /**
   * Draws the outline of the object on the given Graphics at the object's
   * current location.
   *
   * @param g       Graphics object to use for drawing.
   */
  public void drawOutline(Graphics g) {
    drawOutline(g, _location);
  }

  /**
   * Draws the outline of the object on the given Graphics at the given
   * location.
   *
   * @param g       Graphics object to use for drawing.
   * @param pt      location for outline drawing.
   */
  public void drawOutline(Graphics g, Point pt) {
    if (_image != null)
      g.drawRect(pt.x - (_imageWidth / 2),
                 pt.y - (_imageHeight / 2),
                 _imageWidth, _imageHeight);
  }

  /**
   * Draws the children of the diagram in the given canvas.
   *
   * @param g       Graphics object to use for drawing.
   */
  public void drawChildren(Graphics g) {
    // Draw the !onTop objects first
    Enumeration list_enum = getChildren();
    while (list_enum.hasMoreElements())
    {
      SysViewObject object = (SysViewObject)list_enum.nextElement();
      if (!object.onTop().booleanValue()) {
        object.draw(g);
      }
    }

    // draw the others
    list_enum = getChildren();
    while (list_enum.hasMoreElements())
    {
      SysViewObject object = (SysViewObject)list_enum.nextElement();
      if (object.onTop().booleanValue()) {
        object.draw(g);
      }
    }
  }

  /**
   * Repaints all diagrams
   *
   * @param clearFlag  a boolean flag indicating if the diagram canvases
   *                   should be cleared before repainting.
   */
  public void repaintAll(boolean clearFlag) {
    getTopDiagram().repaintAllChildren(clearFlag);
  }

  /**
   * Repaints this diagram and all sub-diagrams of this diagram.
   *
   * @param clearFlag  a boolean flag indicating if the diagram canvases
   *                   should be cleared before repainting.
   */
  public void repaintAllChildren(boolean clearFlag) {

    // Repaint all sub-diagrams
    Enumeration child_enum = getChildren();
    while (child_enum.hasMoreElements()) {

      SysViewObject object = (SysViewObject)child_enum.nextElement();
      if (object instanceof DiagramObject) {
        DiagramObject diagram = (DiagramObject)object;
        diagram.repaintAllChildren(clearFlag);
      }
    }

    // Repaint this diagram
    repaint(clearFlag);

  }

  /////////////////////////////
  // Status accessor methods //
  /////////////////////////////

  /**
   * Sets the object's status to STATUS_NONE or STATUS_DISABLED, depending on
   * the value of the boolean argument. This method modifies the popup menu
   * label, calls the status object to modify the status, then redraws itself.
   * The status object is responsible for changing the status of all children
   * of this diagram.
   *
   * @param  state  a boolean value where:
   *                true sets the object's status to STATUS_DOWN (default)
   *                false sets the object's status to STATUS_DISABLED
   */
  public void setEnabled(boolean state) {

    // For some reason, the call to setLabel() causes a null pointer
    // exception in the native Motif peer, though it changes the label
    // just fine (?!). Catch this exception and ignore it for now. APD
    try {
      _enablerItem.setText((state)?"Disable Object":"Enable Object");
    } catch (NullPointerException bogus) {
      // ignore
    }
    _status.setEnabled(state);
    
    // Update this diagram's image to reflect its state and redraw the parent
    updateImage();
    _parent.repaint(true);

  }


  ////////////////////
  // Event handlers //
  ////////////////////

  /**
   * Handles special mouse event on this object.
   *
   * @param event   the mouse event that occurred.
   */
  public void handleMouseEvent(MouseEvent event)
  {
    // Check for double click on diagram to navigate to child object
    // If this event is not present, handle in the super class
    try
    {
      if (event.isPopupTrigger() == false &&
          (event.getID() == MouseEvent.MOUSE_CLICKED ||
           event.getID() == MouseEvent.MOUSE_PRESSED) &&
          (event.getClickCount() >= 2)) {
        setFirstPoint(null);
        setLastPoint(null);
        if (!_frame.isIconified()) {
          // If the window is not iconified, just show it.
          _frame.display();
          _frame.toFront();
        } else {
          // Otherwise, close the window and reopen it to force a deiconify
          _frame.setVisible(false);
          _frame.display();
        }
      } else {
        super.handleMouseEvent(event);
      }
    }
    catch( Throwable t )
    {
      _logger.log(Level.WARNING, "DiagramObject.handleMouseEvent ", t );
    }
  }

  /////////////////////
  // Loading methods //
  /////////////////////

  /**
   * Loads the list from the given file.
   *
   * @param file_name        the name of the file to load the data from.
   *
   * @exception IOException
   *                         if any I/O errors are encountered while
   *                           reading from the file.
   */
  public void loadFromFile(String file_name) throws IOException {
    // set the hourglass cursor
    _canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));

    FileReader input_file_reader = null;

    // Clear out any objects currently in the list

    removeAllChildren();

    // Now load the new file

    try
    {
      // Open the input file

      if( (SysViewDiagram.getInstance().getDiagramRead() ) ) // XML FILE
      {
        XMLizable root = XMLFactory.readFile( file_name, false );
        loadFromFile( root );
      }
      else // OLD WAY - DIAGRAM FILE - NOT XML
      {
        input_file_reader = new FileReader(file_name);

        // Read each of the lines in the file

        LineNumberReader buffered_reader =
          new LineNumberReader(input_file_reader);

        loadFromFile(buffered_reader);
      }

    }
    finally
    {
      // Close the input file

      if (input_file_reader != null)
        input_file_reader.close();
    }

    // reset the cursor
    _canvas.setCursor(Cursor.getDefaultCursor());
  }


  /**
   * Loads the list from the given file.
   *
   * @param reader        the LineNumberReader object from which to read
   *                        the diagram.
   *
   * @exception IOException
   *                         if any I/O errors are encountered while
   *                           reading from the file.
   */
  public void loadFromFile(LineNumberReader reader) throws IOException {

    // Read each of the lines in the file
    String input_line;
    while ((input_line = reader.readLine()) != null &&
           !input_line.startsWith(SysViewObject.FILE_DIAGRAM_END_STRING)) {
      // Skip blank lines

      input_line = input_line.trim();

      if (input_line.length() == 0)
        continue;

      // Skip comment lines

      if (input_line.charAt(0) == '#')
        continue;

      // Determine which type of object the line represents

      String obj_info;

      if (input_line.startsWith(SysViewObject.FILE_INSTANCE_STRING))
      {
        String label =
          input_line.substring(SysViewObject.FILE_INSTANCE_STRING.length());
        label = label.trim();
        setLabel(label);
      }
      else if (input_line.startsWith(SysViewObject.FILE_PROCESS_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_PROCESS_STRING.length());
        obj_info = obj_info.trim();

        ProcessObject process = new ProcessObject(this, obj_info);
        addChild(process);
      }
      else if (input_line.startsWith(SysViewObject.FILE_DATASET_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_DATASET_STRING.length());
        obj_info = obj_info.trim();
        DatasetObject dataset = new DatasetObject(this, obj_info);
        addChild(dataset);
      }
      else if (input_line.startsWith(SysViewObject.FILE_TEXTBOX_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_TEXTBOX_STRING.length());
        obj_info = obj_info.trim();

        TextBoxObject textbox = new TextBoxObject(this, obj_info);
        addChild(textbox);
      }
      else if (input_line.startsWith(SysViewObject.FILE_FLOW_LINE_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_FLOW_LINE_STRING.length());
        obj_info = obj_info.trim();

        FlowLineObject flow_line = new FlowLineObject(this, obj_info);
        addChild(flow_line);
      }
      else if (input_line.startsWith(SysViewObject.FILE_ANNOTATION_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_ANNOTATION_STRING.length());
        obj_info = obj_info.trim();

        AnnotationObject annot = new AnnotationObject(this, obj_info);
        addChild(annot);
      }
      else if (input_line.startsWith(SysViewObject.FILE_POLYLINE_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_POLYLINE_STRING.length());
        obj_info = obj_info.trim();

        PolylineObject polyline = new PolylineObject(this, obj_info);
        addChild(polyline);
      }
      else if (input_line.startsWith(SysViewObject.FILE_DIAGRAM_BEGIN_STRING))
      {
        obj_info =
          input_line.substring(SysViewObject.FILE_DIAGRAM_BEGIN_STRING.length());
        obj_info = obj_info.trim();

        DiagramObject diagram = makeDiagramObject(this, obj_info);
        diagram.loadFromFile(reader);
        addChild(diagram);
      }
      else
      {
        String msg = "Invalid object type found in file on line " +
          reader.getLineNumber() + ": " + input_line;
        _logger.warning(msg);
        continue;
      }
    }

    // Disable the object if necessary
    if (getStatus() == SysViewStatus.STATUS_DISABLED) {
      setEnabled(false);
    }

    // Repaint the canvas
    if (_parent != null)
      _parent.repaint(false);

  }  // end of loadFromFile()

  /**
   * NEW File Reader, given XMLizable root node.
   * TO DO : comment about XML file structure.....................................
   */

  public void loadFromFile( XMLizable root )
  {
    try
    {
      DiagramConfig config = (DiagramConfig) root;
      setLabel( config.label );
      int xLocRoot = Integer.parseInt(config.xloc);
      int yLocRoot = Integer.parseInt(config.yloc);
      int windowXRoot = Integer.parseInt(config.windowX);
      int windowYRoot = Integer.parseInt(config.windowY);
      int windowWidthRoot = Integer.parseInt(config.windowWidth);
      int windowHeightRoot = Integer.parseInt(config.windowHeight);

      _frame.setLocation(windowXRoot, windowYRoot);
      _frame.setWidth(windowWidthRoot);
      _frame.setHeight(windowHeightRoot);

      ArrayList subdiagrams = config.getDiagrams();
      Iterator it = subdiagrams.iterator();
      while( it.hasNext() )
      {
        DiagramConfig sub = (DiagramConfig) it.next();

        int xLoc = Integer.parseInt(sub.xloc);
        int yLoc = Integer.parseInt(sub.yloc);
        int windowX = Integer.parseInt(sub.windowX);
        int windowY = Integer.parseInt(sub.windowY);
        int windowWidth = Integer.parseInt(sub.windowWidth);
        int windowHeight = Integer.parseInt(sub.windowHeight);
        int status = SysViewStatus.stringToStatus(sub.status);
        int priority = SysViewStatus.stringToPriority(sub.priority);
        String description = sub.description;
        String infoLink = sub.infoLink;
        String label = sub.label;

        DiagramObject diagramobj =
          new DiagramObject( this, xLoc, yLoc,
			     windowX, windowY,
                             windowWidth, windowHeight,
                             priority, status, label, infoLink,
                             description);

        diagramobj.updateImage();
        diagramobj.loadFromFile( sub );
        addChild(diagramobj);

      }

      ArrayList thingies = config.getThingies();
      it = thingies.iterator();
      while( it.hasNext() )
      {
        Config thing = (Config) it.next();
        SysViewObject thingy = thing.makeObject( this, thing );
        addChild( thingy );
      }

      //      ArrayList annotations = config.getAnnotations();
      //      it = annotations.iterator();
      //      while( it.hasNext() )
      //      {
      //        AnnotationConfig ann = (AnnotationConfig) it.next();
      //        AnnotationObject annotation = new AnnotationObject(this, ann);
      //        addChild(annotation);
      //      }
      //
      //      ArrayList flowlines = config.getFlowlines();
      //      it = flowlines.iterator();
      //      while( it.hasNext() )
      //      {
      //        FlowLineConfig flc = (FlowLineConfig) it.next();
      //        FlowLineObject flowline = new FlowLineObject(this, flc);
      //        addChild(flowline);
      //      }

      // Disable the object if necessary
      if (getStatus() == SysViewStatus.STATUS_DISABLED) {
        setEnabled(false);
      }

      // Repaint the canvas
      if (_parent != null)
        _parent.repaint(false);
    }

    catch( Throwable t )
    {
      _logger.log(Level.SEVERE, "Can't configure Diagram Object in Diagram", t );
    }
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /**
   * Returns a string representation of the DiagramObject object.  This
   * is the string which must be written to the file representing the
   * SysView diagram.
   *
   * @return       string representation of object.
   */

  public String toString() {

    Dimension window_size = _frame.getSize();
    String string = "";

    if (_parent == null) {
      string = "#";
    } else {
      string = SysViewObject.FILE_DIAGRAM_BEGIN_STRING + " "
        + _location.x + "," + _location.y + ","
        + window_size.width + "," + window_size.height + ","
        + getPriorityString() + ","
        + getStatusString() + ",\""
        + _label + "\"," + getInfoLink() + ",\""
        + encodeNL(getDescription()) + "\"";
    }

    Enumeration list_enum = getChildren();

    while (list_enum.hasMoreElements())
    {
      SysViewObject object = (SysViewObject)list_enum.nextElement();

      string += "\n" + object.toString();
    }

    if (_parent != null)
      string += "\n" + SysViewObject.FILE_DIAGRAM_END_STRING;

    return string;
  }

  /**
   * Dumps the current list state to the indicated output file.
   *
   * @param file_name    name of file to dump the list to.
   *
   * @exception IOException
   *                     if any I/O errors occur while writing the output
   *                       file.
   */
  public void dumpToFile(String file_name) throws IOException {
    
    // check that we want to do this

//     String title = "Saving diagram to file";
//     String message[] = {
//       "Overwrite file: " + file_name
//     };
//     int result = JOptionPane.showConfirmDialog
//       (null, message, title,
//        JOptionPane.YES_NO_OPTION,
//        JOptionPane.WARNING_MESSAGE);
//     if (result != JOptionPane.YES_OPTION) {
//       return;
//     }

    if( false ) // OLD WAY - DIAGRAM FILE - NOT XML
    {

      OutputStream output_file = null;
      try {
        // Open the output file

        output_file = new FileOutputStream(file_name);
        PrintWriter writer = new PrintWriter(output_file);

        // Print out the file header

        writer.println("#");
        writer.println("# SysView diagram file");
        writer.println("#");
        writer.println("# This file describes the objects appearing in the " +
                       "SysView or SysViewEdit diagram area.");
        writer.println("# Currently there are two types of objects: dataset " +
                       "objects and process objects.");
        writer.println("# Each object is specified on a separate line in " +
                       "the file.");
        writer.println("#");
        writer.println("# The process instance (the title for the window) is " +
                       "specified");
        writer.println("# as follows.  Note that if a process instance is " +
                       "specified more than once,");
        writer.println("# the last one in the file is used.  Note also " +
                       "that the");
        writer.println("# instance name can contain spaces.");
        writer.println("#   " + FILE_INSTANCE_STRING + " <instance>");
        writer.println("#");
        writer.println("# Process objects are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_PROCESS_STRING +
                       " <on top flag>," +
                       " <process name>,<process instance>,<host>," +
                       "<location x>,<location y>,<priority>");
        writer.println("#");
        writer.println("# Dataset objects are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_DATASET_STRING +
                       " <on top flag>," +
                       " <data type>,<data dir>," +
                       "<data mapper host>," +
                       "<location x>,<location y>,<priority>");
        writer.println("#");
        writer.println("# Annotations are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_ANNOTATION_STRING +
                       " <on top flag>," +
                       " <location x>,<location y>," +
                       "<color string>,<font string>,<annotation text>");
        writer.println("#");
        writer.println("# Flow lines are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_FLOW_LINE_STRING +
                       " <on top flag>," +
                       " <arrow direction>, <vertex1 x> <vertex1 y>,<vertex2 x> <vertex2 y>,...");
        writer.println("#");
        writer.println("# Polyline annotations are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_POLYLINE_STRING +
                       " <on top flag>," +
                       " <vertex1 x> <vertex1 y>,<vertex2 x> <vertex2 y>,...");
        writer.println("#");
        writer.println("# Text Boxes are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_TEXTBOX_STRING +
                       " <on top flag>," +
                       " <location x>,<location y>,<width>,<height>," +
                       "<color string>,<font string>,<text line>,<'^NL^'>,...");
        writer.println("#");
        writer.println("# Sub-diagrams are specified as follows:");
        writer.println("#   " + SysViewObject.FILE_DIAGRAM_BEGIN_STRING +
                       " <location x>,<location y>," +
                       "<window width>,<window height>," +
                       "<ok gif>,<impaired gif>,<down gif>," +
                       "<priority>,<label>");
        writer.println("#       <objects within the subdiagram>");
        writer.println("#   " + SysViewObject.FILE_DIAGRAM_END_STRING);
        writer.println("#");

        // Print out the instance name

        writer.println(FILE_INSTANCE_STRING + " " + _label);

        // Print out the diagram

        writer.println(this);
        writer.flush();
      } finally {
        // Close the output file

        if (output_file != null)
          output_file.close();
      }
    }
    else
    {
      //NEW WAY XML
      try
      {
        DiagramConfig config = new DiagramConfig( this );
        XMLFactory.writeFile( file_name, config );
      }
      catch( Throwable t )
      {
        _logger.log(Level.SEVERE, "DiagramObject.dumpToFile - Can't write XML", t );
      }
    }

  }  // end of dumpToFile()


  ////////////////////////////////
  // Child manipulation methods //
  ////////////////////////////////

  /**
   * Adds a child to the DiagramObject.
   *
   * @param child  the SysViewObject child to add to diagram
   */
  public void addChild(SysViewObject child) {
    _children.addElement(child);
  }

  /**
   * Adds a child to the diagram.
   *
   * @param object_type   type of object to add, e.g.
   *                        SysViewObject.PROCESS_OBJECT.
   */
  public void addChild(int object_type) {
    switch (object_type)
    {
      case SysViewObject.PROCESS_OBJECT :
        addProcess();
        break;

      case SysViewObject.DATASET_OBJECT :
        addDataSet();
        break;

      case SysViewObject.TEXTBOX_OBJECT :
        addTextBox();
        break;

      case SysViewObject.ANNOTATION_OBJECT :
        addAnnotation();
        break;

      case SysViewObject.FLOW_LINE_OBJECT :
        addFlowLine();
        break;

      case SysViewObject.POLYLINE_OBJECT :
        addPolyline();
        break;

      case SysViewObject.DIAGRAM_OBJECT :
        addDiagram();
        break;

      default:
        _logger.warning( "DiagramObject.addChild: reached default - unknown object_type" );
    }  // endswitch - object_type
  }

  /**
   * Gets the child diagram of this diagram which has the given label.
   *
   * @param childLabel  the label of the DiagramObject child
   * @return the DiagramObject child or null if none is found
   */
  public DiagramObject getChildDiagram(String childLabel) {
    // make sure there are children
    if (_children.size() == 0) {
      return (DiagramObject)null;
    }

    // Loop through the children looking for a match
    Object child;
    Enumeration children = _children.elements();
    while (children.hasMoreElements()) {
      child = children.nextElement();
      if ((child instanceof DiagramObject)
          && ( (DiagramObject)child ).getLabel().equals(childLabel)) {
        return (DiagramObject)child;
      }
    }

    // If we've gotten here, there is no match
    return (DiagramObject)null;
  }

  /**
   * Creates a dialog box for the user to enter the process
   * information and adds the new process to the list.
   */
  public void addProcess() {
    ProcessPopup popup =
      new ProcessPopup(this, _frame, "Add Process",
                       _canvas, false);

    popup.createAddWindow(100, 150);
    popup.setVisible(true);
  }

  /**
   * Creates a dialog box for the user to enter the data set
   * information and adds the new data set to the list.
   */
  public void addDataSet() {
    DatasetPopup popup =
      new DatasetPopup(this, _frame, "Add Data Set",
                       _canvas, false);

    popup.createAddWindow(100, 150);
    popup.setVisible(true);
  }

  /**
   * Creates a dialog box for the user to enter the data set
   * information and adds the new data set to the list.
   */
  public void addTextBox() {
    TextBoxPopup popup =
      new TextBoxPopup(this, _frame, "Add Text Box",
                       _canvas, false);

    popup.createAddWindow(100, 150);
    popup.setVisible(true);
  }

  /**
   * Creates a dialog box for the user to enter the annotation
   * information and adds the new annotation to the list.
   */
  public void addAnnotation() {
    AnnotationPopup popup =
      new AnnotationPopup(this, _frame, "Add Annotation",
                          _canvas, false);

    popup.createAddWindow(100, 150);
    popup.setVisible(true);
  }


  /**
   * Adds a flow line object to the diagram.
   */
  public void addFlowLine() {
    FlowLineObject object =
      new FlowLineObject(this,
                         _canvas.getMouseListener(),
                         _canvas.getMouseMotionListener());

    _children.addElement(object);
  }

  /**
   * Adds a polyline annotation object to the diagram.
   */
  public void addPolyline() {
    PolylineObject object =
      new PolylineObject(this,
                         _canvas.getMouseListener(),
                         _canvas.getMouseMotionListener());

    _children.addElement(object);
  }

  /**
   * Creates a new diagram object and adds it to the list.
   */
  public void addDiagram() {
    DiagramPopup popup =
      new DiagramPopup(this, _frame, "Add Diagram",
                       _canvas, false);

    popup.createAddWindow(100, 150);
    popup.setVisible(true);
  }

  /**
   * Removes a child from the DiagramObject.
   *
   * @param child      child object to remove from diagram.
   *
   * @author Nancy Rehak
   */
  public void removeChild(SysViewObject child) {
    _children.removeElement(child);
  }

  /**
   * Removes all children from the DiagramObject.
   */
  public void removeAllChildren() {
    while (!_children.isEmpty())
    {
      SysViewObject object = (SysViewObject)_children.firstElement();

      if (object instanceof DiagramObject)
      {
        DiagramObject diagram = (DiagramObject)object;

        diagram.removeAllChildren();
        diagram.dispose();
      }

      _children.removeElement(object);
    }
  }

  /**
   * Gets an enumeration of the children of the diagram object.
   *
   * @return an Enumeration of the diagram object's children.
   */
  public Enumeration getChildren() {
    return _children.elements();
  }

  /**
   * Finds the child in the diagram which contains the given point.
   * If several children contain the point, returns the one whose
   * location is closest to the given point.
   *
   * @param pt        point used in the search.
   *
   * @return          the closest child which contains the given point,
   *                    or null if no child contains the point.
   */
  public SysViewObject findChild(Point pt) {
    Enumeration list_enum;
    boolean object_found = false;
    SysViewObject closest_obj = null;
    SysViewObject test_obj;
    int closest_distance = -1;

    // Loop through the list looking for the object

    list_enum = getChildren();

    while (list_enum.hasMoreElements())
    {
      test_obj = (SysViewObject)list_enum.nextElement();

      if (!test_obj.isInside(pt))
        continue;

      if (object_found)
      {
        if (test_obj.distance(pt) < closest_distance)
        {
          closest_obj = test_obj;
          closest_distance = test_obj.distance(pt);
        }
      }
      else
      {
        closest_obj = test_obj;
        closest_distance = test_obj.distance(pt);
        object_found = true;
      }
    }

    return(closest_obj);
  }

  /**
   * Looks through the diagram's children and returns the child
   * whose location is closest to the given point.
   *
   * @param pt      point used in the search
   *
   * @return        the closest child, or null if there are no
   *                  children in the list.
   */
  public SysViewObject findClosestChild(Point pt) {
    Enumeration list_enum;
    boolean object_found = false;
    SysViewObject closest_obj = null;
    SysViewObject test_obj;
    int closest_distance = -1;

    // Loop through the list looking for the object

    list_enum = getChildren();

    while (list_enum.hasMoreElements())
    {
      test_obj = (SysViewObject)list_enum.nextElement();

      if (object_found)
      {
        if (test_obj.distance(pt) < closest_distance)
        {
          closest_obj = test_obj;
          closest_distance = test_obj.distance(pt);
        }
      }
      else
      {
        closest_obj = test_obj;
        closest_distance = test_obj.distance(pt);
        object_found = true;
      }
    }

    return(closest_obj);
  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Updates the internal bounding box information based on the
   * object's current location and size.
   */
  private void updateBoundingBox() {
    _boundingBox.setBounds(_location.x - _imageWidth / 2,
                           _location.y - _imageHeight / 2,
                           _imageWidth, _imageHeight);
  }

  /**
   * Edit the object definition
   *
   */
  protected void editObj(JFrame frame) {
    // Create the appropriate popup
    DiagramPopup popup =
      new DiagramPopup(this,
                       frame,
                       "Edit Diagram",
                       getCanvas(),
                       true);

    popup.createEditWindow(100, 150);
    popup.setDataFields();
    popup.setVisible(true);
  }

  /**
   * Sets the image to display, its width, and its height based on this
   * object's status. Then updates the image's bounding box.
   */
  public void updateImage() {
    switch (getStatus()) {
      case SysViewStatus.STATUS_OK :
        _image = _imageOk;
        _imageWidth = _imageOk.getWidth(_canvas);
        _imageHeight = _imageOk.getHeight(_canvas);
        break;

      case SysViewStatus.STATUS_IMPAIRED :
        _image = _imageImpaired;
        _imageWidth = _imageImpaired.getWidth(_canvas);
        _imageHeight = _imageImpaired.getHeight(_canvas);
        break;

      case SysViewStatus.STATUS_DISABLED :
        _image = _imageDisabled;
        _imageWidth = _imageDisabled.getWidth(_canvas);
        _imageHeight = _imageDisabled.getHeight(_canvas);
        break;

      case SysViewStatus.STATUS_DOWN :
      default:
        _image = _imageDown;
        _imageWidth = _imageDown.getWidth(_canvas);
        _imageHeight = _imageDown.getHeight(_canvas);
        break;
    }

    // update the bounding box to reflect the new image
    updateBoundingBox();
  }

  //  /**
  //   * Gets a unique list of Process hosts for all of the process children of
  //   * this diagram. Hosts of disabled processes are not included.
  //   *
  //   * @return a Vector of the String names of the enabled process host(s), where
  //   *                  the host may have a colon seperated list of relay hosts
  //   */
  //  protected Vector getProcessHosts() {
  //    Vector hosts = new Vector();
  //    String host = "";
  //    Enumeration childList = _children.elements();
  //
  //    while (childList.hasMoreElements())
  //    {
  //      Object obj = childList.nextElement();
  //      if (obj instanceof ProcessObject) {
  //        ProcessObject process = (ProcessObject)obj;
  //        if (process.isEnabled()) {
  //          host = process.getHost();
  //
  //          if (!hosts.contains(host)) {
  //            hosts.addElement(host);
  //          }
  //        }
  //      }
  //    }
  //
  //    return hosts;
  //  }
  //
  //  /**
  //   * Gets a unique list of Dataset hosts for all of the dataset children of
  //   * this diagram. Host names of disabled datasets are not included.
  //   *
  //   * @return a Vector of the String names of the enabled dataset host(s), where
  //   *                  the host may have a colon seperated list of relay hosts
  //   */
  //  protected Vector getDatasetHosts() {
  //    Vector hosts = new Vector();
  //    String host = "";
  //    hosts.removeAllElements();
  //
  //    Enumeration childList = _children.elements();
  //
  //    while (childList.hasMoreElements())
  //    {
  //      Object obj = childList.nextElement();
  //      if (obj instanceof DatasetObject) {
  //        DatasetObject dataset = (DatasetObject)obj;
  //        if (dataset.isEnabled()) {
  //          host = dataset.getHost();
  //
  //          if (!hosts.contains(host)) {
  //            hosts.addElement(host);
  //          }
  //        }
  //      }
  //    }
  //
  //    return hosts;
  //  }

  /**
   * Returns the current dimensions of the canvas.  The returned
   * size will never be less than 300 by 300.
   *
   * @return      the current canvas dimensions.
   */
  public Dimension getDimensions() {
    Dimension dim = new Dimension(300, 300);

    Enumeration child_enum = _children.elements();

    while (child_enum.hasMoreElements())
    {
      SysViewObject object = (SysViewObject)child_enum.nextElement();

      Rectangle obj_box = object.getBoundingBox();

      if (dim.width < (obj_box.x + obj_box.width))
        dim.width = obj_box.x + obj_box.width;

      if (dim.height < (obj_box.y + obj_box.height))
        dim.height = obj_box.y + obj_box.height;
    }

    return(dim);
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Sets the edit state of the diagram.
   *
   * @param  state    new edit state for the diagram.
   */
  public void setEditState(boolean state) {

    super.setEditState(state);

    // Update the edit state for the diagram
    Enumeration list_enum = _children.elements();

    while (list_enum.hasMoreElements()) {
      SysViewObject object = (SysViewObject)list_enum.nextElement();
      object.setEditState(state);
    }

    // Update the grid state for the canvas
    if (_canvas != null) {
      if (_editable && _gridOn) {
        _canvas.setGridState(true);
      } else {
        _canvas.setGridState(false);
      }
    }
  }

  /**
   * Sets the grid state of the diagram.  Note that the grid will
   * only be displayed if the current grid state is true AND the
   * current edit state is true.
   *
   * @param  state    new grid state for the diagram.
   */
  public void setGridState(boolean state) {
    // Set the field indicating the current grid state

    _gridOn = state;

    // Update the grid state for the canvas

    if (_canvas != null)
    {
      if (_editable && _gridOn)
        _canvas.setGridState(true);
      else
        _canvas.setGridState(false);
    }
  }

  /**
   * Set the label using input from the user.
   */
  public void setLabel() {
    String label = JOptionPane.showInputDialog
      (_frame, "Enter instance name: ");
    if (label != null && !label.trim().equals("")) {
      setLabel(label);
    }
  }

  /**
   * Set the label to the given value.
   *
   * @param label    new label value.
   */
  public void setLabel(String label) {
    _label = label;
  }

  /**
   * Gets the full frame title, expressed as a colon-seperated list of frame
   * labels such as: "Main Frame:SubFrame 1:SubFrame 2"
   *
   * @return  a String representing the full frame title
   */
  public String getFrameTitle() {
    String title = new String();
    if (_parent != null && _parent instanceof DiagramObject) {
      title = ((DiagramObject) _parent).getFrameTitle() + " : ";
    } else {
      title = "SysView Version " + SysViewDiagram.getVersion() + "          ";
    }
    return title + _label;
  }

  /**
   * Returns a psuedo-unique name for this dataset. The name is comprised of a
   * list of the arrow-separated names of all parent diagrams, followed by the
   * name of the data host and the dataset's data directory, separated by a
   * colon.
   *
   * @return the unique name of this dataset
   */
  public String getUniqueName() {
    // build up a vector of parent diagram names by walking up the tree
    Vector parentDiagrams = new Vector();
    DiagramObject parent = getParent();
    while (parent != null) {
      parentDiagrams.insertElementAt(parent.getLabel(), 0);
      parent = parent.getParent();
    }

    // create the full name using the parents' names, host, and directory
    String fullName = "";
    Enumeration parent_enum = parentDiagrams.elements();
    while (parent_enum.hasMoreElements()) {
      fullName = fullName + (String)(parent_enum.nextElement()) + ".";
    }

    return fullName + getLabel();
  }

  /**
   * Set the object's location.
   *
   * @param pt        the object's new location.
   */
  public void setLocation(Point pt) {
    super.setLocation(pt);

    updateBoundingBox();
  }

  /**
   * Set the object's X location.
   *
   * @param x_loc      the new X location of the sub-diagram
   */
  public void setXLocation(int x_loc) {
    super.setXLocation(x_loc);

    updateBoundingBox();
  }

  /**
   * Set the object's Y location.
   *
   * @param y_loc      the new Y location of the sub-diagram
   */
  public void setYLocation(int y_loc) {
    super.setYLocation(y_loc);

    updateBoundingBox();
  }

  /**
   * Set the diagram window's location
   *
   * @param x       new diagram window X location
   * @param y       new diagram window Y location
   */
  public void setWindowLocation(int x, int y) {
    if (_frame != null) {
      _frame.setLocation(x, y);
    }
  }

  /**
   * Set the diagram window's width
   *
   * @param width       new diagram window width.
   */
  public void setWindowWidth(int width) {
    if (_frame != null) {
      _frame.setWidth(width);
    }
  }

  /**
   * Gets the diagram window's X location
   *
   * @return  an integer window X
   */
  public int getWindowX() {
    if (_frame == null) {
      return 0;
    }
    return _frame.getX();
  }

  /**
   * Gets the diagram window's Y location
   *
   * @return  an integer window Y
   */
  public int getWindowY() {
    if (_frame == null) {
      return 0;
    }
    return _frame.getY();
  }

  /**
   * Gets the diagram window's width
   *
   * @return  an integer window width.
   */
  public int getWindowWidth() {
    if (_frame == null) {
      return 0;
    }
    return _frame.getWidth();
  }

  /**
   * Set the diagram window's height
   *
   * @param height       new diagram window height.
   */
  public void setWindowHeight(int height) {
    if (_frame != null) {
      _frame.setHeight(height);
    }
  }
    
  /**
   * Gets the diagram window's height
   *
   * @return  an integer window height
   */
  public int getWindowHeight() {
    if (_frame == null) {
      return 0;
    }
    return _frame.getHeight();
  }

  /**
   * Set the running mode of this diagram and all sub-diagrams.
   *
   * @param mode   new diagram running mode.
   *
   * @see edu.ucar.rap.sysview.SysViewDiagram#RUN_MODE
   * @see edu.ucar.rap.sysview.SysViewDiagram#EDIT_MODE
   */
  public void setMode(int mode) {

    // Set the edit state
    switch (mode) {
      case SysViewDiagram.RUN_MODE:
        setEditState(false);
        break;

      case SysViewDiagram.EDIT_MODE:
        setEditState(true);
        break;

      default:
        _logger.warning( "DiagramObject.setMode: reached default - unknown mode" );
    }

    // Update the frame menus
    _frame.setMenuMode(mode);

    // Set the mode of all sub-diagrams
    Enumeration child_enum = _children.elements();

    while (child_enum.hasMoreElements()) {
      SysViewObject object = (SysViewObject)child_enum.nextElement();
      if (object instanceof DiagramObject)
        ((DiagramObject)object).setMode(mode);
    }
  }

  /**
   * Sets all of the Diagram's children's query hosts to the user input host.
   */
  public void setHosts() {

    // Create a dialog and get the user input
    String host = JOptionPane.showInputDialog
      (_frame,
       "Enter query host name to use for all objects in this diagram: ");
    
    // If the user input is non-null, set the hosts
    if (host != null && !host.trim().equals("")) {

      // Loop over all children of this diagram
      Enumeration children = getChildren();
      SysViewObject obj;
      while (children.hasMoreElements()) {
        obj = (SysViewObject)children.nextElement();
        // Set the process host
        if (obj instanceof ProcessObject) {
          ((ProcessObject)obj).setHost(host);
        }
        // Set the Dataset host
        else if (obj instanceof DatasetObject) {
          ((DatasetObject)obj).setHost(host);
        }
      }
    }
  }

  /////////////////////////////
  // Status accessor methods //
  /////////////////////////////

  /**
   * Updates the status of this Diagram based on the status of all of its
   * children. The DiagramStatus implementation of this method recursively
   * descends the tree and updates all of the children.
   */
  public void updateStatus() {
    ((DiagramStatus)_status).queryStatus();
  }

  /**
   * Sets all cursors to the given state.
   *
   * @param  cursor  an integer cursor type to set on all diagrams and frames
   */
  public void setAllCursors(int cursor) {
    getTopDiagram().setChildCursors(cursor);
  }

  /**
   * Sets all child cursors to the given state.
   *
   * @param  cursor  an integer cursor type to set on all children
   */
  public void setChildCursors(int cursor) {
    getCanvas().setCursor(new Cursor(cursor));
    getFrame().setCursor(new Cursor(cursor));
    Enumeration child_enum = getChildren();
    while (child_enum.hasMoreElements()) {
      SysViewObject object = (SysViewObject)child_enum.nextElement();
      if (object instanceof DiagramObject) {
        DiagramObject diagram = (DiagramObject)object;
        diagram.setChildCursors(cursor);
      }
    }

  }

  /**
   * Get the diagram object's canvas.
   *
   * @return the diagram object's canvas.
   */
  public SysViewCanvas getCanvas() {
    return _canvas;
  }


  /**
   * Get the top level diagram.
   *
   * @return        the top level Diagram.
   */
  public DiagramObject getTopDiagram() {
    if (_parent == null) {
      return this;
    } else {
      return _parent.getTopDiagram();
    }
  }

  /**
   * Get the diagram label.
   *
   * @return the diagram label.
   */
  public String getLabel() {
    return _label;
  }

  /**
   * Sets the last query time display in the diagram's frame.
   *
   * @param  text  a String containing the label and query time to display
   * @param  font  the Font with which to display the string
   */
  public void setLastQueryTime(Date time) {
    if (_displayLastQueryTime) {
      _frame.setLastQueryTime(time);
    }
  }

  /**
   * Method to invoke my Base Frame 'setVisible(true)'
   */
  public void show() {
    if (_frame != null)
      _frame.display();
  }

  /**
   * Gets the current frame for this diagram
   */
  public SysViewFrame getFrame() {
    return _frame;
  }
}





