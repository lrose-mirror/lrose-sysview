// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;
import java.awt.Point;
import java.awt.PopupMenu;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import java.net.InetAddress;
import java.net.UnknownHostException;

import java.util.Date;
import java.util.StringTokenizer;

import edu.ucar.rap.util118.ProcmapInfo;
import edu.ucar.rap.util118.ProcmapInfoList;


/********************************************************************
 * Class representing process objects in the Procview diagram.
 *
 * @author Nancy Rehak
 */

public class ProcessObject extends ProcviewObject
{
  ///////////////////
  // Status values //
  ///////////////////

  /**
   * Value indicating the process status is okay.
   */

  public static final int PROCESS_STATUS_OKAY = 0;

  /**
   * Value indicating the process is down.
   */

  public static final int PROCESS_STATUS_DOWN = 1;

  /**
   * Value indicating the process is late in registering with the
   * process mapper.
   */

  public static final int PROCESS_STATUS_LATE = 2;


  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * Width of diagram object.
   */

  private static int _objectWidth =
    Integer.getInteger("rap.procview.process_object_width", 100).intValue();

  /**
   * Height of diagram object.
   */

  private static int _objectHeight =
    Integer.getInteger("rap.procview.process_object_height", 50).intValue();

  /**
   * Arc width for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */

  private static int _objectArcWidth =
    Integer.getInteger("rap.procview.process_object_arc_width",
                       20).intValue();

  /**
   * Arc height for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */

  private static int _objectArcHeight =
    Integer.getInteger("rap.procview.process_object_arc_height",
                       20).intValue();

  /**
   * Default beginning X location for the diagram object.
   */

  private static final int PROCESS_X_START = 50;

  /**
   * Default beginning Y location for the diagram object.
   */

  private static final int PROCESS_Y_START = 100;

  /**
   * Last position of object during drag.
   */

  private Point _lastPoint;
  

  /////////////////////////
  // Process information //
  /////////////////////////

  /**
   * Process name string.
   */

  private String _processName;

  /**
   * Process instance string.
   */

  private String _processInstance;

  /**
   * Process host name string.
   */

  private String _processHost;

  /**
   * "True" process host.  If _processHost is "local" or "localhost",
   * this field will contain the local host's name.
   */

  private String _trueProcessHost;

  /**
   * Current process status.
   *
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_OKAY
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_DOWN
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_LATE
   */

  private int _processStatus;

  /**
   * Current procmap information used to determine the process status.
   */

  private ProcmapInfo _procmapInfo = null;


  ///////////////////
  // Render colors //
  ///////////////////

  /**
   * Color to use when rendering a process whose status is PROCESS_STATUS_OKAY.
   */

  private Color _statusOkColor =
    Color.getColor("rap.procview.process_ok_color", Color.green);

  /**
   * Color to use when rendering a process whose status is PROCESS_STATUS_DOWN.
   */

  private Color _statusDownColor =
    Color.getColor("rap.procview.process_down_color", Color.red);

  /**
   * Color to use when rendering a process whose status is PROCESS_STATUS_LATE.
   */

  private Color _statusLateColor =
    Color.getColor("rap.procview.process_late_reg_color", Color.yellow);

  /**
   * Color to use when rendering a process which has an invalid status
   * value.
   */

  private Color _statusInvalidColor =
    Color.getColor("rap.procview.process_status_invalid_color", Color.pink);

  /**
   * Color to be used for drawing an outline around the process object
   * and for writing the text information.
   */

  private Color _outlineColor =
    Color.getColor("rap.procview.process_outline_color", Color.black);

  /**
   * Font to be used for writing the process text information.
   */

  private Font _font =
    Font.getFont("rap.procview.process_font", new Font("Dialog",
                                                       Font.PLAIN, 12));


  //////////////////
  // Constructors //
  //////////////////

  /**********************************
   * "Null" constructor.  This creates a ProcessObject object with
   * the default values.
   *
   * @param parent      the parent diagram for this object.
   */

  public ProcessObject(ProcviewObject parent)
  {
    this(parent, "Test", "Test", "localhost",
	 PROCESS_X_START, PROCESS_Y_START, PRIORITY_HIGH);
  }  // end of ProcessObject()


  /**********************************
   * Creates a ProcessObject from a String read from an input file.  The
   * String must be of the form:
   *     <name>,<instance>,<host>,<X loc>,<Y loc>,<priority>
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */

