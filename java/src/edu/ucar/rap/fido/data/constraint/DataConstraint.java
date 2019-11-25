// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:19:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataConstraint
//
//  $Id: DataConstraint.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

import edu.ucar.rap.fido.data.*;

/**
 *  This abstract class extends Constraint for queries
 *  using the data model.
 */
public abstract class DataConstraint extends Constraint
{
  /**
   *  Create a new DataConstraint instance.
   */
  public DataConstraint( ConstraintType constraintType )
  {
    super( constraintType.toString() );
  }

  /**
   *  Create a new DataConstraint instance.
   */
  public DataConstraint( String name )
  {
    super( name );
  }
}


