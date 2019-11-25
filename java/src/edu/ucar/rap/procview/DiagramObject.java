// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Point;
import java.awt.PopupMenu;
import java.awt.Rectangle;
import java.awt.Toolkit;

import java.awt.event.MouseEvent;

import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.io.OutputStream;
import java.io.PrintWriter;

import java.util.Enumeration;
import java.util.Vector;

import edu.ucar.rap.graphics.GenericComponent;
import edu.ucar.rap.graphics.GetStringDialog;
import edu.ucar.rap.graphics.ImageUtilities;


/********************************************************************
 * Class representing diagram composite objects in the Procview diagram.
 *
 * @author Nancy Rehak
 */

public class DiagramObject extends ProcviewObject
{
  /////////////////////////////
  // Object rendering values //
  /////////////////////////////

  /**
   * Base frame for rendering diagram.
   */

  private ProcviewFrame _frame;
  
  /**
   * Canvas for rendering diagram.
   */

  private ProcviewCanvas _canvas;
  
  /**
   * Information for the current icon.  The current icon depends on
   * the current status for the diagram.
   */

  private int _imageWidth;
  private int _imageHeight;
  
  private Image _image;
  
  /**
   * Information for the status okay icon.
   */

  private int _imageOkayWidth = 0;
  private int _imageOkayHeight = 0;
  
  private Image _imageOkay = null;
  
  private String _imageOkayFilename = "";
  
  /**
   * Information for the status impaired icon.
   */

  private int _imageImpairedWidth = 0;
  private int _imageImpairedHeight = 0;
  
  private Image _imageImpaired = null;
  
  private String _imageImpairedFilename = "";
  
  /**
   * Information for the status down icon.
   */

  private int _imageDownWidth = 0;
  private int _imageDownHeight = 0;
  
  private Image _imageDown = null;
  
  private String _imageDownFilename = "";
  
  /**
   * Current window dimensions.
   */

  private int _windowWidth;
  private int _windowHeight;
  
  /**
   * Diagram label.  This is the name that appears in the frame
   * title and is used on the icon.
   */

  private String _label;

  /**
   * Font to be used for rendering the diagram label.
   */

  private Font _labelFont =
    Font.getFont("rap.procview.diagram_label_font",
		 new Font("Dialog", Font.PLAIN, 12));

  /**
   * Color to be used for rendering the label.
   */

  private Color _labelColor =
    Color.getColor("rap.procview.diagram_label_color", Color.black);

  /**
   * Last position for graphical object during drag.
   */

  private Point _lastPoint;
  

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
   * Default : true
   */

  private boolean _displayLastQueryTime;

  /**
   * X coordinate of location for drawing query time string.
   */

  private int _lastQueryTimeX =
           Integer.getInteger("rap.procview.last_query_time_x", 10).intValue();
  
  /**
   * Y coordinate of location for drawing query time string.
   */

  private int _lastQueryTimeY =
           Integer.getInteger("rap.procview.last_query_time_y", 20).intValue();
  
  /**
   * Font to use for rendering the latest query time string.
   */

  private Font _lastQueryTimeFont =
           Font.getFont("rap.procview.last_query_time_font");
  

  //////////////////
  // Constructors //
  //////////////////

  /**********************************
   * "Null" constructor.  This creates a DiagramObject object with
   * the default values.
   *
   * @param parent     the parent diagram for this object.
   */

  public DiagramObject(ProcviewObject parent)
  {
    this(parent, 0, 0,
	 Integer.getInteger("rap.procview.window_width", 300).intValue(),
	 Integer.getInteger("rap.procview.window_height", 300).intValue(),
	 (String)null, (String)null, (String)null, PRIORITY_HIGH,
	 "Procview");
  }  // end of DiagramObject()


  /**********************************
   * Constructor which creates the diagram object at the given
   * location.
   *
   * @param parent      the parent diagram for this object.
   * @param location    location for the diagram object.
   */

  public DiagramObject(ProcviewObject parent, Point location)
  {
    this(parent, location.x, location.y,
	 Integer.getInteger("rap.procview.window_width", 300).intValue(),
	 Integer.getInteger("rap.procview.window_height", 300).intValue(),
	 (String)null, (String)null, (String)null, PRIORITY_HIGH,
	 "Procview");
  }


  /**********************************
   * Constructor which creates the diagram object at the given
   * location.
   *
   * @param parent         the parent diagram for this object.
   * @param location_x     X coordinate of location for the diagram object.
   * @param location_y     Y coordinate of location for the diagram object.
   * @param window_width   window width for diagram window.
   * @param window_height  window height for diagram window.
   * @param okay_image     file name for okay image GIF.
   * @param impaired_image file name for impaired image GIF.
   * @param down_image     file name for down image GIF.
   * @param priority       the diagram's priority.
   * @param label          the diagram's label string.
   */

