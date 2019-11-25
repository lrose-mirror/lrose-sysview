// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBValueNotConstraint
//
//  $Id: DBValueNotConstraint.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;

public class DBValueNotConstraint extends DBConstraint
{

  public DBValueNotConstraint( Constraint constraint )
  {
    super( constraint );
  }

  public String getClause()
  {
    String clause;
    ValueNotConstraint vnc = (ValueNotConstraint)constraint;
    String val = getQueryStringScaled( vnc.getValue(), getName() );

    boolean quoted = isQuoted( getName() );

    if( quoted )
    {
      clause = getName() + " != '" + val + "'";
    }
    else
    {
      clause = getName() + " != " + val;
    }
    return clause;
  }
}


