// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DatasetObject
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.awt.event.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Enumeration;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;

import edu.ucar.rap.sysview.params.Parameters;

/**
 * Class representing data map objects in the SysView diagram.
 *
 * @author Nancy Rehak
 */
public class DatasetObject extends MonitoredObject
{
  /**
   * Error Handler
   */
  private static Logger _logger = Logger.getLogger(DatasetObject.class.getName());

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
      Parameters.getInstance().dataset.defaultWidth.getValue();
    //Integer.getInteger("rap.sysview.dataset_object_width", 100).intValue();

  /**
   * Height of diagram object.
   */
  private int _objectHeight =
      Parameters.getInstance().dataset.defaultHeight.getValue();
    //Integer.getInteger("rap.sysview.dataset_object_height", 50).intValue();

  /**
   * Arc width for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */
  private static final int _objectArcWidth =
      Parameters.getInstance().dataset.cornerRadius.getValue();
//    Integer.getInteger("rap.sysview.dataset_object_arc_width", 0).intValue();

  /**
   * Arc height for diagram object.  This is used to determine how
   * "rounded" the corners of the object are.
   */
  private static final int _objectArcHeight =
      Parameters.getInstance().dataset.cornerRadius.getValue();
    //Integer.getInteger("rap.sysview.dataset_object_arc_height", 0).intValue();

  /**
   * Flag indicating whether to display the host name in the dataset object.
   */
  private static boolean _displayHostName =
      Parameters.getInstance().dataset.displayHostName.getValue();

  /**
   * Default beginning X location for the diagram object.
   */
  private static final int DATAMAP_X_START = 50;

  /**
   * Default beginning Y location for the diagram object.
   */
  private static final int DATAMAP_Y_START = 100;

  /**
   * First position for graphical object during drag.
   */
  private Point _firstPoint;

  /**
   * Last position of graphical object when dragging.
   */
  private Point _lastPoint;

  ////////////////////////
  // Data set information //
  ////////////////////////

  /**
   * Data type string.
   */
  private String _dataType;

  /**
   * Data dir string.
   */
  private String _dataDir;
  private String _dataDir1;
  private String _dataDir2;

  /**
   * Complete path to Host.
   */
  public String _host;

  /**
   * Host IP address.
   *   If _host is "local" or "localhost", the IP address is critical for
   *   resolving host ambiguity.
   */
  public String _hostIP;

  /**
   * Color to be used for drawing an outline around the dataset object
   * and for writing the text information.
   */
  private Color _outlineColor =
      Parameters.getInstance().dataset.outlineColor.getValue();
    //Color.getColor("rap.sysview.dataset_outline_color", Color.black);

  /**
   * Font to be used for writing the dataset text information.
   */
  private Font _font =
      Font.decode(Parameters.getInstance().dataset.fontName.getValue());
    //Font.getFont("rap.sysview.dataset_font", new Font("Dialog",
                                                      //Font.PLAIN, 12));

  //////////////////
  // Constructors //
  //////////////////

  /**
   * "Null" constructor.  This creates a DatasetObject object with
   * the default values.
   *
   * @param parent      the parent diagram for this object.
   */
  public DatasetObject(DiagramObject parent) {
    this(parent, "", "", "", 0, 0, DATAMAP_X_START, DATAMAP_Y_START,
         SysViewStatus.PRIORITY_HIGH, SysViewStatus.STATUS_DOWN);
  }


