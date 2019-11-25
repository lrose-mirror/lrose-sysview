// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewStatus
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.Color;
import java.util.*;
import java.util.logging.*;

/**
 * SysViewStatus is the abstract base class for all classes which handle
 * status and priority for SysViewObjects. This class provides a common
 * interface and allows different strategies for determining the text, color,
 * and image representations of the status of an object.
 *
 * @version     1.0 19 Jan 2001
 * @author      Arnaud Dumont
 */
public abstract class SysViewStatus
{
  /**
   * Raw Status values. Used by getRawStatusString()
   * NOTE: confusion exists! raw status vs status vs graphics status !?!?!?!
   */
  public static final int RAW_STATUS_OK             = 500;
  public static final int RAW_STATUS_DOWN           = 501;
  public static final int RAW_STATUS_NO_DATA        = 502; // datasetStatus
  public static final int RAW_STATUS_LATE           = 509; // processStatus (changed the number)

  public static final int RAW_STATUS_LATE_DATA      = 503;
  public static final int RAW_STATUS_VERY_LATE_DATA = 504;

  /**
   * Possible Status values  //graphic status is set to one of these numbers????
   */
  public static final int STATUS_OK = 100;
  public static final int STATUS_IMPAIRED = 101;
  public static final int STATUS_DOWN = 102;
  public static final int STATUS_DISABLED = 103;

  /**
   * Status value strings.
   */
  public static final String STATUS_OK_STRING = "STATUS_OKAY";
  public static final String STATUS_IMPAIRED_STRING = "STATUS_IMPAIRED";
  public static final String STATUS_DOWN_STRING = "STATUS_DOWN";
  public static final String STATUS_DISABLED_STRING = "STATUS_DISABLED";

  /**
   * Possible Priority values
   */
  public static final int PRIORITY_NONE = 200;
  public static final int PRIORITY_LOW = 201;
  public static final int PRIORITY_MEDIUM = 202;
  public static final int PRIORITY_HIGH = 203;
  public static final int PRIORITY_EXTREME = 204;

  /**
   * Priority value strings.  These are the strings that are used in the ASCII
   * diagram files for the priority level.
   */
  public static final String PRIORITY_NONE_STRING = "PRIORITY_NONE";
  public static final String PRIORITY_LOW_STRING = "PRIORITY_LOW";
  public static final String PRIORITY_MEDIUM_STRING = "PRIORITY_MEDIUM";
  public static final String PRIORITY_HIGH_STRING = "PRIORITY_HIGH";
  public static final String PRIORITY_EXTREME_STRING = "PRIORITY_EXTREME";

  /**
   * The logger for the class
   */

  private static Logger _logger = Logger.getLogger(SysViewStatus.class.getName());

  /**
   * The object's graphic status. This is the source of text, color, and Image
   * representations of the status. This is initialized to STATUS_DOWN while
   * awaiting the first query of the data mapper.
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED
   */
  protected int _graphicStatus = STATUS_DOWN;

  /**
   * The object's raw status. This is the status which is returned from the
   * query mappers. It must be interpreted along with the priority to determine
   * the graphic status. This data member is initialized to STATUS_DOWN while
   * awaiting the first query of the data mapper.
   *
   * @see edu.ucar.rap.sysview.ProcessStatus#RAW_STATUS_OK
   * @see edu.ucar.rap.sysview.ProcessStatus#RAW_STATUS_DOWN
   * @see edu.ucar.rap.sysview.ProcessStatus#RAW_STATUS_LATE
   */

  protected int _rawStatus = RAW_STATUS_NO_DATA;

  protected TreeMap _statusInfo = null;

  /**
   * The object's priority.  The priority is used when determining
   * the status of a composite object based on its children's statuses.
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_NONE
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_LOW
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_MEDIUM
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_HIGH
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_EXTREME
   */
  protected int _priority = PRIORITY_NONE;

  protected MonitoredObject monitoredObject = null;

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Default no-args constructor.
   */
  protected SysViewStatus() {}

  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Updates the status based on the results of a data or proc map query and
   * the current priority. This method must be implemented in the derived
   * classes so that the raw and graphic status are set correctly.
   *
   * @param  info  an Object containing DatamapInfo, DatamapInfoList,
   *                                    ProcMapInfo, or ProcMapInfoList
   */
  public abstract void updateStatus(Vector info);

