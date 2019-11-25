// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:45 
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
import edu.ucar.rap.util118.ServmapInfo;
import edu.ucar.rap.util118.ServmapInfoList;


/********************************************************************
 * Class representing server objects in the Procview diagram.
 *
 * @author Nancy Rehak
 */

public class ServerObject extends ProcviewObject
{
  ///////////////////
  // Status values //
  ///////////////////

  /**
   * Value indicating the server status is okay.
   */

  private static final int SERVER_STATUS_OKAY = 0;

  /**
   * Value indicating the server is down.
   */

  private static final int SERVER_STATUS_DOWN = 1;

  /**
   * Value indicating the server has no data.
   */

  private static final int SERVER_STATUS_NO_DATA = 2;

  /**
   * Value indicating the server's data is late.
   */

  private static final int SERVER_STATUS_LATE_DATA = 3;

  /**
   * Value indicating the server's data is very late.
   */

  private static final int SERVER_STATUS_VERY_LATE_DATA = 4;

  /**
   * Value indicating the server's status in indeterminable or there
   * is an error.
   */

  private static final int SERVER_STATUS_INVALID = 5;


  ///////////////////////////
  // Servmap status values //
  ///////////////////////////

  /**
   * Value indicating the server's servmap status is okay.
   */

  public static final int SERVMAP_STATUS_OK = 100;

  /**
   * Value indicating the server is down according to the servmap.
   */

  public static final int SERVMAP_STATUS_DOWN = 101;

  /**
   * Value indicating the server has no data according to the servmap.
   */

  public static final int SERVMAP_STATUS_NO_DATA = 102;

  /**
   * Value indicating the server's data is late according to the servmap.
   */

  public static final int SERVMAP_STATUS_LATE_DATA = 103;

  /**
   * Value indicating the server's data is very late according to the servmap.
   */

  public static final int SERVMAP_STATUS_VERY_LATE_DATA = 104;


  ///////////////////////////
  // Procmap status values //
  ///////////////////////////

  /**
   * Value indicating the process status is okay.
   */

  public static final int PROCMAP_STATUS_OK = 200;

  /**
   * Value indicating the process is down.
   */

  public static final int PROCMAP_STATUS_DOWN = 201;

  /**
   * Value indicating the process is late in registering with the
   * process mapper.
   */

  public static final int PROCMAP_STATUS_LATE = 202;


  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * Width of diagram object.
   */

  private static final int _objectWidth =
    Integer.getInteger("rap.procview.server_object_width", 100).intValue();

  /**
   * Height of diagram object.
   */

  private static final int _objectHeight =
    Integer.getInteger("rap.procview.server_object_height", 50).intValue();

  /**
   * Arc width for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */

  private static final int _objectArcWidth =
    Integer.getInteger("rap.procview.server_object_arc_width", 0).intValue();

  /**
   * Arc height for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */

  private static final int _objectArcHeight =
    Integer.getInteger("rap.procview.server_object_arc_height", 0).intValue();

  /**
   * Default beginning X location for the diagram object.
   */

  private static final int SERVER_X_START = 50;

  /**
   * Default beginning Y location for the diagram object.
   */

  private static final int SERVER_Y_START = 100;

  /**
   * Last position of graphical object when dragging.
   */

  private Point _lastPoint;
  

  ////////////////////////
  // Server information //
  ////////////////////////

  /**
   * Number of msecs to wait before deciding realtime data is "late".
   */

  private long _lateDataMsecs =
    Integer.getInteger("rap.procview.server_late_data_secs",
                       3600).intValue() * 1000;

  /**
   * Number of msecs to wait before deciding realtime data is "very late".
   */

  private long _veryLateDataMsecs =
    Integer.getInteger("rap.procview.server_very_late_data_secs",
                       7200).intValue() * 1000;

  /**
   * Server type string.
   */

  private String _serverType;

  /**
   * Server subtype string.
   */

  private String _serverSubtype;

  /**
   * Server instance string.
   */

  private String _serverInstance;

  /**
   * Server process name string.
   */

  private String _processName;

  /**
   * Server process instance string.
   */

  private String _processInstance;

  /**
   * Server process host string.
   */

  private String _processHost;

  /**
   * Server process true host string.
   */

