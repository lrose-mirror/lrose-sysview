// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.geo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A filter that filters out GeoLocations that are not within a certain distance
 * from a path.
 *
 * If using the OVERLAPPING_GRID_METHOD, All GeoLocations filtered by this
 * class MUST properly implement equals().
 *
 * IMPORTANT NOTE: for performance reasons it is helpful to pre-filter GeoLocations
 * as much as possible.  For example, the GeoLocations may be filtered at a gross level
 * by culling all that do not lie within the minimum and maximum bounds of the
 * path (remove all GeoLocations beforehand that do not lie within the min/max lat and
 * lon of the path, including the relevant max distance on each bound).  This
 * optimization is not done automatically because not all sources of GeoLocations
 * need this operation performed, and in many cases may not be the
 * best way to filter GeoLocations for different sources and needs.
 *
 * There are a couple different ways to do path filtering.  The default is
 * OVERLAPPING_GRID_METHOD
 *
 * @author Aaron Braeckel
 *
 */

public class PathProximityFilter
{
  /**
   * Use the method that compares each GeoLocation to each sample point along the path.
   * Slower because each point along the path is compared against each GeoLocation for
   * distance.  May not be completely accurate if the number of sample points is too low,
   * so GeoLocations on the border of the path may not get caught
   */
  public static final int POINT_TO_POINT_METHOD = 1;

  /**
   * Use the method that puts GeoLocations into grid cells that overlaps surrounding
   * grid cells by the _maxDistanceInMiles.  This is a high-level filtering method that
   * then calls the POLYGON_FOR_EACH_SEGMENT_METHOD to do a final cut.
   * In most cases will offer performance advantages over the other types.  This method
   * will be slower than POLYGON_FOR_EACH_SEGMENT_METHOD if there are a lot of GeoLocations
   * clustered in the path, because the high-level filter is just extra work.
   */
  public static final int OVERLAPPING_GRID_METHOD = 2;

  /**
   * Use the method that calculates a polygon around each path segment and checks
   * for intersection against each polygon in turn
   */
  public static final int POLYGON_FOR_EACH_SEGMENT_METHOD = 3;

  public static final String FILTRATION_METHOD_POINT_TO_POINT = "POINT_TO_POINT";
  public static final String FILTRATION_METHOD_OVERLAPPING_GRID = "OVERLAPPING_GRID";
  public static final String FILTRATION_METHOD_POLYGON_FOR_EACH_SEGMENT = "POLYGON_FOR_EACH_SEGMENT";

  private int _filtrationMethod = POLYGON_FOR_EACH_SEGMENT_METHOD;
  private LonLatPath _path;

  /**
   * Empty constructor.  NOT TO BE USED EXCEPT THROUGH XML INSTANTIATION
   */
  public PathProximityFilter(){}

 public PathProximityFilter( LonLatPath path )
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

