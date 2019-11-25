// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.geo;

import java.awt.geom.Point2D;
import java.io.Serializable;
import java.util.logging.Logger;

/**
 * The LonLatPoly is a temporary class to get the jade infrastructure off its
 * addiction to representing Lon/Lat areas as rectangles.
 *
 * Object of this type represent Lon / Lat rectangles in some projected view space.
 * No assumptions can be made about greater-than, less-than, etc. The ll, ul, etc
 * corners refer to the equivalent view space.
 *
 * @author      Paddy McCarthy
 * @version     %I%, %G%
 * @since       1.0
 */
public class LonLatPoly implements Serializable{

  /**
   * Data Members
   */
  protected Point2D.Double _worldLL;
  protected Point2D.Double _worldUL;
  protected Point2D.Double _worldUR;
  protected Point2D.Double _worldLR;

  protected boolean _isRectangular = false;

  private static final Logger _log = Logger.getLogger( LonLatPoly.class.getName() );

  public LonLatPoly()
  {
  }

  /**
   * Copy Constructor
   * @param orig The object being copied
   */

  public LonLatPoly( LonLatPoly orig )
  {
    _worldLL = (Point2D.Double) orig._worldLL.clone();
    _worldUL = (Point2D.Double) orig._worldUL.clone();
    _worldUR = (Point2D.Double) orig._worldUR.clone();
    _worldLR = (Point2D.Double) orig._worldLR.clone();
  }

  public Point2D.Double getWorldLL()
    {
     return _worldLL;
    }

  public void setWorldLL(Point2D.Double ll)
    {
      _worldLL = (Point2D.Double) ll.clone();
    }

  public Point2D.Double getWorldUL()
    {
     return _worldUL;
    }

  public void setWorldUL(Point2D.Double ul)
  {
    if (ul == null) {
      _log.severe("Cannot setWorldUL to null");
    }
    _worldUL = (Point2D.Double) ul.clone();
  }

  public Point2D.Double getWorldUR()
    {
     return _worldUR;
    }

  public void setWorldUR(Point2D.Double ur)
  {
    _worldUR = (Point2D.Double) ur.clone();
  }

  public Point2D.Double getWorldLR()
    {
     return _worldLR;
    }

  public void setWorldLR(Point2D.Double lr)
  {
    _worldLR = (Point2D.Double) lr.clone();
  }

  public boolean getIsRectangular()
  {
    return _isRectangular;
  }

  public void setIsRectangular( boolean is )
  {
    _isRectangular = is;
  }

  public String toString()
  {
    return "\nLonLatPolygon:\n" + _worldUL.getY() + _worldUL.getX() + "\t\t\t\t" + _worldUR.getY() + _worldUR.getX() + "\n"
           + _worldLL.getY() + _worldLL.getX() + "\t\t\t\t" + _worldLR.getY() + _worldLR.getX();
  }
}


