// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBAndConstraint
//
//  $Id: DBAndConstraint.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;

/**
 *
 */
public class DBAndConstraint extends DBConstraint
{
  public DBAndConstraint( Constraint constraint )
  {
    super( constraint );
  }

  public String getClause()
  {
    String clause = null;
    DataConstraint [] constraints = ((OrConstraint)constraint).getConstraints();
    for( int i = 0; i < constraints.length; i++ )
    {
      if( i == 0 )
      {
        clause = " ( " ;
      }
      else
      {
        clause += " AND ";
      }
      DataConstraint c = constraints[ i ];
      DBConstraint dbc = DBConstraintFactory.createDBConstraint( c );
      clause += dbc.getClause();
    }
    clause += " )";
    return clause;
  }
}


