// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBValueConstraint
//
//  $Id: DBValueConstraint.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;

public class DBValueConstraint extends DBConstraint
{

  public DBValueConstraint( Constraint constraint )
  {
    super( constraint );
  }

  protected String getClause()
  {
    String clause = null;
    ValueConstraint vc = (ValueConstraint)constraint;
    String val = getQueryStringScaled( vc.getValue(), getName() );
    boolean quoted = isQuoted( getName() );

    if( quoted )
    {
      clause = getName() + " = '" + val + "'";
    }
    else
    {
      clause = getName() + " = " + val;
    }
    return clause;
  }
}


