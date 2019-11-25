// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Constraint
//
//  $Id: Constraint.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

/**
 *  This abstract class represents a constraint for a query.
 */
public abstract class Constraint implements java.io.Serializable
{
  /** The name for the constraint. */
  protected String name;

  /** Create a new Constraint instance. */
  public Constraint()
  {
  }

  /**
   * Create a new Constraint instance.
   *
   * @param name The constraint name.
   */
  public Constraint( String name )
  {
    this.name = name;
  }

  /** Get the constraint name. */
  public String getName()
  {
    return name;
  }
}


