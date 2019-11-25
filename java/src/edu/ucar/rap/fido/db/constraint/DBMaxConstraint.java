// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBMaxConstraint
//
//  $Id: DBMaxConstraint.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;

public class DBMaxConstraint extends DBConstraint
{
  public DBMaxConstraint( Constraint constraint )
  {
    super( constraint );
  }

  public String getClause()
  {
    String clause = null;
    MaxConstraint mc = (MaxConstraint)constraint;
    String constraintColumnName = getName();
    String max = getQueryStringScaled( mc.getMax(), constraintColumnName );
    boolean quoted = isQuoted( constraintColumnName );

    if( quoted )
    {
      clause = constraintColumnName + " <= '" + max + "'";
    }
    else
    {
      clause = constraintColumnName + " <= " + max;
    }
    return clause;
  }
}


