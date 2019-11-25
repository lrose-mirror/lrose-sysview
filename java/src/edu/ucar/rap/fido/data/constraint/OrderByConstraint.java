// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  OrderByConstraint
//
//  $Id: OrderByConstraint.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;


public class OrderByConstraint extends DataConstraint
{

  public OrderByConstraint( String columnName )
  {
    super( columnName );
  }

  public void addAnd(StringBuffer sql)
  {
  }

  public void addWhere(StringBuffer sql)
  {
  }

  public String toString()
  {
    return "OrderByConstraint < " + getName() + " > ";
  }
}