  private String _trueProcessHost;

  /**
   * Current server status.
   *
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_OKAY
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_NO_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_LATE_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_VERY_LATE_DATA
   */

  private int _serverStatus;

  /**
   * Current servmap information on the server.
   */

  private ServmapInfo _servmapInfo = null;

  /**
   * Current status based on servmap information.
   *
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_OK
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_NO_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_LATE_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_VERY_LATE_DATA
   */

  private int _servmapStatus;

  /**
   * Current procmap information on the process.
   */

  private ProcmapInfo _procmapInfo = null;

  /**
   * Current server status based on procmap information.
   *
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_OK
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_LATE
   */

  private int _procmapStatus;


  ///////////////////
  // Render colors //
  ///////////////////

  /**
   * Color to use when rendering a server whose status is SERVER_STATUS_OKAY.
   */

  private Color _statusOkColor =
    Color.getColor("rap.procview.server_ok_color", Color.green);

  /**
   * Color to use when rendering a server whose status is SERVER_STATUS_DOWN.
   */

  private Color _statusDownColor =
    Color.getColor("rap.procview.server_down_color", Color.red);

  /**
   * Color to use when rendering a server whose status is SERVER_STATUS_NO_DATA.
   */

  private Color _statusNoDataColor =
    Color.getColor("rap.procview.server_no_data_color", Color.yellow);

  /**
   * Color to use when rendering a server whose status is SERVER_STATUS_LATE_DATA.
   */

  private Color _statusLateDataColor =
    Color.getColor("rap.procview.server_late_data_color", Color.yellow);

  /**
   * Color to use when rendering a server whose status is
   * SERVER_STATUS_VERY_LATE_DATA.
   */

  private Color _statusVeryLateDataColor =
    Color.getColor("rap.procview.server_very_late_data_color", Color.orange);

  /**
   * Color to use when rendering a server whose status value is invalid.
   */

  private Color _statusInvalidColor =
    Color.getColor("rap.procview.server_status_invalid_color", Color.pink);

  /**
   * Color to be used for drawing an outline around the server object
   * and for writing the text information.
   */

  private Color _outlineColor =
    Color.getColor("rap.procview.server_outline_color", Color.black);

  /**
   * Font to be used for writing the server text information.
   */

  private Font _font =
    Font.getFont("rap.procview.server_font", new Font("Dialog",
                                                      Font.PLAIN, 12));


  //////////////////
  // Constructors //
  //////////////////

  /**********************************
   * "Null" constructor.  This creates a ServerObject object with
   * the default values.
   *
   * @param parent      the parent diagram for this object.
   */

  public ServerObject(ProcviewObject parent)
  {
    this(parent, "Test", "Test", "Test",
         "Test", "Test", "localhost",
          SERVER_X_START, SERVER_Y_START, PRIORITY_HIGH);
  }  // end of ServerObject()


  /**********************************
   * Creates a ServerObject from a String read from an input file.  The
   * String must be of the form:
   *     <type>,<subtype>,<instance>,<X loc>,<Y loc>,<priority>
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */

