// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DatasetStatus
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.util.Vector;

import edu.ucar.rap.sysview.params.Parameters;

/**
 * DatasetStatus is a derived class for handling status and priority for
 * DatasetObjects. This class implements the abstract behavior of the
 * SysViewStatus class to provide Dataset-specific behavior.
 *
 * @version     1.0 25 Jan 2001
 * @author      Arnaud Dumont
 */
public class DatasetStatus extends SysViewStatus {

  /**
   * Raw Status value strings. These are the strings that are shown in the
   * info dialog.
   */
  public static final String RAW_STATUS_OK_STRING = "DATASET_STATUS_OKAY";
  public static final String RAW_STATUS_DOWN_STRING = "DATASET_STATUS_DOWN";
  public static final String RAW_STATUS_NO_DATA_STRING
    = "DATASET_STATUS_NO_DATA";
  public static final String RAW_STATUS_LATE_DATA_STRING
    = "DATASET_STATUS_LATE_DATA";
  public static final String RAW_STATUS_VERY_LATE_DATA_STRING
    = "DATASET_STATUS_VERY_LATE_DATA";

  /**
   * Number of msecs to wait before Data Mapper data is "late" or "very late."
   */
  private String _lateReference =
    Parameters.getInstance().dataset.defaultLateReference.getValue(); 
  private int _lateDataSecs =
      Parameters.getInstance().dataset.defaultLateSecs.getValue();
  private int _veryLateDataSecs =
        Parameters.getInstance().dataset.defaultVeryLateSecs.getValue();

  /**
   * Colors to use when rendering the DatasetObject under different statuses
   */

  private Color _statusOkColor =
      Parameters.getInstance().dataset.okColor.getValue();
  private Color _statusDownColor =
        Parameters.getInstance().dataset.downColor.getValue();
  private Color _statusNoDataColor =
    Parameters.getInstance().dataset.noDataColor.getValue();
  private Color _statusLateDataColor =
    Parameters.getInstance().dataset.lateColor.getValue();
  private Color _statusVeryLateDataColor =
    Parameters.getInstance().dataset.veryLateColor.getValue();
  private Color _statusDisabledColor =
    Parameters.getInstance().dataset.disabledColor.getValue();
  private Color _statusInvalidColor =
    Parameters.getInstance().dataset.statusInvalidColor.getValue();

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Default no-args constructor should never be called.
   */
  private DatasetStatus()
  {
  }

  /**
   * Constructor which sets the dataset to which this status refers and sets the
   * default priority to high.
   */
  public DatasetStatus(DatasetObject dataset)
  {
    super.setMonitoredObject( dataset );
    _priority = PRIORITY_HIGH;
    _rawStatus = RAW_STATUS_NO_DATA;
  }

  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Sets the object's statuses to enabled or disabled, depending on the value
   * of the boolean argument.
   *
   * @param  state  a boolean value where:
   *         true sets the object's raw status to RAW_STATUS_NO_DATA (default)
   *                   the object's graphic status to STATUS_DOWN (default)
   *         false sets both of the object's statuses to STATUS_DISABLED
   */
  public void setEnabled(boolean state) {
    _rawStatus     = (state)?RAW_STATUS_NO_DATA:STATUS_DISABLED;
    _graphicStatus = (state)?STATUS_DOWN:STATUS_DISABLED;
  }

  /**
   * updates the rawStatus based on the results of a data mapper query, then
   * determines the graphicStatus from the rawStatus and priority.
   *
   * @param  info  an Object containing DatamapInfo or a DatamapInfoList
   *
   * @see edu.ucar.rap.util118.DatamapInfo
   * @see edu.ucar.rap.util118.DatamapInfoList
   */
  public void updateStatus(Vector info) {

    // If the object is disabled, return without doing a thing
    if (!isEnabled()) {
      return;
    }

    getMonitoredObject().getQueryStrategy().updateStatus( this, info );
  }

  /**
   * Sets the graphic status of this status object based on its raw status
   */
  protected void setGraphicStatus() {
    switch (_rawStatus) {
      case STATUS_DISABLED:
        _graphicStatus = STATUS_DISABLED;
        break;

      case RAW_STATUS_DOWN:
        _graphicStatus = STATUS_DOWN;
        break;

      case RAW_STATUS_NO_DATA:
        if (_priority == PRIORITY_LOW) {
          _graphicStatus = STATUS_IMPAIRED;
        } else {
          _graphicStatus = STATUS_DOWN;
        }
        break;

      case RAW_STATUS_LATE_DATA:
        _graphicStatus = STATUS_IMPAIRED;
        break;

      case RAW_STATUS_VERY_LATE_DATA:
        _graphicStatus = STATUS_DOWN;
        break;

      case RAW_STATUS_OK:
        _graphicStatus = STATUS_OK;
        break;

      default :
        _graphicStatus = STATUS_DOWN;
    }
  }