  public List<GeoLocation> filter( List<GeoLocation> locations )
  {
//    long start = System.currentTimeMillis();
//    int origNumPois = locations.size();

    //initialize so that the first valid value will reset their values in the
    //right direction
    double minLat=90, minLon=180, maxLat=-90, maxLon=-180;
    double curLat, curLon;

    LonLatPoint[] pathPoints = _path.getPathPoints();
    //find the minimum and maximum longitude and latitude along the path
    for( LonLatPoint point : pathPoints )
    {
      curLat = point.getLatitude();
      curLon = point.getLongitude();
      if( curLat < minLat )
      {
        minLat = curLat;
      }
      if( curLat > maxLat )
      {
        maxLat = curLat;
      }
      if( curLon < minLon )
      {
        minLon = curLon;
      }
      if( curLon > maxLon )
      {
        maxLon = curLon;
      }
    }

    //we found the minimums and maximums for our path, now apply our extra distance
    double latChange = calcLatChangeFromDistance( _path.getPathWidthInStatuteMiles() );
    //find the greatest positive or negative value of latitude.  it's a safe assumption
    //that if we use the maximum magnitude latitude to calculate our lonChange
    //that it will be at least enough
    double greatestMagnitudeLat = Math.max( Math.abs( maxLat ), Math.abs( minLat ) );
    double lonChange = calcLonChangeFromDistance( _path.getPathWidthInStatuteMiles(), greatestMagnitudeLat );
    minLat -= latChange;
    minLon -= lonChange;
    maxLat += latChange;
    maxLon += lonChange;

    //filter either by checking each point or by checking against each segment
    List<GeoLocation> filteredGeoLocations;
    if( _filtrationMethod == POINT_TO_POINT_METHOD )
    {
        filteredGeoLocations = filterByPoint( locations );
    }
    else if( _filtrationMethod == OVERLAPPING_GRID_METHOD )
    {
        filteredGeoLocations = filterByOverlappingGrid( locations, latChange, lonChange, minLat, minLon, maxLat, maxLon );
    }
    else if( _filtrationMethod == POLYGON_FOR_EACH_SEGMENT_METHOD )
    {
      filteredGeoLocations = filterByPolygonForEachSegment( locations );
    }
    else
    {
      throw new IllegalStateException( "PathProximityFilter: filterData: invalid filtration method." );
    }
//    _log.finest( "PathProximityFilter: filterData: took "+ (System.currentTimeMillis() - start )+
//                 " ms to filter "+origNumPois+" GeoLocations down to " +filteredGeoLocations.size() );
    return filteredGeoLocations;
  }

  protected List<GeoLocation> filterByPoint( List<GeoLocation> pois )
  {
    List<GeoLocation> filteredGeoLocations = new ArrayList<GeoLocation>();
    double lat,lon;
    LonLatPoint[] pathPoints = _path.getPathPoints();
    //for each poi, check to see if it is close enough to any way point in the
    //XSectPath
    for( Object poi : pois )
    {
      //get our current Point Of Interest
      GeoLocation curGeoLocation = (GeoLocation) poi;
      lat = curGeoLocation.getLatitude();
      lon = curGeoLocation.getLongitude();

      //go through the sample points
      for( LonLatPoint curPoint : pathPoints )
      {
        //if our current GeoLocation is within the minimum distance from this point, include
        //it and continue onto the next GeoLocation
        if( curPoint.distanceInMiles( lon, lat ) <= _path.getPathWidthInStatuteMiles() )
        {
          filteredGeoLocations.add( curGeoLocation );
          break;
        }
      }
    }
    return filteredGeoLocations;
  }

