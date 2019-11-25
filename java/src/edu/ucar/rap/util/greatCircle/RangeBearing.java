// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * RangeBearing
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util.greatCircle;

/*
 * RangeBearing is a double representation of a range/bearing.
 */

public class RangeBearing {

  protected double _range;
  protected double _bearing;

  public RangeBearing() {
    _range = 0.0;
    _bearing = 0.0;
  }

  public RangeBearing(double range, double bearing) {
    _range = range;
    _bearing = bearing;
  }

  public double getBearing() {
      return _bearing;
  }

  public double getRange() {
      return _range;
  }

  /**
   * Sets the range
   *
   * @param range the double value of range to set
   */
  public void setRange(double range) {
    _range = range;
  }

  /**
   * Sets the bearing
   *
   * @param bearing the double value of bearing to set
   */
  public void setBearing(double bearing) {
    _bearing = bearing;
  }

}



