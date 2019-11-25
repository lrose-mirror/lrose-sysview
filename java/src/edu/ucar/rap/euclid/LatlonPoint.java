// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:17:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;


/********************************************************************
 * Class representing a lat/lon location
 *
 * @author Nancy Rehak
 */

public class LatlonPoint
{
  ////////////////////
  // Public members //
  ////////////////////

  /**
   * Point latitude.
   */

  public double lat;

  /**
   * Point longitude.
   */

  public double lon;


  //////////////////
  // Constructors //
  //////////////////

  /***********************************
   * Constructor
   *
   * @param lat     Point latitude.
   * @param lon     Point longitude.
   */

  public LatlonPoint(double lat, double lon)
  {
    this.lat = lat;
    this.lon = lon;
  }
  

  //////////////////////////
  // Input/Output methods //
  //////////////////////////

  /***********************************
   * Converts the object to a string value
   *
   * @return  the String equivalent of the object for printing.
   */

  public String toString()
  {
    return "edu.ucar.rap.euclid.LatlonPoint[lat=" + lat + ",lon=" + lon + "]";
  }
  
}