  /**
   * Sets the object's status to enabled or disabled, depending on the value of
   * the boolean argument. This method should be overriden in any derived
   * classes which have a raw status needing to be changed.
   *
   * @param  state  a boolean value where:
   *                true sets the object's status to STATUS_OK
   *                false sets the object's status to STATUS_DISABLED
   */
  public void setEnabled(boolean state) {
    _graphicStatus = (state)?STATUS_OK:STATUS_DISABLED;
  }

  /**
   * Gets the status of this SysViewStatus. This method may be overriden
   * in the derived classes.
   *
   * @return  the int value of the object's status
   */
  public int getStatus() {
    return _graphicStatus;
  }

  /**
   * Set the graphics status based on the raw status and maybe the priority.
   */
  protected abstract void setGraphicStatus();


  /**
   * Sets the status of this SysViewStatus.
   *
   * @param  status  an int to be assigned to the _graphicStatus member variable
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED
   * @exception InvalidStatusException
   *            if an invalid status value is given.
   */
  public void setStatus(int status) throws InvalidStatusException {

    if (status != STATUS_OK &&
	status != STATUS_IMPAIRED &&
	status != STATUS_DOWN &&
	status != STATUS_DISABLED) {
      throw(new InvalidStatusException(status));
    } else {
      _graphicStatus = status;
    }
  }

  protected void setRawStatus( int status )
  {
    _rawStatus = status;
  }

  /**
   * Set the status of this SysViewStatus based on the given status string.
   *
   * @param status_string    the object's status.
   *
   * @see edu.ucar.rap.sysview.SysViewObject#STATUS_OK_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#STATUS_IMPAIRED_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#STATUS_DOWN_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#STATUS_DISABLED_STRING
   * @exception InvalidStatusException
   *            if the given string does not represent a valid status value.
   */
  public void setStatus(String status) throws InvalidStatusException {
    _graphicStatus = stringToStatus(status);

    // If the status is STATUS_DISABLED, tell the object that it is disabled,
    // so that it will set its raw status, change its image, etc.
    if (_graphicStatus == STATUS_DISABLED) {
      setEnabled(false);
    }
  }

  /**
   * Gets the status of this SysViewStatus used to determine the status of its
   * parent diagram. This method must be implemented in the derived class to
   * map its possible status values to one of the four basic status states
   * supported by the diagram object.
   *
   * @return  the int value of the object's status, one of the following:
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN
   */
  public abstract int getDiagramStatus();

  /**
   * Gets the enabled or disabled status of the object
   *
   * @return  false if the status is STATUS_DISABLED, true otherwise
   */
  public boolean isEnabled() {
    return (_graphicStatus != STATUS_DISABLED);
  }

  /**
   * Gets the graphic status as a String. This method may be overriden in the
   * derived classes to return the raw status string instead.
   *
   * @return  the String representation of the object's status
   */
  public String getStatusString() {
    try {
      return statusToString(_graphicStatus);
    } catch (InvalidStatusException e) {
      //e.printStackTrace();
      _logger.log(Level.WARNING, "SysViewStatus.getStatusString()", e);

      //System.exit(0); ??????????!!!!!!!!!!!!!!?????????????!!!!!!!!!!??????????!!!!!!!
      return "Unknown";
    }
  }

  /**
   * get the monitored object.
   */
  public MonitoredObject getMonitoredObject()
  {
    return monitoredObject;
  }

  public void setMonitoredObject( MonitoredObject mo )
  {
    monitoredObject = mo;
  }

  /***********************************************
   * Gets the raw status of this ProcessObject as a String.
   *
   * @return  the String representing the _rawStatus member variable
   */
  public String getRawStatusString()
  {
    return new String("*** INVALID RAW STATUS ***");
  }

  /**
   * Gets the the color with which to render the SysViewObject. The color is
   * a function of the graphic status, raw status, and/or priority. This method
   * must be implemented in the derived classes that wish to use it.
   *
   * @return  a Color object representing the status
   */
  public Color getStatusColor() { return null; }

  /**
   * Sets the priority of this SysViewStatus.
   *
   * @param  priority  an int to be assigned to the _priority member variable
   *
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_NONE
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_LOW
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_MEDIUM
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_HIGH
   * @see edu.ucar.rap.sysview.SysViewStatus#PRIORITY_EXTREME
   * @exception InvalidPriorityException
   *            if an invalid priority value is given.
   */
  public void setPriority(int priority) throws InvalidPriorityException {

    if (priority != PRIORITY_NONE &&
	priority != PRIORITY_LOW &&
	priority != PRIORITY_MEDIUM &&
	priority != PRIORITY_HIGH &&
	priority != PRIORITY_EXTREME) {
      throw(new InvalidPriorityException(priority));
    } else {
      _priority = priority;
    }
  }

