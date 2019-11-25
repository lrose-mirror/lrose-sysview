// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcessObject
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

import java.net.InetAddress;
import java.net.UnknownHostException;

import java.util.*;
import java.util.logging.*;

import edu.ucar.rap.sysview.extensions.IMapInfoConst;
import edu.ucar.rap.sysview.params.Parameters;

/**
 *
 * Class representing process objects in the SysView diagram.
 *
 * @author Nancy Rehak
 */
public class ProcessObject extends MonitoredObject
{

  //////////////////////////////////
  // Object rendering information //
  //////////////////////////////////

  /**
   * Menu items in the popup menu.
   */
  private JMenuItem _enablerItem;
  private JMenuItem _showInfoItem;

  /**
   * Width of diagram object.
   */
  private int _objectWidth =
      Parameters.getInstance().process.defaultWidth.getValue();
    //Integer.getInteger("rap.sysview.process_object_width", 100).intValue();

  /**
   * Height of diagram object.
   */
  private int _objectHeight =
    Parameters.getInstance().process.defaultHeight.getValue();

    //Integer.getInteger("rap.sysview.process_object_height", 50).intValue();

  /**
   * Arc width for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */
  private static int _objectArcWidth =
      Parameters.getInstance().process.cornerRadius.getValue();

  //Integer.getInteger("rap.sysview.process_object_arc_width",
      //                 20).intValue();

  /**
   * Arc height for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */
  private static int _objectArcHeight =
      Parameters.getInstance().process.cornerRadius.getValue();
//    Integer.getInteger("rap.sysview.process_object_arc_height",
  //                     20).intValue();

  /**
   * Default beginning X location for the diagram object.
   */
  private static final int PROCESS_X_START = 50;

  /**
   * Default beginning Y location for the diagram object.
   */
  private static final int PROCESS_Y_START = 100;

  /**
   * First position of object during drag.
   */
  private Point _firstPoint;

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
   * Relay path to the Host.
   */
  private String _host;

  /**
   * Host IP address.
   *   If _host is "local" or "localhost", the IP address is critical for
   *   resolving host ambiguity.
   */
  private String _hostIP;

  /**
   * The Dialog which displays the process information
   */
  private InfoDialog _showInfoDialog;

  /**
   * Color to be used for drawing an outline around the process object
   * and for writing the text information.
   */
  private Color _outlineColor =
    Parameters.getInstance().process.outlineColor.getValue();

    //Color.getColor("rap.sysview.process_outline_color", Color.black);

  /**
   * Font to be used for writing the process text information.
   */
  private Font _font =
      Font.decode(Parameters.getInstance().process.fontName.getValue());

    //Font.getFont("rap.sysview.process_font", new Font("Dialog",
                                                       //Font.PLAIN, 12));
  ////////////
  // Logger //
  ////////////

  private static Logger _logger = Logger.getLogger(ProcessObject.class.getName());

  //////////////////
  // Constructors //
  //////////////////

  /**
   * "Null" constructor.  This creates a ProcessObject object with
   * the default values.
   *
   * @param parent      the parent diagram for this object.
   */
  public ProcessObject(DiagramObject parent) {
    this(parent, "", "", "", PROCESS_X_START, PROCESS_Y_START,
         SysViewStatus.PRIORITY_HIGH, SysViewStatus.STATUS_DOWN);
  }


