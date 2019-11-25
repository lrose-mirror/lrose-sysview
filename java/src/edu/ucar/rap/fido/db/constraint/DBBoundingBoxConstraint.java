// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBBoundingBoxConstraint
//
//  $Id: DBBoundingBoxConstraint.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.data.*;

public class DBBoundingBoxConstraint extends DBConstraint
{
  /** Column in database for latitide. */
  private static final String LAT_COLUMN = "latitude";

  /** Column in database for longitude. */
  private static final String LON_COLUMN = "longitude";

  public DBBoundingBoxConstraint( Constraint constraint )
  {
    super( constraint );
  }

  public String getClause()
  {
    String clause = null;
    BoundingBoxConstraint bbc = (BoundingBoxConstraint)constraint;

    LatLonBoundingBox box = bbc.getValue();
    String minLat = getQueryStringScaled( new Double( box.getMinLatitude() ), LAT_COLUMN );
    String maxLat = getQueryStringScaled( new Double( box.getMaxLatitude() ), LAT_COLUMN );
    String minLon = getQueryStringScaled( new Double( box.getMinLongitude() ), LON_COLUMN );
    String maxLon = getQueryStringScaled( new Double( box.getMaxLongitude() ), LON_COLUMN );

    clause = " ( " + LAT_COLUMN + " >= " + minLat + " and " + LAT_COLUMN + " <= " + maxLat +
                " and " + LON_COLUMN + " >= " + minLon + " and " + LON_COLUMN + " <= " + maxLon + " ) ";
    return clause;
  }
}