  /**
   * Filter by placing all the metars in an overlapping grid.  GeoLocations may therefore be
   * in more than one grid cell.
   * @return a List of filtered GeoLocations
   */
  protected List<GeoLocation> filterByOverlappingGrid( List<GeoLocation> pois,
      double maxDistanceInLat, double maxDistanceInLon,
      double minLat, double minLon, double maxLat, double maxLon )
  {
    LonLatPoint[] pathPoints = _path.getPathPoints();
    //there are several options on how to implement this
    //we could use a grid with back to back cells (no overlapping) or cells that
    //overlap by the maxDistances
    //we could compare sample points to a polygon that describes the path plus
    //the maxDistances, or compare segments to the polygon

    //first create the grid, choosing deltas and such.  use the min lat and lon as the origin
    double extentX = maxLon - minLon;
    double extentY = maxLat - minLat;
    //we could choose a dynamic nx and ny here based on what resolution we want
    double dx = maxDistanceInLon * 2.0;
    double dy = maxDistanceInLat * 2.0;
    int nx = (int)(extentX / dx ) + 1;
    int ny = (int)(extentY / dy ) + 1;
//    double dx = extentX / nx;
//    double dy = extentY / ny;
    //calculate the ratio of the grid cells to the max distance in each direction
    double distanceToDxRatio = maxDistanceInLon / dx;
    double distanceToDyRatio = maxDistanceInLat / dy;

    List<GeoLocation>[][] lonLatGrid = new List[nx][ny];
    //populate all areas with actual List instances
    for( int x = 0; x < nx; x++ )
    {
      for( int y = 0; y < ny; y++ )
      {
        //we could give these Lists a default size but it doesn't seem to make
        //much of a performance difference
        lonLatGrid[x][y] = new ArrayList<GeoLocation>();
      }
    }

    //place metars in their grid locations
    double xIndexRatio,yIndexRatio;
    int xIndex,yIndex;
    boolean overlapsRight=false,overlapsLeft=false;

    //go through the GeoLocations and decide which grid cell it definitely fits in, and
    //which nearby grid cells it fits in
    for( GeoLocation curGeoLocation : pois )
    {
      //find the grid index ratio
      xIndexRatio = ( ( curGeoLocation.getLongitude() - minLon ) / dx );
      yIndexRatio = ( ( curGeoLocation.getLatitude() - minLat ) / dy );
      xIndex = (int) xIndexRatio;
      yIndex = (int) yIndexRatio;
      if( xIndex >= nx || xIndex < 0 || yIndex >= ny || yIndex < 0 )
      {
        continue;
      }
      lonLatGrid[ xIndex ][ yIndex ].add( curGeoLocation );

      //SEE IF ANY NEARBY GRID CELLS SHOULD HAVE THIS GeoLocation
      //remove the integer part, leave the decimal part
      xIndexRatio -= (int) xIndexRatio;
      yIndexRatio -= (int) yIndexRatio;
      //overlaps on the left edge
      if( xIndexRatio <= distanceToDxRatio && xIndex > 0 )
      {
        overlapsLeft = true;
        overlapsRight = false;
        lonLatGrid[ xIndex - 1 ][ yIndex ].add( curGeoLocation );
      }
      //overlaps on the right edge
      else if( xIndexRatio >= ( 1.0 - distanceToDxRatio ) && xIndex < ( nx - 1 ) )
      {
        overlapsRight = true;
        overlapsLeft = false;
        lonLatGrid[ xIndex + 1 ][ yIndex ].add( curGeoLocation );
      }
      //overlaps on the top edge.  MIN lat starts at the first y, or the top
      if( ( yIndexRatio <= distanceToDyRatio ) && yIndex > 0 )
      {
        lonLatGrid[ xIndex ][ yIndex - 1 ].add( curGeoLocation );
        if( overlapsLeft && xIndex > 0 )
        {
          lonLatGrid[ xIndex - 1 ][ yIndex - 1 ].add( curGeoLocation );
        }
        else if( overlapsRight && xIndex < ( nx - 1 ) )
        {
          lonLatGrid[ xIndex + 1 ][ yIndex - 1 ].add( curGeoLocation );
        }
      }
      //overlaps on the bottom edge.  MIN lat starts at the first y, or the top
      else if( ( yIndexRatio >= ( 1.0 - distanceToDyRatio ) ) && yIndex < ( ny - 1 ) )
      {
        lonLatGrid[ xIndex ][ yIndex + 1 ].add( curGeoLocation );
        if( overlapsLeft && xIndex > 0 )
        {
          lonLatGrid[ xIndex - 1 ][ yIndex + 1 ].add( curGeoLocation );
        }
        else if( overlapsRight && xIndex < ( nx - 1 ) )
        {
          lonLatGrid[ xIndex + 1 ][ yIndex + 1 ].add( curGeoLocation );
        }
      }
    }

    //find which grid locations match the path
    List<GeoLocation> filteredList = new ArrayList<GeoLocation>();
    //iterate over the sample points and find out which grid cell we land in
    //add all the GeoLocations in each grid cell

    long start = System.currentTimeMillis();
    //this contains a mapping of location keys (toString()) -> a List of items with
    //the toString() result.  This is so that we can rely on GeoLocations having
    //equals() implemented properly and NOT have to rely on toString() being
    //implemented uniquely.  Some classes may have non-unique toString() results
    //for instances that would not return true from .equals()
    Map<String,List<GeoLocation>> addedLocationKeys = new java.util.HashMap<String,List<GeoLocation>>( pois.size() );
    Map<String,String> addedGridCellKeys = new java.util.HashMap<String,String>( pathPoints.length );
    String locationKey,gridCellKey;
//    int duplicateLocations = 0;
//    int duplicateGridCells = 0;
    for( LonLatPoint curPoint : pathPoints )
    {
      xIndex = (int) ( ( curPoint.getLongitude() - minLon ) / dx );
      yIndex = (int) ( ( curPoint.getLatitude() - minLat ) / dy );
      gridCellKey = xIndex + "," + yIndex;

      //make sure we haven't already added this particular grid cell
      List<GeoLocation> listForKey;
      if( addedGridCellKeys.get( gridCellKey ) == null )
      {
        //        System.out.println( "Adding "+xIndex+","+yIndex+": "+lonLatGrid[ xIndex ][ yIndex ].size()+" points" );
        addedGridCellKeys.put( gridCellKey, gridCellKey );
        for( GeoLocation curGeoLocation : lonLatGrid[ xIndex ][ yIndex ] )
        {
          locationKey = curGeoLocation.toString();
          listForKey = addedLocationKeys.get( locationKey );
          //ensure there are no duplicates along the path
          if( listForKey == null )
          {
            filteredList.add( curGeoLocation );

            //create a new List of points that will eventually have all the objects
            //that return the same value from their toString() method
            listForKey = new ArrayList<GeoLocation>();
            listForKey.add( curGeoLocation );
            addedLocationKeys.put( locationKey, listForKey );
          }
          //we had a hit in the Map.  Pull out the List of objects with the same
          //Map key as us and see if this geo location is already in the List
          else
          {
            boolean foundMatch = false;
            for( GeoLocation obj : listForKey )
            {
              //if we get a hit, then let's stop looking
              if( obj.equals( curGeoLocation ) )
              {
                //              duplicateLocations++;
                foundMatch = true;
                break;
              }
            }
            //if the List doesn't already contain this location, then add it
            if( !foundMatch )
            {
              //              System.out.println( "Adding dupe key" );
              listForKey.add( curGeoLocation );
            }
          }
        }
      }
      //      else
      //      {
      //        duplicateGridCells++;
      //      }
    }
//    System.out.println( "Using keys eliminated "+ duplicateGridCells+" whole grid cell adds, and "+
//                        duplicateLocations+" locations" );
    System.out.println( "Assigning each GeoLocation to a portion of the path took " +
        (System.currentTimeMillis()-start)+" ms");
//    start = System.currentTimeMillis();
    return filterByPolygonForEachSegment( filteredList );
//    System.out.println( "Doing final point to point filtering took " +
//        (System.currentTimeMillis()-start)+" ms");
  }