  public DiagramObject(ProcviewObject parent,
		       int location_x, int location_y,
		       int window_width, int window_height,
		       String okay_image, String impaired_image,
		       String down_image, int priority,
		       String label)
  {
    super(parent, location_x, location_y);

    // Set the diagram's priority

    try
    {
      setPriority(priority);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    
    // Create the base frame

    if (parent == null)
      _frame = new ProcviewBaseFrame(_label, this, true);
    else
      _frame = new ProcviewChildFrame(_label, this, true);
    
    setWindowWidth(window_width);
    setWindowHeight(window_height);
    
    _frame.setLocation(Integer.getInteger("rap.procview.window_x_loc",
					  0).intValue(),
		       Integer.getInteger("rap.procview.window_y_loc",
					  10).intValue());
    _frame.show();

    // Save the canvas reference
      
    _canvas = _frame.getCanvas();

    if (_editable && _gridOn)
      _canvas.setGridState(true);
    else
      _canvas.setGridState(false);

    // Create the popup menu.  This could not be done in the generic
    // ProcviewObject creation because the canvas is null at that point.

    createPopup();
    
    // Set the diagram's label string

    setLabel(label);
    
    // Create the images for the object

    setOkayImage(okay_image);
    setImpairedImage(impaired_image);
    setDownImage(down_image);
    
    // Update the object's bounding box

    updateBoundingBox();

    // initialize _displayLastQueryTime  

    setDisplayLastQueryTime();
    
    // Make sure a font was specified for the last query time

    if (_lastQueryTimeFont == null)
      _lastQueryTimeFont = new Font("Helvetica", Font.BOLD, 12);

  }


  /**********************************
   * Creates a DiagramObject from a String read from an input file.  The
   * String must be of the form:
   *     <X loc>,<Y loc>,<window width>,<window height>,<okay gif>,<impaired gif>,<down gif>,<priority>,<label>
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */

  public DiagramObject(ProcviewObject parent, String file_line)
  {
    this(parent);

    // Note that we aren't using a StringTokenizer to pull apart
    // the file_line.  This is done because the diagram label, which
    // comes at the end of the diagram begin line, may contain the
    // separator, a comma, and we don't want to lose the text after
    // any comma in the label.  Since we have to figure out where the
    // label begins on the line anyway, we might as well parse the
    // line while we do this.

    int comma_loc;
    String token_string;
    
    // Pull off the X location

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setXLocation(Integer.parseInt(token_string));
    file_line = file_line.substring(comma_loc + 1);
    
    // Pull off the Y location

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setYLocation(Integer.parseInt(token_string));
    file_line = file_line.substring(comma_loc + 1);
    
    // Pull off the window width

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setWindowWidth(Integer.parseInt(token_string));
    file_line = file_line.substring(comma_loc + 1);
    
    // Pull off the window height

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setWindowHeight(Integer.parseInt(token_string));
    file_line = file_line.substring(comma_loc + 1);
    
    // Pull off the okay image

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setOkayImage(token_string);
    file_line = file_line.substring(comma_loc + 1);
    
    // Pull off the impaired image

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setImpairedImage(token_string);
    file_line = file_line.substring(comma_loc + 1);

    // Pull off the down image

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    setDownImage(token_string);
    file_line = file_line.substring(comma_loc + 1);
    
    // Pull off the priority

    comma_loc = file_line.indexOf(',');
    token_string = file_line.substring(0, comma_loc);
    try
    {
      setPriority(token_string);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    file_line = file_line.substring(comma_loc + 1);
    
    // The rest of the line is the label

    setLabel(file_line);
    
    // Now update the bounding box

    updateBoundingBox();
  }


  /////////////////
  // Destructors //
  /////////////////

  /***********************
   * Disposes of the system resources used by the object.  This object
   * should not be used after this is called.
   */

  public void dispose()
  {
    _frame.dispose();
  }
  

  /////////////////////
  // Drawing methods //
  /////////////////////

  /***********************
   * Draws the diagram object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */

  public void draw(Graphics g)
  {
    // Draw the image

    if (_image != null)
      g.drawImage(_image, _location.x - (_imageWidth / 2),
		  _location.y - (_imageHeight / 2),
		  _frame);

    // Draw the label

    g.setFont(_labelFont);
    g.setColor(_labelColor);
    
    FontMetrics label_metrics = g.getFontMetrics();
    
    g.drawString(_label,
		 _location.x -
		   (label_metrics.stringWidth(_label) / 2),
		 _location.y + (_imageHeight / 2) + label_metrics.getHeight());
    
  }
  

  /**************************
   * Draws the outline of the object on the given Graphics at the object's
   * current location.
   *
   * @param g       Graphics object to use for drawing.
   */

  public void drawOutline(Graphics g)
  {
    drawOutline(g, _location);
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
    if (_image != null)
      g.drawRect(pt.x - (_imageWidth / 2),
		 pt.y - (_imageHeight / 2),
		 _imageWidth, _imageHeight);
  }
  

  /**************************
   * Draws the children of the diagram in the given canvas.
   *
   * @param g       Graphics object to use for drawing.
   */

  public void drawChildren(Graphics g)
  {
    // Draw the children

    Enumeration list_enum = _children.elements();

    while (list_enum.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)list_enum.nextElement();

      object.draw(g);
    }  // endwhile

    // Display the query time

    if (_displayLastQueryTime)
    {
      String time_string = "Last query time: " +
	ProcviewDiagram.getInstance().getLastQueryTime();

      g.setFont(_lastQueryTimeFont);
      FontMetrics query_time_metrics = g.getFontMetrics();
    
      int string_width = query_time_metrics.stringWidth(time_string);
      int string_height = query_time_metrics.getHeight();
      int string_descent = query_time_metrics.getDescent();
      
      g.clearRect(_lastQueryTimeX, _lastQueryTimeY - string_height,
		  string_width, string_height + string_descent);
    
      g.setColor(Color.black);
      g.drawString(time_string, _lastQueryTimeX, _lastQueryTimeY);
    }
    
  }
  

  /****************************
   * Repaints this diagram and all sub-diagrams of this diagram.
   *
   * @param clear_flag     flag indicating if the diagram canvases
   *                         should be cleared before repainting.
   */

  public void repaintAll(boolean clear_flag)
  {
    // Repaint this diagram

    if (_parent != null)
      _parent.repaint(clear_flag);
    
    // Repaint all sub-diagrams

    Enumeration enumer = _children.elements();
    
    while (enumer.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)enumer.nextElement();
      
      if (object instanceof DiagramObject)
      {
	DiagramObject diagram = (DiagramObject)object;
	
	diagram.repaintAll(clear_flag);
      }
      
    }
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
      if (event.getClickCount() >= 2)
	_frame.show();
      else
	handlePopup(event);
      break;
      
    case MouseEvent.MOUSE_RELEASED :
      if (_editable)
      {
	setLocation(event.getPoint());
	if (_parent != null)
	  _parent.repaint(true);
      }

      handlePopup(event);
      break;
      
    case MouseEvent.MOUSE_DRAGGED :
      if (_editable)
      {
	Graphics graphics = _parent.getCanvas().getGraphics();
      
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
  // Loading methods //
  /////////////////////

  /**********************************
   * Loads the list from the given file.
   *
   * @param file_name        the name of the file to load the data from.
   *
   * @exception IOException
   *                         if any I/O errors are encountered while
   *                           reading from the file.
   */

  public void loadFromFile(String file_name) throws IOException
  {
    FileReader input_file_reader = null;

    // Clear out any objects currently in the list

    removeAllChildren();
    
    // Now load the new file

    try
    {
      // Open the input file

      input_file_reader = new FileReader(file_name);

      // Read each of the lines in the file

      LineNumberReader buffered_reader =
	new LineNumberReader(input_file_reader);

      loadFromFile(buffered_reader);
      
    }
    finally
    {
      // Close the input file

      if (input_file_reader != null)
        input_file_reader.close();
    }

  }  // end of loadFromFile()


  /**********************************
   * Loads the list from the given file.
   *
   * @param reader        the LineNumberReader object from which to read
   *                        the diagram.
   *
   * @exception IOException
   *                         if any I/O errors are encountered while
   *                           reading from the file.
   */

  public void loadFromFile(LineNumberReader reader) throws IOException
  {
    // Read each of the lines in the file

    String input_line;

    while ((input_line = reader.readLine()) != null &&
	   !input_line.startsWith(ProcviewObject.FILE_DIAGRAM_END_STRING))
    {
      // Skip blank lines

      input_line = input_line.trim();

      if (input_line.length() == 0)
	continue;

      // Skip comment lines

      if (input_line.charAt(0) == '#')
	continue;

      // Determine which type of object the line represents

      String obj_info;

      if (input_line.startsWith(ProcviewObject.FILE_INSTANCE_STRING))
      {
	String label =
	  input_line.substring(ProcviewObject.FILE_INSTANCE_STRING.length());
	label = label.trim();
	setLabel(label);
      }
      else if (input_line.startsWith(ProcviewObject.FILE_PROCESS_STRING))
      {
	obj_info =
	  input_line.substring(ProcviewObject.FILE_PROCESS_STRING.length());
	obj_info = obj_info.trim();

	ProcessObject process = new ProcessObject(this, obj_info);
	addChild(process);
      }
      else if (input_line.startsWith(ProcviewObject.FILE_SERVER_STRING))
      {
	obj_info =
	  input_line.substring(ProcviewObject.FILE_SERVER_STRING.length());
	obj_info = obj_info.trim();

	ServerObject server = new ServerObject(this, obj_info);
	addChild(server);
      }
      else if (input_line.startsWith(ProcviewObject.FILE_FLOW_LINE_STRING))
      {
	obj_info =
	  input_line.substring(ProcviewObject.FILE_FLOW_LINE_STRING.length());
	obj_info = obj_info.trim();

	FlowLineObject flow_line = new FlowLineObject(this, obj_info);
	addChild(flow_line);
      }
      else if (input_line.startsWith(ProcviewObject.FILE_ANNOTATION_STRING))
      {
	obj_info =
	  input_line.substring(ProcviewObject.FILE_ANNOTATION_STRING.length());
	obj_info = obj_info.trim();

	AnnotationObject annot = new AnnotationObject(this, obj_info);
	addChild(annot);
      }
      else if (input_line.startsWith(ProcviewObject.FILE_POLYLINE_STRING))
      {
	obj_info =
	  input_line.substring(ProcviewObject.FILE_POLYLINE_STRING.length());
	obj_info = obj_info.trim();

	PolylineObject polyline = new PolylineObject(this, obj_info);
	addChild(polyline);
      }
      else if (input_line.startsWith(ProcviewObject.FILE_DIAGRAM_BEGIN_STRING))
      {
	obj_info =
	  input_line.substring(ProcviewObject.FILE_DIAGRAM_BEGIN_STRING.length());
	obj_info = obj_info.trim();
	  
	DiagramObject diagram = new DiagramObject(this, obj_info);
	diagram.loadFromFile(reader);
	addChild(diagram);
      }
      else
      {
	System.out.println("Invalid object type found in file on line " +
			   reader.getLineNumber() + ": " + input_line);
	continue;
      }
    }

    // Repaint the canvas

    if (_parent != null)
      _parent.repaint(false);
    
  }  // end of loadFromFile()


  //////////////////////
  // Printing methods //
  //////////////////////

  /********************************
   * Returns a string representation of the DiagramObject object.  This
   * is the string which must be written to the file representing the
   * Procview diagram.
   *
   * @return       string representation of object.
   */

  public String toString()
  {
    Dimension window_size = _frame.getSize();
    
    String string = "";
    
    if (_parent == null)
      string = "#";
    else
    {
      try
      {
	string = ProcviewObject.FILE_DIAGRAM_BEGIN_STRING + " " +
	  _location.x + "," + _location.y + "," +
	  window_size.width + "," + window_size.height + "," +
	  _imageOkayFilename + "," + _imageImpairedFilename + "," +
	  _imageDownFilename + "," + priorityToString(_priority) + "," +
	  _label;
      }
      catch (InvalidPriorityException e)
      {
	e.printStackTrace();
	System.exit(0);
      }
    }
    
    Enumeration list_enum = _children.elements();
    
    while (list_enum.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)list_enum.nextElement();
      
      string += "\n" + object.toString();
    }
    
    if (_parent != null)
      string += "\n" + ProcviewObject.FILE_DIAGRAM_END_STRING;
    
    return string;
  }
  

  /**************************
   * Dumps the current list state to the indicated output file.
   *
   * @param file_name    name of file to dump the list to.
   *
   * @exception IOException
   *                     if any I/O errors occur while writing the output
   *                       file.
   */

  public void dumpToFile(String file_name) throws IOException
  {
    OutputStream output_file = null;

    try
    {
      // Open the output file

      output_file = new FileOutputStream(file_name);
      PrintWriter writer = new PrintWriter(output_file);

      // Print out the file header

      writer.println("#");
      writer.println("# Procview diagram file");
      writer.println("#");
      writer.println("# This file describes the objects appearing in the " +
                        "Procview or ProcviewEdit diagram area.");
      writer.println("# Currently there are two types of objects: server " +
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
      writer.println("# Server objects are specified as follows:");
      writer.println("#   " + ProcviewObject.FILE_SERVER_STRING +
                     " <server type>,<server subtype>,<server instance>," +
                     "<process name>,<process instance>,<process host>," +
                     "<location x>,<location y>,<priority>");
      writer.println("#");
      writer.println("# Process objects are specified as follows:");
      writer.println("#   " + ProcviewObject.FILE_PROCESS_STRING +
                     " <process name>,<process instance>,<host>," +
                     "<location x>,<location y>,<priority>");
      writer.println("#");
      writer.println("# Annotations are specified as follows:");
      writer.println("#   " + ProcviewObject.FILE_ANNOTATION_STRING +
                     " <location x>,<location y>," +
		     "<color string>,<font string>,<annotation text>");
      writer.println("#");
      writer.println("# Flow lines are specified as follows:");
      writer.println("#   " + ProcviewObject.FILE_FLOW_LINE_STRING +
                     " <vertex1 x> <vertex1 y>,<vertex2 x> <vertex2 y>,...");
      writer.println("#");
      writer.println("# Polyline annotations are specified as follows:");
      writer.println("#   " + ProcviewObject.FILE_POLYLINE_STRING +
                     " <vertex1 x> <vertex1 y>,<vertex2 x> <vertex2 y>,...");
      writer.println("#");
      writer.println("# Sub-diagrams are specified as follows:");
      writer.println("#   " + ProcviewObject.FILE_DIAGRAM_BEGIN_STRING +
		     " <location x>,<location y>," +
		     "<window width>,<window height>," +
		     "<okay gif>,<impaired gif>,<down gif>," +
		     "<priority>,<label>");
      writer.println("#       <objects within the subdiagram>");
      writer.println("#   " + ProcviewObject.FILE_DIAGRAM_END_STRING);
      writer.println("#");
      
      // Print out the instance name

      writer.println(FILE_INSTANCE_STRING + " " + _label);

      // Print out the diagram

      writer.println(this);
      writer.flush();
    }
    finally
    {
      // Close the output file

      if (output_file != null)
        output_file.close();

    }

  }  // end of dumpToFile()


  ////////////////////////////////
  // Child manipulation methods //
  ////////////////////////////////

  /*******************************
   * Adds a child to the DiagramObject.
   *
   * @param child      child object to add to diagram.
   *
   * @author Nancy Rehak
   */

  public void addChild(ProcviewObject child)
  {
    _children.addElement(child);
  }
  

  /**********************************
   * Adds a child to the diagram.
   *
   * @param object_type   type of object to add, e.g.
   *                        ProcviewObject.PROCESS_OBJECT.
   */

  public void addChild(int object_type)
  {
    switch (object_type)
    {
    case ProcviewObject.PROCESS_OBJECT :
      addProcess();
      break;
      
    case ProcviewObject.SERVER_OBJECT :
      addServer();
      break;
      
    case ProcviewObject.ANNOTATION_OBJECT :
      addAnnotation();
      break;
      
    case ProcviewObject.FLOW_LINE_OBJECT :
      addFlowLine();
      break;
      
    case ProcviewObject.POLYLINE_OBJECT :
      addPolyline();
      break;
      
    case ProcviewObject.DIAGRAM_OBJECT :
      addDiagram();
      break;
      
    }  // endswitch - object_type
  }


  /**********************************
   * Creates a dialog box for the user to enter the process
   * information and adds the new process to the list.
   */

  public void addProcess()
  {
    Graphics graphics = _canvas.getGraphics();
    
    AddProcessPopup popup =
      new AddProcessPopup(this, _frame, "Add Process",
			  _canvas, graphics, false);

    popup.createWindow(100, 150);
    popup.show();
  }


  /**********************************
   * Creates a dialog box for the user to enter the server
   * information and adds the new server to the list.
   */

  public void addServer()
  {
    Graphics graphics = _canvas.getGraphics();
    
    AddServerPopup popup =
      new AddServerPopup(this, _frame, "Add Server",
			 _canvas, graphics, false);

    popup.createWindow(100, 150);
    popup.show();
  }


  /**********************************
   * Creates a dialog box for the user to enter the annotation
   * information and adds the new annotation to the list.
   */

  public void addAnnotation()
  {
    Graphics graphics = _canvas.getGraphics();
    
    AddAnnotationPopup popup =
      new AddAnnotationPopup(this, _frame, "Add Annotation",
			     _canvas, graphics, false);

    popup.createWindow(50, 10);
    popup.show();
  }


  /**********************************
   * Adds a flow line object to the diagram.
   */

  public void addFlowLine()
  {
    FlowLineObject object =
      new FlowLineObject(this,
			 _canvas.getMouseListener(),
			 _canvas.getMouseMotionListener());
    
    _children.addElement(object);
  }


  /**********************************
   * Adds a polyline annotation object to the diagram.
   */

  public void addPolyline()
  {
    PolylineObject object =
      new PolylineObject(this,
			 _canvas.getMouseListener(),
			 _canvas.getMouseMotionListener());
    
    _children.addElement(object);
  }


  /**********************************
   * Creates a new diagram object and adds it to the list.
   */

  public void addDiagram()
  {
    Graphics graphics = _canvas.getGraphics();
    
    AddDiagramPopup popup =
      new AddDiagramPopup(this, _frame, "Add Diagram",
			  _canvas, graphics, false);
    
    popup.createWindow(100, 150);
    popup.show();
  }


  /*******************************
   * Removes a child from the DiagramObject.
   *
   * @param child      child object to remove from diagram.
   *
   * @author Nancy Rehak
   */

  public void removeChild(ProcviewObject child)
  {
    _children.removeElement(child);
  }
  

  /*******************************
   * Removes all child from the DiagramObject.
   *
   * @author Nancy Rehak
   */

  public void removeAllChildren()
  {
    Enumeration enumer = _children.elements();
    
    while (enumer.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)enumer.nextElement();
      
      if (object instanceof DiagramObject)
      {
	DiagramObject diagram = (DiagramObject)object;
	
	diagram.removeAllChildren();
	diagram.dispose();
      }

      _children.removeElement(object);
    }
  }
  

  /*******************************
   * Gets an enumeration of the children of the diagram object.
   *
   * @return an Enumeration of the diagram object's children.
   *
   * @author Nancy Rehak
   */

  public Enumeration getChildren()
  {
    return _children.elements();
  }
  

  /********************************
   * Finds the child in the diagram which contains the given point.
   * If several children contain the point, returns the one whose
   * location is closest to the given point.
   *
   * @param pt        point used in the search.
   *
   * @return          the closest child which contains the given point,
   *                    or null if no child contains the point.
   */

  public ProcviewObject findChild(Point pt)
  {
    Enumeration list_enum;
    boolean object_found = false;
    ProcviewObject closest_obj = null;
    ProcviewObject test_obj;
    int closest_distance = -1;

    // Loop through the list looking for the object

    list_enum = _children.elements();

    while (list_enum.hasMoreElements())
    {
      test_obj = (ProcviewObject)list_enum.nextElement();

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
    }  // endwhile

    return(closest_obj);

  }  // end of findChild()


  /*******************************
   * Looks through the diagram's children and returns the child
   * whose location is closest to the given point.
   *
   * @param pt      point used in the search
   *
   * @return        the closest child, or null if there are no
   *                  children in the list.
   */

  public ProcviewObject findClosestChild(Point pt)
  {
    Enumeration list_enum;
    boolean object_found = false;
    ProcviewObject closest_obj = null;
    ProcviewObject test_obj;
    int closest_distance = -1;

    // Loop through the list looking for the object

    list_enum = _children.elements();

    while (list_enum.hasMoreElements())
    {
      test_obj = (ProcviewObject)list_enum.nextElement();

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
    }  // endwhile

    return(closest_obj);

  }  // end of findClosestChild()


  /////////////////////
  // Utility methods //
  /////////////////////

  /****************************
   * Updates the internal bounding box information based on the
   * object's current location and size.
   */

  private void updateBoundingBox()
  {
    _boundingBox.setBounds(_location.x - _imageWidth / 2,
                           _location.y - _imageHeight / 2,
                           _imageWidth, _imageHeight);
  }


    
  /*******************************
   * Sets the status field based on the information received
   * from a status source.
   *
   * @param info   information received from a status source.
   */

  public void updateStatus(Object info)
  {
    int diagram_status = STATUS_OKAY;
    
    // Loop through each of the children in the diagram and update
    // its status.

    Enumeration list_enum = _children.elements();

    while (list_enum.hasMoreElements())
    {
      // Update each individual object's status

      ProcviewObject object = (ProcviewObject)list_enum.nextElement();
      object.updateStatus(info);

      // Update the diagram's status based on the individual object's
      // status

      diagram_status = updateDiagramStatus(diagram_status, object);

    }  // endwhile

    // Update the diagram's status

    if (_status != diagram_status)
    {
      _status = diagram_status;

      switch (_status)
      {
      case STATUS_OKAY :
	_image = _imageOkay;
	_imageWidth = _imageOkayWidth;
	_imageHeight = _imageOkayHeight;
	break;
	
      case STATUS_IMPAIRED :
	_image = _imageImpaired;
	_imageWidth = _imageImpairedWidth;
	_imageHeight = _imageImpairedHeight;
	break;
	
      case STATUS_DOWN :
      default:
	_image = _imageDown;
	_imageWidth = _imageDownWidth;
	_imageHeight = _imageDownHeight;
	break;
      }
      
      if (_parent != null)
	_parent.repaint(false);
      
    }
  }
  

  /**************************
   * Updates the given diagram status value based on the given
   * object's information.
   *
   * @param diagram_status     the current diagram status.
   * @param object             the object to use when updating the status.
   *
   * @return                   the updated diagram status.
   */

  private int updateDiagramStatus(int diagram_status,
				  ProcviewObject object)
  {
    // Object status can only downgrade the diagram status, so 
    // return if the diagram status is currently STATUS_DOWN.

    if (diagram_status == STATUS_DOWN)
      return diagram_status;
    
    // Get the object's priority.  If the priority is PRIORITY_NONE,
    // we can just return.

    int object_priority = object.getPriority();
      
    if (object_priority == PRIORITY_NONE)
      return diagram_status;
    
    // Get the object's status.  If the object is okay, it cannot downgrade
    // the diagram's status.

    int object_status = object.getStatus();

    if (object_status == STATUS_OKAY)
      return diagram_status;
    
    // Now implement the real guts of the algorithm.

    switch (object_priority)
    {
    case PRIORITY_LOW :
      if (object_status == STATUS_DOWN)
	return STATUS_IMPAIRED;
      return diagram_status;
      
    case PRIORITY_MEDIUM :
      if (object_status == STATUS_IMPAIRED ||
	  object_status == STATUS_DOWN)
	return STATUS_IMPAIRED;
      return diagram_status;
      
    case PRIORITY_HIGH :
      if (object_status == STATUS_IMPAIRED)
	return STATUS_IMPAIRED;
      if (object_status == STATUS_DOWN)
	return STATUS_DOWN;
      return diagram_status;
      
    case PRIORITY_EXTREME :
      if (object_status == STATUS_IMPAIRED ||
	  object_status == STATUS_DOWN)
	return STATUS_DOWN;
      return diagram_status;
      
    } /* endswitch - object_priority */
    
    return STATUS_DOWN;
  }
  

  /**************************
   * Returns the current dimensions of the canvas.  The returned
   * size will never be less than 300 by 300.
   *
   * @return      the current canvas dimensions.
   */

  public Dimension getDimensions()
  {
    Dimension dim = new Dimension(300, 300);

    Enumeration enumer = _children.elements();

    while (enumer.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)enumer.nextElement();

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

  /********************************
   * Sets the edit state of the diagram.
   *
   * @param  state    new edit state for the diagram.
   */

  public void setEditState(boolean state)
  {
    // Set the field indicating the current edit state

    _editable = state;

    // Update the edit state for the diagram

    Enumeration list_enum = _children.elements();
    
    while (list_enum.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)list_enum.nextElement();
      
      object.setEditState(state);
    }
    
    // Update the grid state for the canvas

    if (_canvas != null)
    {
      if (_editable && _gridOn)
	_canvas.setGridState(true);
      else
	_canvas.setGridState(false);
    }
  }
  

  /********************************
   * Sets the grid state of the diagram.  Note that the grid will
   * only be displayed if the current grid state is true AND the
   * current edit state is true.
   *
   * @param  state    new grid state for the diagram.
   */

  public void setGridState(boolean state)
  {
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
  

  /*****************************
   * Set the label using input from the user.
   */

  public void setLabel()
  {
    GetStringDialog dialog =
       new GetStringDialog(_frame, "Enter instance name: ");

    String label = dialog.getResponse();
    setLabel(label);
  }


  /*****************************
   * Set the label to the given value.
   *
   * @param label    new label value.
   */

  public void setLabel(String label)
  {
    _label = label;
    _frame.setTitle(_label);
  }


  /**********************
   * Set the _displayLastQueryTime flag
   *
   * @param dlqt        display last query time flag (true|rap.procview.display_last_query_time)
   */

  public void setDisplayLastQueryTime()
  {
    // Default == true

    if (System.getProperty("rap.procview.display_last_query_time") != null) {
       _displayLastQueryTime = Boolean.getBoolean("rap.procview.display_last_query_time");
    }
    else { 
       _displayLastQueryTime = true;
    }
  }

  /**********************
   * Set the object's location.
   *
   * @param pt        the object's new location.
   */

  public void setLocation(Point pt)
  {
    super.setLocation(pt);

    updateBoundingBox();
  }


  /************************
   * Set the object's X location.
   *
   * @param x_loc      the object's new X location.
   */

  public void setXLocation(int x_loc)
  {
    super.setXLocation(x_loc);

    updateBoundingBox();
  }


  /**************************
   * Set the object's Y location.
   *
   * @param y_loc       the object's new Y location.
   */

  public void setYLocation(int y_loc)
  {
    super.setYLocation(y_loc);

    updateBoundingBox();
  }


  /**************************
   * Set the diagram window's width
   *
   * @param width       new diagram window width.
   */

  public void setWindowWidth(int width)
  {
    _windowWidth = width;

    if (_frame != null &&
	_windowWidth > 0 && _windowHeight > 0)
      _frame.setSize(_windowWidth, _windowHeight);
  }


  /**************************
   * Set the diagram window's height
   *
   * @param height       new diagram window height.
   */

  public void setWindowHeight(int height)
  {
    _windowHeight = height;

    if (_frame != null &&
	_windowWidth > 0 && _windowHeight > 0)
      _frame.setSize(_windowWidth, _windowHeight);
  }


  /**************************
   * Set the running mode of this diagram and all sub-diagrams.
   *
   * @param mode   new diagram running mode.
   *
   * @see edu.ucar.rap.procview.ProcviewDiagram#RUN_MODE
   * @see edu.ucar.rap.procview.ProcviewDiagram#EDIT_MODE
   */

  public void setMode(int mode)
  {
    // Set the mode of this diagram

    switch (mode)
    {
    case ProcviewDiagram.RUN_MODE :
      setEditState(false);
      break;
      
    case ProcviewDiagram.EDIT_MODE :
      setEditState(true);
      break;
    }
    
    // Update the frame menus

    _frame.setMenuMode(mode);

    // Set the mode of all sub-diagrams

    Enumeration enumer = _children.elements();
    
    while (enumer.hasMoreElements())
    {
      ProcviewObject object = (ProcviewObject)enumer.nextElement();
      
      if (object instanceof DiagramObject)
	((DiagramObject)object).setMode(mode);
    }
    
  }


  /**************************
   * Set the image used when diagram status is okay.
   *
   * @param image_file    filename for image file.
   */

  public void setOkayImage(String image_file)
  {
    // Don't do anything if the filename is null

    if (image_file == null)
      return;
    
    // Save the filename

    _imageOkayFilename = image_file;
    
    // Load the image

    GenericComponent image_obs = new GenericComponent();
    
    _imageOkay = ImageUtilities.downloadImage(image_file, image_obs);
    
    _imageOkayWidth = _imageOkay.getWidth(image_obs);
    _imageOkayHeight = _imageOkay.getHeight(image_obs);
    
    if (_status == STATUS_OKAY)
    {
      _image = _imageOkay;
      
      _imageWidth = _imageOkayWidth;
      _imageHeight = _imageOkayHeight;
      
      updateBoundingBox();
      
      getCanvas().repaint();
    }
  }


  /**************************
   * Set the image used when diagram status is impaired.
   *
   * @param image_file    filename for image file.
   */

  public void setImpairedImage(String image_file)
  {
    // Don't do anything if the filename is null

    if (image_file == null)
      return;
    
    // Save the filename

    _imageImpairedFilename = image_file;
    
    // Load the image

    GenericComponent image_obs = new GenericComponent();
    
    _imageImpaired = ImageUtilities.downloadImage(image_file, image_obs);
    
    _imageImpairedWidth = _imageImpaired.getWidth(image_obs);
    _imageImpairedHeight = _imageImpaired.getHeight(image_obs);
    
    if (_status == STATUS_IMPAIRED)
    {
      _image = _imageImpaired;
      
      _imageWidth = _imageImpairedWidth;
      _imageHeight = _imageImpairedHeight;
      
      updateBoundingBox();
      
      getCanvas().repaint();
    }
  }


  /**************************
   * Set the image used when diagram status is down.
   *
   * @param image_file    filename for image file.
   */

  public void setDownImage(String image_file)
  {
    // Don't do anything if the filename is null

    if (image_file == null)
      return;
   
    // Save the filename

    _imageDownFilename = image_file;
    
    // Load the image

    GenericComponent image_obs = new GenericComponent();
    
    _imageDown = ImageUtilities.downloadImage(image_file, image_obs);
    
    _imageDownWidth = _imageDown.getWidth(image_obs);
    _imageDownHeight = _imageDown.getHeight(image_obs);
    
    if (_status == STATUS_DOWN)
    {
      _image = _imageDown;
      
      _imageWidth = _imageDownWidth;
      _imageHeight = _imageDownHeight;
      
      updateBoundingBox();
      
      getCanvas().repaint();
    }
  }


  /**************************
   * Get the diagram object's canvas.
   *
   * @return the diagram object's canvas.
   */

  public ProcviewCanvas getCanvas()
  {
    return _canvas;
  }


  /*****************************
   * Get the diagram label.
   *
   * @return the diagram label.
   */

  public String getLabel()
  {
    return _label;
  }


}  // end of class DiagramObject
