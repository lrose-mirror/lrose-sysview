// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:2:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.graphics;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * This class keeps track of used screen space
 * @author braeckel
 *         Date Jul 31, 2006
 */
public class ScreenRealEstate
{
  private int _width;
  private int _height;

  private List<Rectangle2D> _usedScreenRects = new ArrayList<Rectangle2D>();
  private List<Point> _usedScreenPoints = new ArrayList<Point>();

  public ScreenRealEstate( int width, int height )
  {
    setWidth( width );
    setHeight( height );
  }

  /**
   * Add a rectangle to the used screen space.  If the area is already in use, false is
   * returned and the rectangle is not added
   * @param screenRect
   * @return false if the area is already in use, true otherwise
   */
  public boolean addRect( Rectangle2D screenRect )
  {
    return addRect(
        (int)screenRect.getX(),
        (int)screenRect.getY(),
        (int)screenRect.getWidth(),
        (int)screenRect.getHeight() );
  }

  /**
   * Add a rectangle to the used screen space.  If the area is already in use, false is
   * returned and the rectangle is not added
   * @return false if the area is already in use, true otherwise
   */
  public boolean addRect( int x, int y, int width, int height )
  {
    if( !isAvailable( x, y, width, height ) )
    {
      return false;
    }
    _usedScreenRects.add( new Rectangle( x, y, width, height ) );
    return true;
  }

  public boolean isAvailable( Rectangle2D rect )
  {
    return isAvailable( (int)rect.getX(), (int)rect.getY(), (int)rect.getWidth(), (int)rect.getHeight() );
  }

  public boolean isAvailable( int x, int y, int width, int height )
  {
    //ensure it does not overlap with any rects
    for( Rectangle2D rect : _usedScreenRects )
    {
      if( rect.intersects( x, y, width, height ) )
      {
        return false;
      }
    }
    Rectangle2D rect = new Rectangle( x, y, width, height );
    //ensure it does not overlap an existing point
    for( Point point : _usedScreenPoints )
    {
      if( rect.contains( point.getX(), point.getY() ) )
      {
        return false;
      }
    }
    return true;
  }

  /**
   * Add a point to the used screen space.  If the area is already in use, false is
   * returned and the point is not added
   * @return false if the area is already in use, true otherwise
   */
  public boolean addPoint( int x, int y )
  {
    for( Rectangle2D rect : _usedScreenRects )
    {
      if( rect.contains( x, y ) )
      {
        return false;
      }
    }
    for( Point point : _usedScreenPoints )
    {
      if( point.x == x &&
          point.y == y )
      {
        return false;
      }
    }
    _usedScreenPoints.add( new Point( x, y ) );
    return true;
  }

  private void setWidth( int width )
  {
    if( width < 0 )
    {
      throw new IllegalArgumentException( "Width must be positive, was "+width);
    }
    _width = width;
  }

  private void setHeight( int height )
  {
    if( height < 0 )
    {
      throw new IllegalArgumentException( "Height must be positive, was "+height);
    }
    _height = height;
  }
}
