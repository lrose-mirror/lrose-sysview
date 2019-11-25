// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.geo;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * A filter that filters out LonLatAreas that do not intersect with the area of a given
 * path.
 *
 * IMPORTANT NOTE: for performance reasons it is helpful to pre-filter LonLatAreas
 * as much as possible.  For example, the LonLatAreas may be filtered at a gross level
 * by culling all that do not lie within the minimum and maximum bounds of the
 * path (remove all LonLatAreas beforehand that do not lie within the min/max lat and
 * lon of the path, including the relevant max distance on each bound).  This
 * optimization is not done automatically because not all sources of LonLatAreas
 * need this operation performed, and in many cases may not be the
 * best way to filter LonLatAreas for different sources and needs.
 *
 * @author Aaron Braeckel
 *
 */
public class LonLatAreaPathProximityFilter
{
  private static final Logger _log =
      Logger.getLogger( LonLatAreaPathProximityFilter.class.getName() );

  private LonLatPath _path;

  /**
   * Empty constructor.  NOT TO BE USED EXCEPT THROUGH XML INSTANTIATION
   */
  public LonLatAreaPathProximityFilter(){}

  public LonLatAreaPathProximityFilter( LonLatPath path )
  {
    if( path == null )
    {
      throw new NullPointerException();
    }
    _path = path;
  }

  public LonLatPath getPath()
  {
    return _path;
  }

  public void setPath( LonLatPath path )
  {
    _path = path;
  }

  public Object filter( List<LonLatArea> locations )
  {
    long start = System.currentTimeMillis();
    int origNumAreas = locations.size();

    List<LonLatArea> areas = filterByPolygonForEachSegment( locations );
    _log.finest( "LonLatAreaPathProximityFilter: filterData: took "+ (System.currentTimeMillis() - start )+
        " ms to filter "+origNumAreas+" LonLatAreas down to " +areas.size() );
    return areas;
  }

  protected List<LonLatArea> filterByPolygonForEachSegment( List<LonLatArea> areas )
  {
    LonLatArea[] pathPolygons = _path.getAreas();
    List<LonLatArea> areasIntersectingPath = new ArrayList<LonLatArea>();
    for( LonLatArea curArea : areas )
    {
      for( LonLatArea pathSegmentPolygon : pathPolygons )
      {
        if( pathSegmentPolygon.intersects( curArea ) )
        {
          areasIntersectingPath.add( curArea );
        }
      }
    }
    return areasIntersectingPath;
  }
}