  /**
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

      case RAW_STATUS_NO_DATA:
        return RAW_STATUS_NO_DATA_STRING;

      case RAW_STATUS_LATE_DATA:
        return RAW_STATUS_LATE_DATA_STRING;

      case RAW_STATUS_VERY_LATE_DATA :
        return RAW_STATUS_VERY_LATE_DATA_STRING;

      default :
        return new String("*** INVALID RAW STATUS ***");
    }
  }

  /**
   * Gets the the color with which to render the DatasetObject. The color is
   * a function of the raw status.
   *
   * @return  the Color to use to render the object.
   */
  public Color getStatusColor() {
    switch(_rawStatus) {
      case STATUS_DISABLED:
        return _statusDisabledColor;

      case RAW_STATUS_OK:
        return _statusOkColor;

      case RAW_STATUS_NO_DATA:
        return _statusNoDataColor;

      case RAW_STATUS_LATE_DATA:
        return _statusLateDataColor;

      case RAW_STATUS_VERY_LATE_DATA:
        return _statusVeryLateDataColor;

      case RAW_STATUS_DOWN:
        return _statusDownColor;

      default:
        return _statusInvalidColor;
    }
  }

  /**
   * Gets the status of this SysViewStatus object used to determine the status
   * of its parent diagram. Maps the possible dataset status values to one of
   * the four basic status states supported by the diagram object.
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

      case RAW_STATUS_DOWN:
        return STATUS_DOWN;

      case RAW_STATUS_NO_DATA:
        if (_priority == PRIORITY_LOW) {
          return STATUS_IMPAIRED;
        } else {
          return STATUS_DOWN;
        }

      case RAW_STATUS_LATE_DATA:
        return STATUS_IMPAIRED;

      case RAW_STATUS_VERY_LATE_DATA:
        return STATUS_DOWN;

      case RAW_STATUS_OK:
        return STATUS_OK;

      default :
        return STATUS_DOWN;
    }
  }

  /**
   * Gets the type of time to use as a reference when considering whether data are late. This should
   * be one of IMapInfoConst.KEY_LAST_REG_TIME or IMapInfoConst.KEY_LASTEST_TIME.
   * @see IMapInfoConst#KEY_LAST_REG_TIME The last registration time
   * @see IMapInfoConst#KEY_LATEST_TIME The latest data's time
   * @return the String key into the DataMapInfo object which points to the time
   */
  public String getLateReference() {
    return _lateReference;
  }

  /**
   * Sets the type of time to use as a reference when considering whether data are late. This should
   * be one of IMapInfoConst.KEY_LAST_REG_TIME or IMapInfoConst.KEY_LASTEST_TIME.
   * @see IMapInfoConst#KEY_LAST_REG_TIME The last registration time
   * @see IMapInfoConst#KEY_LATEST_TIME The latest data's time
   * @param  lateReference  the String key into the DataMapInfo object which points to the time
   */
  public void setLateReference(String lateReference) {
    _lateReference = lateReference;
  }

  /**
   * Gets the time after which data is considered to be late.
   *
   * @param  secs  the integer number of seconds after which data is late
   */
  public int getLateDataSecs() {
    return _lateDataSecs;
  }

  /**
   * Sets the time after which data is considered to be late.
   *
   * @param  secs  the integer number of seconds after which data is late
   */
  public void setLateDataSecs(int secs) {
    _lateDataSecs = secs;
  }

  /**
   * Gets the time after which data is considered to be very late.
   *
   * @param  secs  the integer number of seconds after which data is very late
   */
  public int getVeryLateDataSecs() {
    return _veryLateDataSecs;
  }

  /**
   * Sets the time after which data is considered to be very late.
   *
   * @param  secs  the integer number of seconds after which data is very late
   */
  public void setVeryLateDataSecs(int secs) {
    _veryLateDataSecs = secs;
  }

  public int getRawStatus() {
    return _rawStatus;
  }

  public DatasetObject getDataSet() {
    return (DatasetObject) getMonitoredObject();
  }

}