  protected List<GeoLocation> filterByPolygonForEachSegment( List<GeoLocation> pois )
  {
    LonLatArea[] polygons = _path.getAreas();
    List<GeoLocation> pointsAlongPath = new ArrayList<GeoLocation>();
    for( GeoLocation location : pois )
    {
      for( LonLatArea polygon : polygons )
      {
        if( polygon.contains( location ) )
        {
          pointsAlongPath.add( location );
          break;
        }
      }
    }
    return pointsAlongPath;
  }

  /**
   * Filter by placing all the metars in a grid.  More memory but may offer a
   * performance enhancement
   * @return
   *
  protected List filterByGrid( XSectPath path, List pois,
      double maxDistanceInLat, double maxDistanceInLon,
      double minLat, double minLon, double maxLat, double maxLon )
  {
    //there are several options on how to implement this
    //we could use a grid with back to back cells (no overlapping) or cells that
    //overlap by the maxDistances
    //we could compare sample points to a polygon that describes the path plus
    //the maxDistances, or compare segments to the polygon

    //first create the grid, choosing deltas and such.  use the min lat and lon as the origin
    double extentX = maxLat - minLat;
    double extentY = maxLon - minLon;
    //we could choose a dynamic nx and ny here based on what resolution we want
    int nx = 500;
    int ny = 500;
    double dx = extentX / nx;
    double dy = extentY / ny;
    List[][] lonLatGrid = new List[nx][ny];
    //populate all areas with actual List instances
    for( int x = 0; x < nx; x++ ){
      for( int y = 0; y < ny; y++ ){
        lonLatGrid[x][y] = new LinkedList();
      }
    }

    //place metars in their grid locations
    double lon,lat;
    int xIndex,yIndex;
    GeoLocation curGeoLocation;
    //go through the GeoLocations
    for( Iterator iter = pois.iterator(); iter.hasNext();){
      curGeoLocation = (GeoLocation) iter.next();
      lon = curGeoLocation.getX();
      lat = curGeoLocation.getY();
      //find the grid inde
      xIndex = (int) ( ( ( lon - minLon ) / dx ) + 0.5 );
      yIndex = (int) ( ( ( lat - minLat ) / dy ) + 0.5 );
      lonLatGrid[ xIndex ][ yIndex ].add( curGeoLocation );
    }

    //find which grid locations match the path
    List filteredList = new LinkedList();
    return filteredList;
  }*/

