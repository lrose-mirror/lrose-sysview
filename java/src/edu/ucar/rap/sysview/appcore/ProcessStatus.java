// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcessStatus
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.Color;
import java.util.Date;
import edu.ucar.rap.sysview.extensions.*;
import java.util.*;

import edu.ucar.rap.sysview.params.Parameters;

/**
 * ProcessStatus is a derived class for handling status and priority for
 * ProcessObjects. This class implements the abstract behavior of the
 * SysViewStatus class to provide Process-specific behavior.
 *
 * @version     1.0 25 Jan 2001
 * @author      Arnaud Dumont
 */
public class ProcessStatus extends SysViewStatus {

  /**
   * Raw Status value strings. These are the strings that are shown in the
   * info dialog.
   */
  public static final String RAW_STATUS_OK_STRING = "PROCESS_STATUS_OKAY";
  public static final String RAW_STATUS_DOWN_STRING = "PROCESS_STATUS_DOWN";
  public static final String RAW_STATUS_LATE_STRING = "PROCESS_STATUS_LATE";

  /**
   * Colors to use when rendering the ProcessObject under different statuses
   */

  private Color _statusOkayColor =
    Parameters.getInstance().process.okColor.getValue();
  private Color _statusDownColor =
    Parameters.getInstance().process.downColor.getValue();
  private Color _statusLateColor =
    Parameters.getInstance().process.lateRegColor.getValue();
  private Color _statusDisabledColor =
    Parameters.getInstance().process.disabledColor.getValue();
  private Color _statusInvalidColor =
    Parameters.getInstance().process.statusInvalidColor.getValue();

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Default no-args constructor should never be called.
   */
  private ProcessStatus()
  {
  }

  /**
   * Constructor which sets the process to which this status refers and sets the
   * default priority to high.
   */
  public ProcessStatus(ProcessObject process)
  {
    super.setMonitoredObject( process );
    try
    {
      setPriority( PRIORITY_HIGH );
    }
    catch( Throwable t )
    {
      System.out.println( "ERROR" + t ); //TO DO - Unify logging
    }
    _rawStatus = RAW_STATUS_DOWN;
  }

  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Sets the object's status to enabled or disabled, depending on the value of
   * the boolean argument.
   *
   * @param  state  a boolean value where:
   *         true sets the object's raw status to RAW_STATUS_DOWN (the default)
   *                                and the status to STATUS_DOWN (the default)
   *         false sets both of the object's statuses to STATUS_DISABLED
   */
  public void setEnabled(boolean state) {
    _rawStatus     = (state)?RAW_STATUS_DOWN:STATUS_DISABLED;
    _graphicStatus = (state)?STATUS_DOWN:STATUS_DISABLED;
  }

  /**
   * Updates the rawStatus based on the results of a data mapper query, then
   * determines the graphicStatus from the rawStatus and priority.
   *
   * @param  info  an Object containing DatamapInfo or a DatamapInfoList
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   * @see edu.ucar.rap.util118.ProcmapInfoList
   */
  public void updateStatus(Vector info)
  {
    // If the object is disabled, return without doing a thing
    if (!isEnabled()) {
      return;
    }

    getMonitoredObject().getQueryStrategy().updateStatus( this, info );
  }

  /***********************************************
   * Sets the graphic status of this status object based on its raw status
   */
  protected void setGraphicStatus() {
    switch (_rawStatus) {
      case STATUS_DISABLED:
        _graphicStatus = STATUS_DISABLED;
        break;

     case RAW_STATUS_OK:
        _graphicStatus = STATUS_OK;
        break;

      case RAW_STATUS_LATE:
        _graphicStatus = STATUS_IMPAIRED;
        break;

      case RAW_STATUS_DOWN:
        _graphicStatus = STATUS_DOWN;
        break;

      default:
        _graphicStatus = STATUS_DOWN;
        break;
    }
  }

  /***********************************************
   * Gets the raw status of this ProcessObject as a String.
   *
   * @return  the String representing the _rawStatus member variable
   */
  public String getRawStatusString() {
    switch(_rawStatus) {
      case STATUS_DISABLED:
        return STATUS_DISABLED_STRING;

      case RAW_STATUS_OK:
        return RAW_STATUS_OK_STRING;

      case RAW_STATUS_DOWN:
        return RAW_STATUS_DOWN_STRING;

      case RAW_STATUS_LATE:
        return RAW_STATUS_LATE_STRING;

      default :
        return new String("*** INVALID RAW STATUS ***");
    }
  }

  /***********************************************
   * Gets the the color with which to render the SysViewObject. The color is
   * a function of the graphic status.
   *
   * @return  the Color to use to render the object.
   */
  public Color getStatusColor() {
    switch(_graphicStatus) {
      case STATUS_OK:
        return _statusOkayColor;

      case STATUS_IMPAIRED:
        return _statusLateColor;

      case STATUS_DOWN:
        return _statusDownColor;

      case STATUS_DISABLED:
        return _statusDisabledColor;

      default :
        return _statusInvalidColor;
    }
  }

  /***********************************************
   * Gets the status of this SysViewStatus used to determine the status of its
   * parent diagram. Maps the possible process status values to one of the four
   * basic status states supported by the diagram object.
   *
   * @return  the int value of the object's status, one of the following:
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DISABLED
   * @see edu.ucar.rap.sysview.SysViewStatus#STATUS_DOWN
   */
  public int getDiagramStatus() {
    switch (_rawStatus) {
      case STATUS_DISABLED:
        return STATUS_DISABLED;

      case RAW_STATUS_OK:
        return STATUS_OK;

      case RAW_STATUS_LATE:
        return STATUS_IMPAIRED;

      case RAW_STATUS_DOWN:
        return STATUS_DOWN;

      default:
        return STATUS_DOWN;
    }
  }

  public ProcessObject getProcess() {
    return (ProcessObject)getMonitoredObject();
  }

}