  public ProcessObject(ProcviewObject parent, String file_line)
  {
    this(parent, "Test", "Test", "File", 0, 0, PRIORITY_HIGH);

    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");

    setProcessName(tokenizer.nextToken());
    setProcessInstance(tokenizer.nextToken());
    setProcessHost(tokenizer.nextToken());
    setXLocation(Integer.parseInt(tokenizer.nextToken()));
    setYLocation(Integer.parseInt(tokenizer.nextToken()));

    try
    {
      if (tokenizer.hasMoreTokens())
	setPriority(tokenizer.nextToken());
      else
	setPriority(PRIORITY_HIGH);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    
    updateBoundingBox();
  }


  /*********************************
   * Creates a ProcessObject object with the given field values.
   *
   * @param parent       the parent diagram for this object.
   * @param name         process name.
   * @param instance     process instance.
   * @param host         process host name.
   * @param x_loc        process object X location.
   * @param y_loc        process object Y location.
   * @param priority     process priority.
   */

  public ProcessObject(ProcviewObject parent,
		       String name, String instance, String host,
                       int x_loc, int y_loc, int priority)
  {
    // Create the base object

    super(parent, x_loc, y_loc);

    // Set the object values

    setProcessName(name);
    setProcessInstance(instance);
    setProcessHost(host);

    try
    {
      setPriority(priority);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    
    _processStatus = PROCESS_STATUS_DOWN;
    _status = STATUS_DOWN;
    
    // Determine the object's bounding box

    updateBoundingBox();
  }


  /////////////////////
  // Drawing methods //
  /////////////////////

  /***********************
   * Draws the process object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */

  public void draw(Graphics g)
  {
    // Draw the rectangle

    int rect_x = _location.x - _objectWidth / 2;
    int rect_y = _location.y - _objectHeight / 2;

    g.setColor(getProcessStatusColor());

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0)
      g.fillRect(rect_x, rect_y,
                 _objectWidth, _objectHeight);
    else
      g.fillRoundRect(rect_x, rect_y,
                      _objectWidth, _objectHeight,
                      _objectArcWidth, _objectArcHeight);

    g.setColor(_outlineColor);

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0)
      g.drawRect(rect_x, rect_y,
                 _objectWidth, _objectHeight);
    else
      g.drawRoundRect(rect_x, rect_y,
                      _objectWidth, _objectHeight,
                      _objectArcWidth, _objectArcHeight);

    // Label the rectangle with the process name and instance

    g.setColor(_outlineColor);
    g.setFont(_font);

    FontMetrics font_metrics = g.getFontMetrics();

    g.drawString(_processName,
                 _location.x - font_metrics.stringWidth(_processName) / 2,
                 _location.y - (font_metrics.getHeight() / 2) - 2);
    g.drawString(_processInstance,
                 _location.x - font_metrics.stringWidth(_processInstance) / 2,
                 _location.y + (font_metrics.getHeight() / 2));
    g.drawString(_trueProcessHost,
                 _location.x - font_metrics.stringWidth(_trueProcessHost) / 2,
                 _location.y + (int)(font_metrics.getHeight() * 1.5) + 2);
  }  // end of draw()


  /**************************
   * Draws the outline of the object on the given Graphics at the object's
   * current location.
   *
   * @param g       Graphics object to use for drawing.
   */

  public void drawOutline(Graphics g)
  {
    drawOutline(g, new Point(_location.x, _location.y));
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
    int rect_x = pt.x - _objectWidth / 2;
    int rect_y = pt.y - _objectHeight / 2;

    g.setColor(_outlineColor);

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0)
      g.drawRect(rect_x, rect_y,
                 _objectWidth, _objectHeight);
    else
      g.drawRoundRect(rect_x, rect_y,
                      _objectWidth, _objectHeight,
                      _objectArcWidth, _objectArcHeight);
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

    _popupMenu.add(_showInfoItem);
    _popupMenu.addSeparator();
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

  /*******************************
   * Sets the status field based on the information received
   * from a status source.
   *
   * @param info   information received from a status source.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   * @see edu.ucar.rap.util118.ProcmapInfoList
   */

  public void updateStatus(Object info)
  {
    if (info instanceof ProcmapInfoList)
    {
      ProcmapInfoList info_list = (ProcmapInfoList)info;
      
      if (info_list == null)
	updateStatus((ProcmapInfo)null);
      else
      {
	ProcmapInfo process_info = info_list.findProcess(getProcessName(),
							 getProcessInstance(),
							 getTrueProcessHost());
      
	updateStatus(process_info);
      }
    }   // endif - ProcmapInfoList

    else if (info instanceof ProcmapInfo)
    {
      ProcmapInfo process_info = (ProcmapInfo)info;
      
      // Save the process mapper information

      _procmapInfo = process_info;

      // Check for no information available from the process mapper

      if (process_info == null)
	_processStatus = PROCESS_STATUS_DOWN;
      else
      {
	// Determine the process status based on the procmap info

	Date heartbeat_time = process_info.getHeartbeatTime();

	if (heartbeat_time == null)
	  _processStatus = PROCESS_STATUS_DOWN;
	else
	{
	  long reg_interval = process_info.getRegisterInterval();
	  Date now = new Date();
	  Date reg_time = new Date(now.getTime() - reg_interval);

	  if (heartbeat_time.before(reg_time))
	    _processStatus = PROCESS_STATUS_LATE;
	  else
	    _processStatus = PROCESS_STATUS_OKAY;
	}
      }
      
      // Update the general object status

      switch (_processStatus)
      {
      case PROCESS_STATUS_OKAY :
	_status = STATUS_OKAY;
	break;
	
      case PROCESS_STATUS_LATE :
	_status = STATUS_IMPAIRED;
	break;
	
      case PROCESS_STATUS_DOWN :
	_status = STATUS_DOWN;
	break;
	
      default:
	_status = STATUS_DOWN;
	break;
      }
      
      // Repaint the canvas

      repaint(false);
      
    }   // endelse - ProcmapInfo
    
  }
  

