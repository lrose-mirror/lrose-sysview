// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;

import java.awt.Point;


/******************************************************************
 * Class implementing operations on a vector.
 */

public class Vector
{
  /**
   * The X value of the vector.
   */

  public double x;

  /**
   * The Y value of the vector.
   */

  public double y;


  /******************************
   * Creates a Vector object from a Point object.
   *
   * @param point      Point object to use in creation.
   */

  public Vector(Point point)
  {
    x = point.x;
    y = point.y;
  }


  /******************************
   * Creates a Vector object from another Vector object.
   *
   * @param vector    Vector object to use in creation.
   */

  public Vector(Vector vector)
  {
    x = vector.x;
    y = vector.y;
  }


  /******************************
   * Creates a vector from the X and Y coordinates.
   *
   * @param vector_x     X value for vector.
   * @param vector_y     Y value for vector.
   */

  public Vector(double vector_x, double vector_y)
  {
    x = vector_x;
    y = vector_y;
  }

  /******************************
   * Adds the given vector to this vector.
   *
   * @param pt      vector to add.
   */

  public void add(Point pt)
  {
    x += pt.x;
    y += pt.y;
  }


  /******************************
   * Subtracts the given vector from this vector.
   *
   * @param pt      vector to subtract.
   */

  public void subtract(Point pt)
  {
    x -= pt.x;
    y -= pt.y;
  }


  /********************************
   * Calculates the normal of the vector.
   *
   * @return        the normal of the vector.
   */

  public double getNormal()
  {
    return(getHypotenuse());
  }


  /********************************
   * Calculates the hypotenuse of the vector.
   *
   * @return        the hypotenuse of the vector.
   */

  public double getHypotenuse()
  {
    return(Math.sqrt((x * x) + (y * y)));
  }


  /********************************
   * Converts the vector to a unit vector
   */

  public void toUnit()
  {
    double length = getNormal();

    x = x / length;
    y = y / length;
  }


  /********************************
   * Calculates the dot product of this vector with another vector.
   *
   * @param vector       vector to perform dot product with.
   *
   * @return             the dot product of the two vectors
   */

  public double dotProduct(Vector vector)
  {
    return((x * vector.x) + (y * vector.y));
  }


  /**************************
   * Converts a Vector object to a String object for printing.
   *
   * @return         the String version of the object.
   */

  public String toString()
  {
    return("edu.ucar.rap.euclid.Vector[x=" + x + ",y=" + y + "]");
  }

} // end of class Vector
