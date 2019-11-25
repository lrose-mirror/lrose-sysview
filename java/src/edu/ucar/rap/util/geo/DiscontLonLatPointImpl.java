// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * LonLatPoint
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util.geo;

/*
 * DiscontLonLatPointImpl is a double representation of a lon/lat point.
 * The point has an optional ID associated with it.
 */

public class DiscontLonLatPointImpl extends LonLatPoint implements DiscontLonLatPoint
{

  private boolean _endOfSegment;

  public DiscontLonLatPointImpl()
  {
  }

  public DiscontLonLatPointImpl(double lon, double lat, boolean endOfSegment )
  {
    super( lon, lat );
    _endOfSegment = endOfSegment;
  }

  public DiscontLonLatPointImpl(float lon, float lat, boolean endOfSegment )
  {
    super( lon, lat );
    _endOfSegment = endOfSegment;
  }

  public boolean isEndOfSegment()
  {
    return _endOfSegment;
  }

  /**
   * Set the flag showing if this is the end of the segment
   *
   * @param endOfSegment
   */
  public void setEndOfSegment( boolean endOfSegment )
  {
    _endOfSegment = endOfSegment;
  }


  public String toString()
  {
    return super.toString() + " EndOfSegment = " + _endOfSegment;
  }

  
}