  /*************************
   * Updates the object's bounding box information based on the
   * object's current location and size.
   */

  private void updateBoundingBox()
  {
    _boundingBox.setBounds(_location.x - _objectWidth / 2,
                           _location.y - _objectHeight / 2,
                           _objectWidth, _objectHeight);
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /********************************
   * Returns a string representation of the ProcessObject object.  This
   * is the string which must be written to the file representing the
   * Procview diagram.
   *
   * @return       string representation of object.
   */

  public String toString()
  {
    String string = "";
    
    try
    {
      string = ProcviewObject.FILE_PROCESS_STRING + " " + _processName + "," +
	_processInstance + "," + _processHost +	"," +
	_location.x + "," + _location.y + "," +
	priorityToString(_priority);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }

    return string;
  }


  /****************************
   * Shows the current object information.
   */

  public void showInfo(Frame frame)
  {
    ShowInfoDialog dialog = new ShowInfoDialog(frame, this);
    dialog.show();
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /*****************************
   * Sets the process name to the given value.
   *
   * @param name     new process name.
   */

  public void setProcessName(String name)
  {
    _processName = name;
  }  // end of setProcessName()


  /*****************************
   * Sets the process instance to the given value.
   *
   * @param instance     new process instance.
   */

  public void setProcessInstance(String instance)
  {
    _processInstance = instance;
  }  // end of setProcessInstance()


  /*****************************
   * Sets the process host name to the given value.
   *
   * @param host     new process host name.
   */

  public void setProcessHost(String host)
  {
    _processHost = host;

    if (_processHost.equals("local") ||
        _processHost.equals("localhost"))
    {
      try
      {
        _trueProcessHost = InetAddress.getLocalHost().getHostName();
      }
      catch (UnknownHostException e)
      {
        System.err.println(e);

        _trueProcessHost = _processHost;
      }
    }
    else
      _trueProcessHost = _processHost;

  }  // end of setProcessInstance()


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


  /******************************
   * Returns the process name.
   * 
   * @return    the process name.
   */

  public String getProcessName()
  {
    return(_processName);
  }


  /******************************
   * Returns the process instance.
   * 
   * @return    the process instance.
   */

  public String getProcessInstance()
  {
    return(_processInstance);
  }


  /******************************
   * Returns the process host name.
   * 
   * @return    the process host name.
   */

  public String getProcessHost()
  {
    return(_processHost);
  }


  /******************************
   * Returns the "true" process host name ("local" and "localhost"
   * are appropriately expanded).
   * 
   * @return    the true process host name.
   */

  public String getTrueProcessHost()
  {
    return(_trueProcessHost);
  }


  /******************************
   * Returns the process host string.  If the process host is the
   * same as the "true" process host, this string is returned.  Otherwise,
   * a String of the form:
   *      <process host>(<true process host>)
   * is returned.
   * 
   * @return    the process host string.
   */

  public String getProcessHostString()
  {
    if (_processHost.equals(_trueProcessHost))
      return(_processHost);

    return(_processHost + "(" + _trueProcessHost + ")");
  }


  /******************************
   * Returns the process status.
   * 
   * @return    the process status.
   *
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_OKAY
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_DOWN
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_LATE
   */

  public int getProcessStatus()
  {
    return(_processStatus);
  }


  /******************************
   * Returns the process status as a String.
   * 
   * @return    the process status.
   *
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_OKAY
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_DOWN
   * @see edu.ucar.rap.procview.ProcessObject#PROCESS_STATUS_LATE
   */

  public String getProcessStatusString()
  {
    String status_string;

    switch(_processStatus)
    {
      case PROCESS_STATUS_OKAY :
        status_string = new String("PROCESS_STATUS_OKAY");
        break;

      case PROCESS_STATUS_DOWN :
        status_string = new String("PROCESS_STATUS_DOWN");
        break;

      case PROCESS_STATUS_LATE :
        status_string = new String("PROCESS_STATUS_LATE");
        break;

      default :
        status_string = new String("*** INVALID STATUS VALUE ***");
        break;

    }

    return(status_string);
  }


  /******************************
   * Returns the current procmap information for the process.
   *
   * @return   current ProcmapInfo instance for the process.
   */

  public ProcmapInfo getProcmapInfo()
  {
    return(_procmapInfo);
  }


  /******************************
   * Returns the Color object to be used for rendering based on the
   * process' status.
   *
   * @return     the render Color object to use.
   */

  public Color getProcessStatusColor()
  {
    switch(_processStatus)
    {
    case PROCESS_STATUS_OKAY :
      return(_statusOkColor);

    case PROCESS_STATUS_LATE :
      return(_statusLateColor);

    case PROCESS_STATUS_DOWN :
      return(_statusDownColor);

    default :
      return(_statusInvalidColor);
    }  // endswitch
  }


  /********************************************************************
   * Class for showing ProcessObject information.
   *
   * @author Nancy Rehak
   */
  
  class ShowInfoDialog extends Dialog
    implements ActionListener, WindowListener
  {
    /**
     * The ProcessObject whose information is being shown.
     */
  
    ProcessObject _object;
  
    ShowInfoDialog(Frame frame, ProcessObject object)
    {
      // Create the Dialog object
  
      super(frame, false);
  
      // Save the server object information
  
      _object = object;
  
      /*
       * Create all of the dialog components
       */
  
      // Handle window events
  
      addWindowListener(this);
  
      // The NORTH panel will contain the process status
  
      Panel north_panel = new Panel();
      north_panel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
  
      north_panel.add(new Label("Process Status: "));
  
      north_panel.add(new Label(object.getProcessStatusString()));
  
      add(north_panel, BorderLayout.NORTH);
  
      // The CENTER panel will contain the procmap information.
  
      Panel center_panel = new Panel();
      GridBagLayout gb_layout = new GridBagLayout();
      center_panel.setLayout(gb_layout);
  
      GridBagConstraints gb_constraints = new GridBagConstraints();
  
      gb_constraints.anchor = GridBagConstraints.SOUTHWEST;
      gb_constraints.insets = new Insets(0, 2, 0, 2);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 0;
      center_panel.add(new Label("Process name: "), gb_constraints);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 1;
      center_panel.add(new Label("Process instance: "), gb_constraints);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 2;
      center_panel.add(new Label("Process host: "), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 0;
      center_panel.add(new Label(_object.getProcessName()), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 1;
      center_panel.add(new Label(_object.getProcessInstance()), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 2;
      center_panel.add(new Label(_object.getProcessHostString()),
                       gb_constraints);
  
      gb_constraints.anchor = GridBagConstraints.NORTHWEST;
      gb_constraints.insets = new Insets(10, 2, 0, 2);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 3;
      center_panel.add(new Label("Procmap info: "), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 3;
      Panel procmap_panel = new Panel();
      ProcmapInfo procmap_info;
      if ((procmap_info = _object.getProcmapInfo()) == null)
      {
        procmap_panel.add(new Label("*** NO PROCMAP INFORMATION ***"));
      }
      else
      {
        procmap_info.showInfo(procmap_panel);
      }
  
      center_panel.add(procmap_panel, gb_constraints);
  
      gb_layout.columnWeights = new double[] { 0.0, 1.0 };
      gb_layout.rowWeights = new double [] { 0.0, 0.0, 0.0, 1.0 };
  
      add(center_panel, BorderLayout.CENTER);
  
      // The SOUTH panel will contain buttons
  
      Panel south_panel = new Panel();
      south_panel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
  
      Button dismiss_button = new Button("Dismiss");
      dismiss_button.addActionListener(this);
      south_panel.add(dismiss_button);
  
      add(south_panel, BorderLayout.SOUTH);
  
      pack();
      setResizable(false);
    }
  
  
    ///////////////////////////////////
    // ActionListener Implementation //
    ///////////////////////////////////
  
    public void actionPerformed(ActionEvent e)
    {
      if (e.getActionCommand().equals("Dismiss"))
        dispose();
    }
  
  
    ///////////////////////////////////
    // WindowListener Implementation //
    ///////////////////////////////////
  
    public void windowActivated(WindowEvent e)
    {
      // Do nothing
    }
  
  
    public void windowClosed(WindowEvent e)
    {
      // Do nothing
    }
  
  
    public void windowClosing(WindowEvent e)
    {
      dispose();
    }
  
  
    public void windowDeactivated(WindowEvent e)
    {
      // Do nothing
    }
  
  
    public void windowDeiconified(WindowEvent e)
    {
      // Do nothing
    }
  
  
    public void windowIconified(WindowEvent e)
    {
      // Do nothing
    }
  
  
    public void windowOpened(WindowEvent e)
    {
      // Do nothing
    }
  
  
  }  // end of class ShowInfoDialog

}  // end of class ProcessObject