  /**
   * Creates a ProcessObject from a String read from an input file.  The
   * String must be of the form:
   *     <name>,<instance>,<host>,<X loc>,<Y loc>,<priority>,<status>
   *     [[,<infoLink>],<description>]
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */
  public ProcessObject(DiagramObject parent, String file_line)
  {
    this(parent, "", "", "", 0, 0, SysViewStatus.PRIORITY_HIGH,
         SysViewStatus.STATUS_DOWN);

    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");
    String token = null;

    token = tokenizer.nextToken();
    if (token == null) token = "true";
    onTop(Boolean.valueOf(token));
    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setProcessName(token);
    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setProcessInstance(token);
    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setHost(token);
    token = tokenizer.nextToken();
    if (token == null) token = "0";
    setXLocation(Integer.parseInt(token));
    token = tokenizer.nextToken();
    if (token == null) token = "0";
    setYLocation(Integer.parseInt(token));
    token = tokenizer.nextToken();
    if (token == null) token = SysViewStatus.PRIORITY_HIGH_STRING;
    try {
      setPriority( token );
    } catch (InvalidPriorityException e) {
      e.printStackTrace(); //TO DO - Unify logging
      System.exit(0);
    }
    token = tokenizer.nextToken();
    if (token == null) token = SysViewStatus.STATUS_DOWN_STRING;
    try {
      _status.setStatus(token);
      if (token.equals(SysViewStatus.STATUS_DISABLED_STRING)) {
        setEnabled(false);
      }
    } catch (InvalidStatusException e) {
      e.printStackTrace(); //TO DO - Unify logging
      System.exit(0);
    }
    if (tokenizer.hasMoreTokens()) {
      token = tokenizer.nextToken();
      if (token != null && token.charAt(0) != '"') {
        setInfoLink(token);
        token = tokenizer.nextToken();
      }
      if (token != null && token.length() > 2) {
        setDescription(decodeNL(token.substring(1,token.length()-1)));
      }
    }

    updateBoundingBox();
  }

    public ProcessObject(DiagramObject parent, ProcessConfig config)
    {
      this(parent);
      try
      {
        onTop( Boolean.valueOf( config.onTop ) );
        setProcessName( config.processName );
        setProcessInstance( config.processInstance );
        setHost( config.host );
        setXLocation(Integer.parseInt( config.xloc ));
        setYLocation(Integer.parseInt( config.yloc ));
        setPriority( config.priority );
        _status.setStatus( config.status );

        if( config.status.equals(SysViewStatus.STATUS_DISABLED_STRING)) {
          setEnabled(false);
        }

        setInfoLink( config.infoLink );
        setDescription( decodeNL(config.description ));

        updateBoundingBox();
      }
      catch( Throwable t )
      {
        _logger.log(Level.SEVERE, "Can't configure Process Object in Diagram", t );
      }
    }


  /**
   * Creates a ProcessObject object with the given field values.
   *
   * @param parent       the DiagramObject parent diagram for this object
   * @param name         the String process name
   * @param instance     the String process instance
   * @param host         the String name of the process host name
   * @param x_loc        the integer process object X location
   * @param y_loc        the integer process object Y location
   * @param priority     the integer representing the process priority
   * @param status       the integer representing the process status
   */
  public ProcessObject(DiagramObject parent,
                       String name, String instance, String host,
                       int x_loc, int y_loc, int priority, int status)
  {
    super(parent, x_loc, y_loc);
    _status = new ProcessStatus(this);

    // Set the object values
    setProcessName(name);
    setProcessInstance(instance);
    setHost(host);
    try {
      setPriority( priority );
      _status.setStatus(status);
    } catch (InvalidStatusException e) {
      e.printStackTrace(); //TO DO - Unify logging
      System.exit(0);
    }

    // the popup menu must be created after status is set
    addPopupMenuItems();

    // Determine the object's bounding box
    updateBoundingBox();
  }

  /**
   * Creates a new ProcessObject which is a copy of this ProcessObject.
   * This is done by calling the constructor and passing it its parent
   * and string representation. This is essentially the same mechanism
   * used when creating an object read from a file.
   *
   * @return   new SysViewObject which is a copy of this
   */
  public SysViewObject copy()
  {
    ProcessObject copy = new ProcessObject(this.getParent(), this.toString());
    copy.doLayout();
    return copy;
  }

  public Config makeConfig()
  {
    ProcessConfig config = new ProcessConfig();
    config.onTop = "" + this.onTop();
    config.processInstance = "" + this.getProcessInstance();
    config.processName = "" + this.getProcessName();
    config.host = "" + this.getHost();
    config.xloc = "" + this.getXLocation();
    config.yloc = "" + this.getYLocation();
    config.priority = this.getPriorityString();
    config.status = this.getStatusString();
    config.description = this.getDescription();
    config.infoLink = this.getInfoLink();
    return config;
  }

