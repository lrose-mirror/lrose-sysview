// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:20:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  BoundingBoxConstraint
//
//  $Id: BoundingBoxConstraint.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

import edu.ucar.rap.fido.data.*;

/**
 *  This class implements a composite constraint, which restricts queries
 *  to a bounding box defined by minimum latitude, maximum latitude, minimum
 *  longitude and maximum longitude.
 */
public class BoundingBoxConstraint extends DataConstraint
{
  /** The constraint name. Since this is a composite constraint, there is no single database column. */
  private static final String CONSTRAINT_NAME = "BoundingBox";

  /** The bounding box. */
  private LatLonBoundingBox box;

  /**  Create a new BoundingBoxConstraint. */
  public BoundingBoxConstraint( LatLonBoundingBox box )
  {
    super( CONSTRAINT_NAME );
    this.box = box;
  }

  /**
   *  Get the bounding box.
   */
  public LatLonBoundingBox getValue()
  {
    return box;
  }

  /**
   *  Set the bounding box.
   */
  public void setValue( LatLonBoundingBox newBox )
  {
    box = newBox;
  }
}


