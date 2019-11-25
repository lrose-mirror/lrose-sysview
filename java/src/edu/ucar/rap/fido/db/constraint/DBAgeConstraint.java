// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
// DBAgeConstraint
//
// $Id: DBAgeConstraint.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.util.time.CalendarWrapper;

public class DBAgeConstraint extends DBConstraint
{

  public DBAgeConstraint( Constraint constraint )
  {
    super( constraint );
  }

  protected String getClause()
  {
    String clause = null;
    AgeConstraint ac = (AgeConstraint)constraint;
    String constraintColumnName = ac.getName();
    CalendarWrapper cw = new CalendarWrapper();
    cw.add( ac.getField(), ac.getAmount() );
    boolean quoted = isQuoted( constraintColumnName );

    if( quoted )
    {
      clause = constraintColumnName + " >= '" + cw + "'";
    }
    else
    {
      clause = constraintColumnName + " >= " + cw;
    }
    return clause;
  }

//  /**
//   *  Add a WHERE clause to a sql statement for this constraint.
//   */
//  public void addWhere( StringBuffer sql )
//  {
//    AgeConstraint ac = (AgeConstraint)constraint;
//
//    String constraintColumnName = ac.getName();
//
//    CalendarWrapper cw = new CalendarWrapper();
//    cw.add( ac.getField(), ac.getAmount() );
//
//    boolean quoted = isQuoted( constraintColumnName );
//
//    if( quoted )
//    {
//      sql.append( " where " + constraintColumnName + " >= '" + cw + "'" );
//    }
//    else
//    {
//      sql.append( " where " + constraintColumnName + " >= " + cw );
//    }
//  }

//  /**
//   *  Add an AND clause to a sql statement for this constraint.
//   */
//  public void addAnd( StringBuffer sql )
//  {
//    AgeConstraint ac = (AgeConstraint)constraint;
//
//    String constraintColumnName = ac.getName();
//
//    CalendarWrapper cw = new CalendarWrapper();
//    cw.add( ac.getField(), ac.getAmount() );
//
//    boolean quoted = isQuoted( constraintColumnName );
//
//    if( quoted )
//    {
//      sql.append( " and " + constraintColumnName + " >= '" + cw + "'" );
//    }
//    else
//    {
//      sql.append( " and " + constraintColumnName + " >= " + cw );
//    }
//  }
//
}