  /**
   * Adds other popup menu items to those already added by the SysViewObject
   * base class. All SysViewObjects have Copy, Cut, and Edit in their popups
   * by default.
   */
  protected void addPopupMenuItems() {

    ActionListener popupMenuListener = new PopupMenuListener();

    if (_status.isEnabled()) {
      _enablerItem = new JMenuItem("Disable Object");
    } else {
      _enablerItem = new JMenuItem("Enable Object");
    }
    _enablerItem.addActionListener(popupMenuListener);
    _popupMenu.add(_enablerItem);

    _popupMenu.addSeparator();

    _showInfoItem = new JMenuItem("Show Info");
    _showInfoItem.addActionListener(popupMenuListener);
    _popupMenu.add(_showInfoItem);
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

    int rect_x = _location.x - _objectWidth / 2;
    int rect_y = _location.y - _objectHeight / 2;

    g.setColor(getStatusColor());

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0) {
      g.fillRect(rect_x, rect_y,
                 _objectWidth, _objectHeight);
    } else {
      g.fillRoundRect(rect_x, rect_y,
                      _objectWidth, _objectHeight,
                      _objectArcWidth, _objectArcHeight);
    }

    g.setColor(_outlineColor);

    if (_objectArcWidth == 0 &&
        _objectArcHeight == 0) {
      g.drawRect(rect_x, rect_y,
                 _objectWidth, _objectHeight);
    } else {
      g.drawRoundRect(rect_x, rect_y,
                      _objectWidth, _objectHeight,
                      _objectArcWidth, _objectArcHeight);
    }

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
  }  // end of draw()


  /**
   * Draws the outline of the object on the given Graphics at the object's
   * current location.
   *
   * @param g       Graphics object to use for drawing.
   */
  public void drawOutline(Graphics g)
  {
    drawOutline(g, new Point(_location.x, _location.y));
  }


  /**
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


  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Edit the object definition
   *
   */
  protected void editObj(JFrame frame)
  {
    // Create the appropriate popup
    ProcessPopup popup =
      new ProcessPopup(this,
                       frame,
                       "Edit Process",
                       getCanvas(),
                       true);

    popup.createEditWindow(100, 150);
    popup.setDataFields();
    popup.setVisible(true);
    doLayout();
  }

  /**
   * Updates the object's bounding box information based on the
   * object's current location and size.
   */
  private void updateBoundingBox() {
    _boundingBox.setBounds(_location.x - _objectWidth / 2,
                           _location.y - _objectHeight / 2,
                           _objectWidth, _objectHeight);
  }

  //////////////////////
  // Printing methods //
  //////////////////////

  /**
   * Returns a string representation of the ProcessObject object.  This
   * is the string which must be written to the file representing the
   * SysView diagram.
   *
   * @return       string representation of object.
   */
  public String toString() {
    return (SysViewObject.FILE_PROCESS_STRING + " " + super.toString() + ","
            + _processName + "," + _processInstance + "," + getHost()
            + "," + _location.x + "," + _location.y + ","
            + getPriorityString() + "," + getStatusString() + ","
            + getInfoLink() + ",\"" + encodeNL(getDescription()) + "\"");
  }

  /**
   * Shows the current object information.
   */
  public void showInfo(JFrame frame)
  {
    InfoDialog showInfoDialog = new InfoDialog(frame, this);
    showInfoDialog.setVisible(true);
  }

  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Sets the process name to the given value.
   *
   * @param name     new process name.
   */
  public void setProcessName(String name) {
    _processName = name;
    addConfigurableInfo( KEY_NAME, name );
  }

  /**
   * Sets the process instance to the given value.
   *
   * @param instance     new process instance.
   */
  public void setProcessInstance(String instance)
  {
    _processInstance = instance;
    addConfigurableInfo( KEY_INSTANCE, instance );
  }

  /**
   * Sets the host name to the given value and sets the host IP address to the
   * host's IP address.
   *
   * @param host  the String name of the new process host
   */
  public void setHost(String host) {

    // Check the host name
    if (host == null) {
      return;
    }

    // Set the host path
    addConfigurableInfo( KEY_PROCESS_HOST, host );
    _host = host;
  }

  /**
   * Sets the host IP address by resolving the host name.
   */
  public void setHostIP() {
    String host = getHostName();

    // Set the host IP address
    if (_host.equals("local") || _host.equals("localhost")) {
      // get the local IP
      try {
        _hostIP = InetAddress.getLocalHost().getHostAddress();
      } catch (UnknownHostException e) {
        System.err.println("WARNING: Host \"" + host + "\" not found.");
      }
    } else {
      // get the given host's IP
      try {
        _hostIP = InetAddress.getByName(host).getHostAddress();
      } catch (UnknownHostException e) {
        System.err.println("WARNING: Host \"" + host + "\" not found.");
        _hostIP = "Unknown IP Address";
      }
    }
  }

  /**
   * Returns fully qualified path to the host. If the machine is not directly
   * accessible, this is a colon-seperated list of relay machines, leading to
   * the host.
   *
   * @return the colon-seperated path to the host.
   */
  public String getHost() {
    return _host;
  }

  /**
   * Returns the host name. If the machine is not directly accessible, the name
   * is the last entry in the colon-seperated list of machines in the host path.
   *
   * @return the host name.
   */
  public String getHostName() {
    if (_host != null) {
      int index = _host.lastIndexOf(":");
      if (index != -1) {
        return (_host.substring(index+1));
      } else {
        return _host;
      }
    } else {
      return _host;
    }
  }

  /**
   * Returns the resolved host IP addrress if known, or determines the IP
   * address based on the host name if we are not in edit mode.
   *
   * @return the host IP addr string.
   */
  public String getHostIP() {
    if ( (_hostIP == null || _hostIP.length() < 1) && !_editable) {
      setHostIP();
    }

    return(_hostIP);
  }

  /**
   * Returns the host name and IP address as a string of the form:
   *      <host name> [<host IP address>]
   *
   * @return the host information as a string.
   */
  public String getHostInfo() {
    return(getHost() + " [" + getHostIP() + "]");
  }

  /**
   * Method to lay out this component once the graphics peer
   * has been created. This method should be called by the
   * overriden <code>doLayout</code> method in the SysViewCanvas
   * <code>Component</code> so that the objects are sized properly
   * just prior to being drawn. Any method related to layout should
   * be called from this method to ensure consistency.
   */
  public void doLayout() {
    adjustObjWidth(_processName);
    adjustObjWidth(_processInstance);
  }

  /**
   * Adjust (if necessary) the _objectWidth
   * to accomodate the displayable string
   * parameter
   *
   * @param str         displayable string
   */
  protected void adjustObjWidth(String str) {
    FontMetrics font_metrics = getCanvas().getGraphics().getFontMetrics();

    if (_objectWidth < (font_metrics.stringWidth(str) +20)) {
       _objectWidth = font_metrics.stringWidth(str) +20;
    }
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
   * @param x_loc      the object's new X location.
   */
  public void setXLocation(int x_loc) {
    super.setXLocation(x_loc);

    updateBoundingBox();
  }

  /**
   * Set the object's Y location.
   *
   * @param y_loc       the object's new Y location.
   */
  public void setYLocation(int y_loc) {
    super.setYLocation(y_loc);

    updateBoundingBox();
  }

  /**
   * Returns the process name.
   *
   * @return    the process name.
   */
  public String getProcessName() {
    return(_processName);
  }

  /**
   * Returns the process instance.
   *
   * @return    the process instance.
   */
  public String getProcessInstance() {
    return(_processInstance);
  }

  /**
   * Returns a psuedo-unique name for this process. The name is comprised of a
   * list of the dot-separated names of all parent diagrams, followed by the
   * name of the process host, the process name, and the process instance name,
   * separated by plus signs.
   *
   * @return the unique name of this process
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
    return fullName
      + getHostName() + "+" + getProcessName() + "+" + getProcessInstance();
  }

  /////////////////////////////
  // Status accessor methods //
  /////////////////////////////

  /**
   * Sets the object's status to STATUS_DOWN or STATUS_DISABLED, depending on
   * the value of the boolean argument. This method modifies the popup menu
   * label, calls the status object to modify the status, then redraws itself.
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
    repaint(false);
  }

  /////////////////////////////////
  // Event Handler Inner Classes //
  /////////////////////////////////

  /**
   * Implements the ActionListener for the popup menu items. Actions for the
   * generic superclass popup menu items are handled in SysViewObject.
   */
  class PopupMenuListener implements ActionListener {

    /**
     * Called by system when a popup menu choice is activated.
     *
     * @param e       event which activated the popup menu choice.
     */
    public void actionPerformed(ActionEvent e) {

      JMenuItem item = (JMenuItem)e.getSource();

      if (item == _enablerItem) {
        setEnabled(_enablerItem.getText().equals("Enable Object"));
      } else if (item == _showInfoItem) {
        showInfo(getParent().getFrame());
      }
    }
  }  // end of PopupMenuListener inner class
}  // end of class ProcessObject