  public ServerObject(ProcviewObject parent, String file_line)
  {
    this(parent);

    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");

    setServerType(tokenizer.nextToken());
    setServerSubtype(tokenizer.nextToken());
    setServerInstance(tokenizer.nextToken());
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
   * Creates a ServerObject object with the given field values.
   *
   * @param parent            the parent diagram for this object.
   * @param type              server type.
   * @param subtype           server subtype.
   * @param instance          server instance.
   * @param process_name      server process name.
   * @param process_instance  server process instance (for procmap).
   * @param process_host      server process host.
   * @param x_loc             server object X location.
   * @param y_loc             server object Y location.
   * @param priority          server priority.
   */

  public ServerObject(ProcviewObject parent,
		      String type, String subtype, String instance,
                      String process_name, String process_instance,
                      String process_host,
                      int x_loc, int y_loc,
		      int priority)
  {
    // Create the base object

    super(parent, x_loc, y_loc);

    // Set the object values

    _serverType = type;
    _serverSubtype = subtype;
    _serverInstance = instance;

    _processName = process_name;
    _processInstance = process_instance;
    setProcessHost(process_host);

    try
    {
      setPriority(priority);
    }
    catch (InvalidPriorityException e)
    {
      e.printStackTrace();
      System.exit(0);
    }
    
    _servmapStatus = SERVMAP_STATUS_DOWN;
    _procmapStatus = PROCMAP_STATUS_DOWN;
    updateInternalStatus();

    updateBoundingBox();
  }


  /////////////////////
  // Drawing methods //
  /////////////////////

  /***********************
   * Draws the server object on the given graphic
   *
   * @param g       Graphics object to use for drawing.
   */

  public void draw(Graphics g)
  {
    // Draw the rectangle

    int rect_x = _location.x - _objectWidth / 2;
    int rect_y = _location.y - _objectHeight / 2;

    g.setColor(getServerStatusColor());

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

    // Label the rectangle with the server information

    g.setColor(_outlineColor);
    g.setFont(_font);

    FontMetrics font_metrics = g.getFontMetrics();

    g.drawString(_serverType,
                 _location.x - font_metrics.stringWidth(_serverType) / 2,
                 _location.y - (font_metrics.getHeight() / 2) - 2);
    g.drawString(_serverSubtype,
                 _location.x - font_metrics.stringWidth(_serverSubtype) / 2,
                 _location.y + (font_metrics.getHeight() / 2));
    g.drawString(_serverInstance,
                 _location.x - font_metrics.stringWidth(_serverInstance) / 2,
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
   * @param info    information received from a status source.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   * @see edu.ucar.rap.util118.ProcmapInfoList
   * @see edu.ucar.rap.util118.ServmapInfo
   * @see edu.ucar.rap.util118.ServmapInfoList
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

    else if (info instanceof ServmapInfoList)
    {
      ServmapInfoList info_list = (ServmapInfoList)info;
      
      if (info_list == null)
	updateStatus((ServmapInfo)null);
      else
      {
	ServmapInfo server_info = info_list.findServer(getServerType(),
						       getServerSubtype(),
						       getServerInstance());
      
	updateStatus(server_info);
      }
    }   // endelse - ServmapInfoList

    else if (info instanceof ProcmapInfo)
    {
      ProcmapInfo process_info = (ProcmapInfo)info;
      
      // Save the process mapper information

      _procmapInfo = process_info;

      // Check for no information available from the process mapper

      if (process_info == null)
	setServerStatus(PROCMAP_STATUS_DOWN);
      else
      {
	// Determine the procmap status based on the procmap info

	Date heartbeat_time = process_info.getHeartbeatTime();

	if (heartbeat_time == null)
	  setServerStatus(PROCMAP_STATUS_DOWN);
	else
	{
	  long reg_interval = process_info.getRegisterInterval();
	  Date now = new Date();
	  Date reg_time = new Date(now.getTime() - reg_interval);

	  if (heartbeat_time.before(reg_time))
	    setServerStatus(PROCMAP_STATUS_LATE);
	  else
	    setServerStatus(PROCMAP_STATUS_OK);
	}
      }
    }   // endelse - ProcmapInfo

    else if (info instanceof ServmapInfo)
    {
      ServmapInfo server_info = (ServmapInfo)info;
      
      // Save the server mapper information

      _servmapInfo = server_info;

      // Check for no information available from the server mapper

      if (server_info == null)
	setServerStatus(SERVMAP_STATUS_DOWN);
      else
      {
	// Determine the servmap status based on the servmap info

	Date last_data = server_info.getLastDataTime();

	if (server_info.isRealtime())
	{
	  Date now = new Date();
	  Date late_data = new Date(now.getTime() - _lateDataMsecs);
	  Date very_late_data = new Date(now.getTime() - _veryLateDataMsecs);

	  if (last_data == null ||
	      last_data.before(very_late_data))
	    setServerStatus(SERVMAP_STATUS_VERY_LATE_DATA);
	  else if (last_data.before(late_data))
	    setServerStatus(SERVMAP_STATUS_LATE_DATA);
	  else
	    setServerStatus(SERVMAP_STATUS_OK);
	}
	else
	{
	  if (last_data == null)
	    setServerStatus(SERVMAP_STATUS_VERY_LATE_DATA);
	  else
	    setServerStatus(SERVMAP_STATUS_OK);
	}
      }
    }   // endelse - ServmapInfo
    
  }
  

  /*****************************
   * Updates the internal server status value based on the current
   * servmap and procmap status values.
   */

  private void updateInternalStatus()
  {
    if (_servmapStatus == SERVMAP_STATUS_DOWN ||
        _procmapStatus == PROCMAP_STATUS_DOWN)
    {
      _serverStatus = SERVER_STATUS_DOWN;
      _status = STATUS_DOWN;
    }
    else if (_servmapStatus == SERVMAP_STATUS_NO_DATA)
    {
      _serverStatus = SERVER_STATUS_NO_DATA;
      _status = STATUS_IMPAIRED;
    }
    else if (_servmapStatus == SERVMAP_STATUS_LATE_DATA)
    {
      _serverStatus = SERVER_STATUS_LATE_DATA;
      _status = STATUS_IMPAIRED;
    }
    else if (_servmapStatus == SERVMAP_STATUS_VERY_LATE_DATA)
    {
      _serverStatus = SERVER_STATUS_VERY_LATE_DATA;
      _status = STATUS_IMPAIRED;
    }
    else if (_servmapStatus == SERVMAP_STATUS_OK)
    {
      _serverStatus = SERVER_STATUS_OKAY;
      _status = STATUS_OKAY;
    }
    else
    {
      _serverStatus = SERVER_STATUS_INVALID;
      _status = STATUS_DOWN;
    }


    // Repaint the canvas

    repaint(false);
    
  }  // end of updateInternalStatus()


  /****************************
   * Updates the internal bounding box information based on the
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
   * Returns a string representation of the ServerObject object.  This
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
      string = ProcviewObject.FILE_SERVER_STRING + " " +
	_serverType + "," + _serverSubtype + "," + _serverInstance + "," +
	_processName + "," + _processInstance + "," + _processHost + "," +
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
   * Sets the server type to the given value.
   *
   * @param type     new server type.
   */

  public void setServerType(String type)
  {
    _serverType = type;
  }  // end of setServerType()


  /*****************************
   * Sets the server subtype to the given value.
   *
   * @param subtype     new server subtype.
   */

  public void setServerSubtype(String subtype)
  {
    _serverSubtype = subtype;
  }  // end of setServerSubtype()


  /*****************************
   * Sets the server instance to the given value.
   *
   * @param instance     new server instance.
   */

  public void setServerInstance(String instance)
  {
    _serverInstance = instance;
  }  // end of setServerInstance()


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


  /*****************************
   * Sets the server's servmap or procmap status to the given value.
   * Looks at the given status value to determine if the value is a
   * servmap value or a procmap value and sets everything accordingly.
   *
   * @param status     new servmap status.
   *
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_OK
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_NO_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_LATE_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_VERY_LATE_DATA
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_OK
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_LATE
   */

  private void setServerStatus(int status)
  {
    switch (status)
    {
      case SERVMAP_STATUS_OK :
      case SERVMAP_STATUS_DOWN :
      case SERVMAP_STATUS_NO_DATA :
      case SERVMAP_STATUS_LATE_DATA :
      case SERVMAP_STATUS_VERY_LATE_DATA :
        _servmapStatus = status;
        break;

      case PROCMAP_STATUS_OK :
      case PROCMAP_STATUS_DOWN :
      case PROCMAP_STATUS_LATE :
        _procmapStatus = status;
        break;

      default :
        System.out.println("Invalid new status value <" + status +
                           "> for server, not changing anything");
    }

    updateInternalStatus();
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


  /***************************
   * Returns the server type.
   *
   * @return     the server type.
   */

  public String getServerType()
  {
    return(_serverType);
  }


  /***************************
   * Returns the server subtype.
   *
   * @return     the server subtype.
   */

  public String getServerSubtype()
  {
    return(_serverSubtype);
  }


  /***************************
   * Returns the server instance.
   *
   * @return     the server instance.
   */

  public String getServerInstance()
  {
    return(_serverInstance);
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
   * Returns the server status.
   * 
   * @return    the server status.
   *
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_OKAY
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_NO_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_LATE_DATA
   */

  public int getServerStatus()
  {
    return(_serverStatus);
  }


  /******************************
   * Returns the server status as a String.
   * 
   * @return    the server status.
   *
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_OKAY
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_NO_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVER_STATUS_LATE_DATA
   */

  public String getServerStatusString()
  {
    String status_string;

    switch(_serverStatus)
    {
      case SERVER_STATUS_OKAY :
        status_string = new String("SERVER_STATUS_OKAY");
        break;

      case SERVER_STATUS_DOWN :
        status_string = new String("SERVER_STATUS_DOWN");
        break;

      case SERVER_STATUS_NO_DATA :
        status_string = new String("SERVER_STATUS_NO_DATA");
        break;

      case SERVER_STATUS_LATE_DATA :
        status_string = new String("SERVER_STATUS_LATE_DATA");
        break;

      default :
        status_string = new String("*** INVALID STATUS VALUE ***");
        break;
    }

    return(status_string);
  }


  /******************************
   * Returns the servmap server status as a String.
   * 
   * @return    the servmap status.
   *
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_OK
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_NO_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_LATE_DATA
   * @see edu.ucar.rap.procview.ServerObject#SERVMAP_STATUS_VERY_LATE_DATA
   */

  public String getServmapStatusString()
  {
    String status_string;

    switch(_servmapStatus)
    {
      case SERVMAP_STATUS_OK :
        status_string = new String("SERVMAP_STATUS_OK");
        break;

      case SERVMAP_STATUS_DOWN :
        status_string = new String("SERVMAP_STATUS_DOWN");
        break;

      case SERVMAP_STATUS_NO_DATA :
        status_string = new String("SERVMAP_STATUS_NO_DATA");
        break;

      case SERVMAP_STATUS_LATE_DATA :
        status_string = new String("SERVMAP_STATUS_LATE_DATA");
        break;

      case SERVMAP_STATUS_VERY_LATE_DATA :
        status_string = new String("SERVMAP_STATUS_VERY_LATE_DATA");
        break;

      default :
        status_string = new String("*** INVALID SERVMAP STATUS VALUE ***");
        break;
    }

    return(status_string);
  }


  /******************************
   * Returns the procmap status as a String.
   * 
   * @return    the procmap status.
   *
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_OK
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_DOWN
   * @see edu.ucar.rap.procview.ServerObject#PROCMAP_STATUS_LATE
   */

  public String getProcmapStatusString()
  {
    String status_string;

    switch(_procmapStatus)
    {
      case PROCMAP_STATUS_OK :
        status_string = new String("PROCMAP_STATUS_OK");
        break;

      case PROCMAP_STATUS_DOWN :
        status_string = new String("PROCMAP_STATUS_DOWN");
        break;

      case PROCMAP_STATUS_LATE :
        status_string = new String("PROCMAP_STATUS_LATE");
        break;

      default :
        status_string = new String("*** INVALID STATUS VALUE ***");
        break;
    }

    return(status_string);
  }


  /******************************
   * Returns the current servmap information for the server.
   *
   * @return   current ServmapInfo instance for the server.
   */

  public ServmapInfo getServmapInfo()
  {
    return(_servmapInfo);
  }


  /******************************
   * Returns the current procmap information for the server.
   *
   * @return   current ProcmapInfo instance for the server.
   */

  public ProcmapInfo getProcmapInfo()
  {
    return(_procmapInfo);
  }


  /******************************
   * Returns the Color object to be used for rendering based on the
   * server's status.
   *
   * @return     the render Color object to use.
   */

  public Color getServerStatusColor()
  {
    switch(_serverStatus)
    {
    case SERVER_STATUS_OKAY :
      return(_statusOkColor);

    case SERVER_STATUS_NO_DATA :
      return(_statusNoDataColor);

    case SERVER_STATUS_LATE_DATA :
      return(_statusLateDataColor);

    case SERVER_STATUS_VERY_LATE_DATA :
      return(_statusVeryLateDataColor);

    case SERVER_STATUS_DOWN :
      return(_statusDownColor);

    case SERVER_STATUS_INVALID :
    default :
      return(_statusInvalidColor);
    }  // endswitch
  }



  /********************************************************************
   * Class for showing ServerObject information.
   *
   * @author Nancy Rehak
   */

  class ShowInfoDialog extends Dialog
    implements ActionListener, WindowListener
  {
    /**
     * The ServerObject whose information is being shown.
     */

    ServerObject _object;

    ShowInfoDialog(Frame frame, ServerObject object)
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

      // The NORTH panel will contain the final server status
  
      Panel north_panel = new Panel();
      north_panel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
  
      north_panel.add(new Label("Server Status: "));
  
      north_panel.add(new Label(object.getServerStatusString()));
  
      add(north_panel, BorderLayout.NORTH);
  
      // The CENTER panel will contain the servmap information on
      // the left and the procmap information on the right.
  
      Panel center_panel = new Panel();
      GridBagLayout gb_layout = new GridBagLayout();
      center_panel.setLayout(gb_layout);
  
      GridBagConstraints gb_constraints = new GridBagConstraints();
  
      gb_constraints.anchor = GridBagConstraints.SOUTHWEST;
      gb_constraints.insets = new Insets(0, 2, 0, 2);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 0;
      center_panel.add(new Label("Server type: "), gb_constraints);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 1;
      center_panel.add(new Label("Server subtype: "), gb_constraints);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 2;
      center_panel.add(new Label("Server instance: "), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 0;
      center_panel.add(new Label(_object.getServerType()), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 1;
      center_panel.add(new Label(_object.getServerSubtype()), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 2;
      center_panel.add(new Label(_object.getServerInstance()), gb_constraints);
  
      gb_constraints.gridx = 2;
      gb_constraints.gridy = 0;
      center_panel.add(new Label("Process name: "), gb_constraints);
  
      gb_constraints.gridx = 2;
      gb_constraints.gridy = 1;
      center_panel.add(new Label("Process instance: "), gb_constraints);
  
      gb_constraints.gridx = 2;
      gb_constraints.gridy = 2;
      center_panel.add(new Label("Process host: "), gb_constraints);
  
      gb_constraints.gridx = 3;
      gb_constraints.gridy = 0;
      center_panel.add(new Label(_object.getProcessName()), gb_constraints);
  
      gb_constraints.gridx = 3;
      gb_constraints.gridy = 1;
      center_panel.add(new Label(_object.getProcessInstance()), gb_constraints);
  
      gb_constraints.gridx = 3;
      gb_constraints.gridy = 2;
      center_panel.add(new Label(_object.getProcessHostString()),
                       gb_constraints);
  
      gb_constraints.anchor = GridBagConstraints.SOUTHWEST;
      gb_constraints.insets = new Insets(10, 2, 0, 2);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 3;
      center_panel.add(new Label("Servmap status: "), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 3;
      center_panel.add(new Label(_object.getServmapStatusString()),
                       gb_constraints);
  
      gb_constraints.gridx = 2;
      gb_constraints.gridy = 3;
      center_panel.add(new Label("Procmap status: "), gb_constraints);
  
      gb_constraints.gridx = 3;
      gb_constraints.gridy = 3;
      center_panel.add(new Label(_object.getProcmapStatusString()),
                       gb_constraints);
  
      gb_constraints.anchor = GridBagConstraints.NORTHWEST;
      gb_constraints.insets = new Insets(10, 2, 0, 2);
  
      gb_constraints.gridx = 0;
      gb_constraints.gridy = 4;
      center_panel.add(new Label("Servmap info: "), gb_constraints);
  
      gb_constraints.gridx = 1;
      gb_constraints.gridy = 4;
      Panel servmap_panel = new Panel();
      ServmapInfo servmap_info;
      if ((servmap_info = _object.getServmapInfo()) == null)
      {
        servmap_panel.add(new Label("*** NO SERVMAP INFORMATION ***"));
      }
      else
      {
        servmap_info.showInfo(servmap_panel);
      }
  
      center_panel.add(servmap_panel, gb_constraints);
  
      gb_constraints.gridx = 2;
      gb_constraints.gridy = 4;
      center_panel.add(new Label("Procmap info: "), gb_constraints);
  
      gb_constraints.gridx = 3;
      gb_constraints.gridy = 4;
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
      center_panel.add(procmap_panel,
                       gb_constraints);
  
      gb_layout.columnWeights = new double[] { 0.0, 1.0, 0.0, 1.0 };
      gb_layout.rowWeights = new double [] { 0.0, 0.0, 0.0, 0.0, 1.0 };
  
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

}  // end of class ServerObject
