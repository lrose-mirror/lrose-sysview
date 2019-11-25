// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:17:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;


/******************************************************************
 * Class containing an r, theta combination
 */

public class RTheta
{
  ////////////////////
  // Public members //
  ////////////////////

  /**
   * The R value
   */

  public double r;


  /**
   * The theta value
   */

  public double theta;


  ////////////////////
  // Public methods //
  ////////////////////

  //////////////////
  // Constructors //
  //////////////////

  /******************************
   * Default constructor
   */

  public RTheta()
  {
    r = 0.0;
    theta = 0.0;
  }


  /******************************
   * Explicit constructor
   *
   * @param r       R value for object
   * @param theta   theta value for object
   */

  public RTheta(double r, double theta)
  {
    this.r = r;
    this.theta = theta;
  }


} // end of class RTheta