  /*
  protected List filterBySegment( List pois, RouteSegment[] segments ){
    List filteredGeoLocations = new LinkedList();
    double lat,lon;
    RouteSegment curSegment = null;
    //for each poi, check to see if it is close enough to any way point in the
    //XSectPath
    for( Iterator poiIter = pois.iterator(); poiIter.hasNext(); ){
      //get our current Point Of Interest
      GeoLocation curGeoLocation = (GeoLocation) poiIter.next();
      lat = curGeoLocation.getY();
      lon = curGeoLocation.getX();

      //go through the sample points
      for( int i = 0; i < segments.length; i++ ){
        curSegment = segments[ i ];
        //if our current GeoLocation is within the minimum distance from this point, include
        //it and continue onto the next GeoLocation
//        if( curSegment.distanceInMiles( lon, lat ) <= _path.getPathWidthInStatuteMiles() ){
//          filteredGeoLocations.add( curGeoLocation );
//          break;
//        }
      }
    }
    return filteredGeoLocations;
  }
  */

  /**
   * Set the filtration method.  POINT_TO_POINT_METHOD, OVERLAPPING_GRID_METHOD, etc
   * @param filtrationMethod
   */
  public void setFiltrationMethod( int filtrationMethod )
  {
    _filtrationMethod = filtrationMethod;
  }

  public int getFiltrationMethod()
  {
    return _filtrationMethod;
  }

  public static double calcLatChangeFromDistance( double distanceInMiles)
  {
    //latitude is the same everywhere
    double latChange = distanceInMiles / GeoConstants.EARTH_RADIUS_IN_MILES;
    return latChange * GeoConstants.RADIANS_TO_DEGREES;
  }

  public static double calcLonChangeFromDistance( double distanceInMiles, double latitude )
  {
    // need to take account of latitude (distance between lons contracts as you approach poles)
    double lat = latitude * GeoConstants.DEGREES_TO_RADIANS;
    double lonChange = Math.acos( ( Math.cos( distanceInMiles / GeoConstants.EARTH_RADIUS_IN_MILES ) -
        Math.sin(lat) * Math.sin( lat ) ) / ( Math.cos(lat) * Math.cos(lat) ) );
    return lonChange * GeoConstants.RADIANS_TO_DEGREES;
  }
}