  /**
   * Creates a DatasetObject from a String read from an input file.  The
   * String must be of the form:
   *     <datatype>,<datadir>,<datamaphost>,<X loc>,<Y loc>,
   *     <priority>,<status>[[,<infoLink>],<description>]
   *
   * @param parent          the parent diagram for this object.
   * @param file_line       the line read from the input file.
   */
  public DatasetObject(DiagramObject parent, String file_line)
  {
    this(parent);

    StringTokenizer tokenizer = new StringTokenizer(file_line, ",");
    String token = null;

    token = tokenizer.nextToken();
    if (token == null) token = "true";
    onTop(Boolean.valueOf(token));
    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setDataType(token);
    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setDataDir(token);
    token = tokenizer.nextToken();
    if (token == null) token = "Unknown";
    setHost(token);
    token = tokenizer.nextToken();
    if (token == null) token = "0";
    setLateDataSecs(Integer.parseInt(token));
    token = tokenizer.nextToken();
    if (token == null) token = "0";
    setVeryLateDataSecs(Integer.parseInt(token));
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

    public DatasetObject(DiagramObject parent, DatasetConfig config)
    {
      this(parent);
      try
      {
        onTop( Boolean.valueOf( config.onTop ) );
        setDataType( config.dataType );
        setDataDir( config.dataDir );
        setHost( config.host );
        setLateReference( config.lateReference );
        setLateDataSecs(Integer.parseInt(config.lateDataSecs ));
        setVeryLateDataSecs(Integer.parseInt(config.veryLateDataSecs ));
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
        _logger.log(Level.SEVERE, "Can't configure Dataset Object in Diagram", t );
      }
    }


  /**
   * Creates a DatasetObject object with the given field values.
   *
   * @param parent            the DiagramObject parent diagram for this object
   * @param type              a String data type
   * @param dataDir           the String data dir
   * @param host              the String name of the dataset host
   * @param lateDataSecs      the integer time at which data are considered late
   * @param veryLateDataSecs  the integer time at which data are very late
   * @param x_loc             the integer dataset object X location
   * @param y_loc             the integer dataset object Y location
   * @param priority          the integer representing the dataset priority
   * @param status            the integer representing the dataset status
   */
  public DatasetObject(DiagramObject parent,
                      String type, String dataDir,
                      String host,
                      int lateDataSecs, int veryLateDataSecs,
                      int x_loc, int y_loc,
                      int priority, int status) {

    super(parent, x_loc, y_loc);
    _status = new DatasetStatus(this);
    setLateDataSecs(lateDataSecs);
    setVeryLateDataSecs(veryLateDataSecs);

    // Set the object values
    _dataType = type;
    setDataDir(dataDir);
    setHost(host);
    try {
      setPriority(priority);
      _status.setStatus(status);
    } catch (InvalidStatusException e) {
      e.printStackTrace();
      System.exit(0);
    }

    // the popup menu must be created after status is set
    addPopupMenuItems();

    // Determine the object's bounding box
    updateBoundingBox();
  }

  /**
   * Creates a new DatasetObject which is a copy of this DatasetObject
   * by calling the constructor and passing it its parent and string
   * representation. This is essentially the same mechanism used when
   * creating an object read from a file.
   *
   * @return   new SysViewObject which is a copy of this
   */
  public SysViewObject copy() {

    // make a new copy of this object
    DatasetObject copy = new DatasetObject(this.getParent(), this.toString());
    copy.setLateReference(this.getLateReference());
    copy.doLayout();
    
    return copy;
  }

  public Config makeConfig()
  {
    DatasetConfig config = new DatasetConfig();
    config.onTop = "" + this.onTop();
    config.dataType = "" + this.getDataType();
    config.dataDir = "" + this.getDataDir();
    config.host = "" + this.getHost();
    config.lateReference = "" + this.getLateReference();
    config.lateDataSecs = "" + this.getLateDataSecs();
    config.veryLateDataSecs = "" + this.getVeryLateDataSecs();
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
  protected void addPopupMenuItems()
  {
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
   * Draws the dataset object on the given graphic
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

    // Label the rectangle with the dataset information

    g.setColor(_outlineColor);
    g.setFont(_font);

    FontMetrics font_metrics = g.getFontMetrics();

    g.drawString(_dataDir1,
                 _location.x - font_metrics.stringWidth(_dataDir1) / 2,
                 _location.y - (font_metrics.getHeight() / 2) - 2);
    g.drawString(_dataDir2,
                 _location.x - font_metrics.stringWidth(_dataDir2) / 2,
                 _location.y + (font_metrics.getHeight() / 2));
    if (_displayHostName)
    {
      g.drawString(_host,
		   _location.x - font_metrics.stringWidth(_host) / 2,
		   _location.y + (int)(font_metrics.getHeight() * 1.5));
    }
  }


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

  //////////////////////
  // Printing methods //
  //////////////////////

  /**
   * Returns a string representation of the DatasetObject object.  This
   * is the string which must be written to the file representing the
   * SysView diagram.
   *
   * @return       string representation of object.
   */
  public String toString() {
    return (SysViewObject.FILE_DATASET_STRING + " " + super.toString() + ","
            + _dataType + "," + _dataDir + "," + getHost() + ","
            + getLateDataSecs() + "," + getVeryLateDataSecs() + ","
            + _location.x + "," + _location.y + ","
            + getPriorityString() + "," + getStatusString() + ","
            + getInfoLink() + ",\"" + encodeNL(getDescription()) + "\"");
  }

  /**
   * Shows the current object information.
   */
  public void showInfo(JFrame frame) {
    InfoDialog showInfoDialog = new InfoDialog(frame, this);
    showInfoDialog.setVisible(true);
  }

  // Edit the current object definition
  public void editObj(JFrame frame) {
    // Create the appropriate popup
    DatasetPopup popup =
      new DatasetPopup(this,
                       frame,
                       "Edit Dataset",
                       getCanvas(),
                       false);
    
    popup.createEditWindow(100, 150);
    popup.setDataFields();
    popup.setVisible(true);
    doLayout();
  }


  /////////////////////////////////
  // Event handler Inner Classes //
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
  } // end of PopupMenuListener inner class


  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Updates the internal bounding box information based on the
   * object's current location and size.
   */
  private void updateBoundingBox()
  {
    _boundingBox.setBounds(_location.x - _objectWidth / 2,
                           _location.y - _objectHeight / 2,
                           _objectWidth, _objectHeight);
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Sets the data type to the given value.
   *
   * @param type     new data type.
   */
  public void setDataType(String type)
  {
    _dataType = type;
    addConfigurableInfo( KEY_DATA_TYPE, type );
  }  // end of setDataType()


  /**
   * Sets the data dir to the given value.
   *
   * @param datadir     new data dir
   */
  public void setDataDir(String datadir)
  {
    _dataDir = datadir;
    addConfigurableInfo( KEY_DIR, datadir );

    // If necessary, update the _objectWidth
    // to accomodate the string width.
    // Since the current display format, given
    // a datadir == "dd1/dd2/dd3", is
    //    dd1/dd2/
    //       dd3
    // we will accomodate the larger of the 2 strings.

    int ndx = datadir.lastIndexOf('/');
    if (ndx > 1) // ignore if first char
    {
      // find '/' closest to center, break there
      int half = datadir.length() / 2;
      int pos = half;
      for (int ii = 0; ii < half; ii++) {
        if (datadir.charAt(half + ii) == '/') {
          pos = half + ii;
          break;
        }
        if (datadir.charAt(half - ii) == '/') {
          pos = half - ii;
          break;
        }
      }
      _dataDir1 = datadir.substring(0, pos+1);
      _dataDir2 = datadir.substring(pos+1);
    } else {
      _dataDir1 = datadir;
      _dataDir2 = "";
    }
  }

  /**
   * Sets the host name to the given value and sets the host IP address to the
   * host's IP address.
   *
   * @param host  the String name of the new process host
   */
  public void setHost(String host) {

    addConfigurableInfo( KEY_DATA_HOST, host );

    // Check the host name
    if (host == null) {
      return;
    }

    // Set the host path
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
        _hostIP = InetAddress.getByName(getHostName()).getHostAddress();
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
   * Returns the resolved host IP address if known, or determines the IP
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

  /////////////////////////////
  // Status accessor methods //
  /////////////////////////////

  /**
   * Gets the type of time to check to verify whether data are considered to be late.
   *
   * @return the String indicating which time type to use as a reference for lateness
   */
  public String getLateReference()
  {
    return ((DatasetStatus)_status).getLateReference();
  }

  /**
   * Sets the type of time to check to verify whether data are considered to be late.
   *
   * @param lateReference  the String indicating which time type to use as a reference for lateness
   */
  public void setLateReference(String lateReference ) {
    ((DatasetStatus)_status).setLateReference(lateReference);
    addConfigurableInfo( KEY_LATE_REFERENCE, lateReference );
  }

  /**
   * Gets the time after which data is considered to be late.
   *
   * @param  secs  the integer number of seconds after which data is late
   */
  public int getLateDataSecs()
  {
    return ((DatasetStatus)_status).getLateDataSecs();
  }

  /**
   * Sets the time after which data is considered to be late.
   *
   * @param  secs  the integer number of seconds after which data is late
   */
  public void setLateDataSecs(int secs) {
    ((DatasetStatus)_status).setLateDataSecs(secs);
    addConfigurableInfo( KEY_LATE_DATA_SECS, new Integer( secs ) );
  }

  /**
   * Gets the time after which data is considered to be very late.
   *
   * @param  secs  the integer number of seconds after which data is very late
   */
  public int getVeryLateDataSecs()
  {
    return ((DatasetStatus)_status).getVeryLateDataSecs();
  }

  /**
   * Sets the time after which data is considered to be very late.
   *
   * @param  secs  the integer number of seconds after which data is very late
   */
  public void setVeryLateDataSecs(int secs)
  {
    ((DatasetStatus)_status).setVeryLateDataSecs(secs);
    addConfigurableInfo( KEY_VERY_LATE_DATA_SECS, new Integer( secs ) );
  }

  /**
   * Method to lay out this component once the graphics peer
   * has been created. This method should be called by the
   * overriden <code>doLayout</code> method in the SysViewCanvas
   * <code>Component</code> so that the objects are sized properly
   * just prior to being drawn.
   */
  public void doLayout() {
    adjustObjWidth(_dataDir1);
    adjustObjWidth(_dataDir2);
  }

  /**
   * Adjust (if necessary) the _objectWidth
   * to accomodate the displayable string
   * parameter
   *
   * @param str		displayable string
   */
  protected void adjustObjWidth(String str)
  {
    //    FontMetrics font_metrics = getCanvas().getGraphics().getFontMetrics();
    JPanel c = getCanvas();
    if( c == null) {
      System.err.println("In DatasetObject.adjustObjWidth() with no Canvas");
    } else {
      Graphics g = c.getGraphics();
      if( g == null) {
        System.err.println("In DatasetObject.adjustObjWidth() with no Graphics");
      } else {
        try {
          FontMetrics font_metrics = g.getFontMetrics();
          if (_objectWidth < (font_metrics.stringWidth(str) +10)) {
            _objectWidth = font_metrics.stringWidth(str) +10;
          }
        } finally {
          g.dispose();
        }
      }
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

    updateBoundingBox();
  }

  /**
   * Set the object's X location.
   *
   * @param x_loc      the object's new X location.
   */
  public void setXLocation(int x_loc)
  {
    super.setXLocation(x_loc);

    updateBoundingBox();
  }

  /**
   * Set the object's Y location.
   *
   * @param y_loc       the object's new Y location.
   */
  public void setYLocation(int y_loc)
  {
    super.setYLocation(y_loc);

    updateBoundingBox();
  }

  /**
   * Returns the Data type.
   *
   * @return     the data type.
   */
  public String getDataType()
  {
    return(_dataType);
  }

  /**
   * Returns the data directory.
   *
   * @return     the data dir
   */
  public String getDataDir()
  {
    return(_dataDir);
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
    return fullName + getHostName() + "=" + getDataDir();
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
   *                true sets the object's status to STATUS_DOWN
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

}