  /**
   * Set the priority of this SysViewStatus based on the given priority string.
   *
   * @param priority_string    the object's priority.
   *
   * @see edu.ucar.rap.sysview.SysViewObject#PRIORITY_NONE_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#PRIORITY_LOW_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#PRIORITY_MEDIUM_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#PRIORITY_HIGH_STRING
   * @see edu.ucar.rap.sysview.SysViewObject#PRIORITY_EXTREME_STRING
   * @exception InvalidPriorityException
   *            if the given string does not represent a valid priority value.
   */
  public void setPriority(String priority) throws InvalidPriorityException {
    _priority = stringToPriority(priority);
  }

  /**
   * Gets the priority of this SysViewStatus.
   *
   * @return  the int value of the _priority member variable
   */
  protected int getPriority() {
    return _priority;
  }

  /**
   * Gets the priority of this SysViewStatus as a String.
   *
   * @return  the String representing the _priority member variable
   * @exception InvalidPriorityException
   *            if _priority is an invalid priority.
   */
  public String getPriorityString() {
    try {
      return priorityToString(_priority);
    } catch (InvalidPriorityException e) {
      //e.printStackTrace();
      _logger.log(Level.WARNING, "SysViewStatus.getPriorityString()", e);

      //System.exit(0); ???????????????!!!!!!!!!!!!!!!!!?????????????!!!!!!!!!!!!!
      return "Unknown";
    }
  }

  public TreeMap getStatusInfo()
  {
    return _statusInfo;
  }

  public void setStatusInfo( TreeMap info )
  {
    _statusInfo = info;
  }

  /////////////////////
  // Utility Methods //
  /////////////////////

  /**
   * Converts a priority int value to its string equivalent.
   *
   * @param  priority  the int priority level to convert
   *
   * @return the String equivalent of the priority level
   * @exception InvalidPriorityException
   *            if an invalid priority value is given.
   */
  public static String priorityToString(int priority)
       throws InvalidPriorityException {

    switch (priority) {
      case PRIORITY_NONE:
        return PRIORITY_NONE_STRING;

      case PRIORITY_LOW:
        return PRIORITY_LOW_STRING;

      case PRIORITY_MEDIUM:
        return PRIORITY_MEDIUM_STRING;

      case PRIORITY_HIGH:
        return PRIORITY_HIGH_STRING;

      case PRIORITY_EXTREME:
        return PRIORITY_EXTREME_STRING;

      default:
        _logger.warning("SysViewStatus.priorityToString() invalid priority " + priority);

    }

    throw(new InvalidPriorityException(priority));
  }


  /**
   * Converts a priority string to its value.
   *
   * @param  priority_string  the String priority to convert
   *
   * @return the int representing the priority level for the given string
   * @exception InvalidPriorityException
   *            if the string given does not represent a valid priority string.
   */
  public static int stringToPriority(String priority_string)
       throws InvalidPriorityException {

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

  /**
   * Converts a status int value to its string equivalent.
   *
   * @param  status  the int status level to convert
   *
   * @return the String equivalent of the status level
   * @exception InvalidStatusException
   *            if an invalid status value is given.
   */
  public static String statusToString(int status)
       throws InvalidStatusException {

    switch (status) {
      case STATUS_OK:
        return STATUS_OK_STRING;

      case STATUS_IMPAIRED:
        return STATUS_IMPAIRED_STRING;

      case STATUS_DOWN:
        return STATUS_DOWN_STRING;

      case STATUS_DISABLED:
        return STATUS_DISABLED_STRING;

      default:
      _logger.warning("SysViewStatus.statusToString() invalid status " + status);

    }

    throw(new InvalidStatusException(status));
  }

  /**
   * Converts a status string to its value.
   *
   * @param  status_string  the String status to convert
   *
   * @return the int representing the status level for the given string
   * @exception InvalidStatusException
   *            if the string given does not represent a valid status string.
   */
  public static int stringToStatus(String status_string)
       throws InvalidStatusException {

    if (status_string.equals(STATUS_OK_STRING))
      return STATUS_OK;

    if (status_string.equals(STATUS_IMPAIRED_STRING))
      return STATUS_IMPAIRED;

    if (status_string.equals(STATUS_DOWN_STRING))
      return STATUS_DOWN;

    if (status_string.equals(STATUS_DISABLED_STRING))
      return STATUS_DISABLED;

    throw(new InvalidStatusException(status_string));
  }

}










