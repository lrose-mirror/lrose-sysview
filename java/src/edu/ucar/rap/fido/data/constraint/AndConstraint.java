// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:19:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  AndConstraint
//
//  $Id: AndConstraint.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

/**
 *   This constriant represents the intersection of a list
 *   of constraints.
 */
public class AndConstraint extends DataConstraint
{
  /** The list of constriants. */
  DataConstraint [] constraints;

  /** Create a new AndConstraint instance. */
  public AndConstraint( edu.ucar.rap.fido.data.constraint.ConstraintType constraintType,
                        DataConstraint [] constraints )
  {
    super( constraintType );
    this.constraints = constraints;
  }

  /** Get the list of constraints. */
  public DataConstraint [] getConstraints()
  {
    return constraints;
  }
}


