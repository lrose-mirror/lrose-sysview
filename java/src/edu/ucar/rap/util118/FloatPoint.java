// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * FloatPoint
 *
 * Version 2.0
 *
 * 11 Feb 2002
 *
 */
package edu.ucar.rap.util118;

import java.lang.*;

/**
 * The FloatPoint class is a floating-point version of the integer point class,
 * Point. The floating-point representation chosen is actually a double! Do not
 * attempt to use this class' x and y members as values of type Float!
 */
public class FloatPoint extends Object {
  private double _x;
  private double _y;

  /**
   * No args constructor. Sets x and y to 0.
   */
  public FloatPoint() {
    _x = 0f;
    _y = 0f;
  }

  /**
   * Constructor which initializes x and y to the given values.
   *
   * @param x  the double representation of x
   * @param y  the double representation of y
   */
  public FloatPoint(double x, double y) {
    this._x = x;
    this._y = y;
  }

  /**
   * Constructor which initializes x and y to the given float values.
   *
   * @param x  the float representation of x to be converted to a double
   * @param y  the float representation of y to be converted to a double
   */
  public FloatPoint(float x, float y) {
    this._x = x;
    this._y = y;
  }

  public double getX() {
    return _x;
  }

  public double getY() {
    return _y;
  }

  public void setX(double x) {
    _x = x;
  }

  public void setY(double y) {
    _y = y;
  }

  public void set( double x, double y )
  {
    setX( x );
    setY( y );
  }

  public String toString() {
    return "edu.ucar.rap.util118.FloatPoint[x=" + _x + ",y=" + _y + "]";
  }
}








