// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBConstraintFactory
//
//  $Id: DBConstraintFactory.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.util.log.*;
import java.lang.reflect.*;

public class DBConstraintFactory
{

  private static final String DATA_CONSTRAINT_PACKAGE = "edu.ucar.rap.fido.data.constraint";
  private static final String DB_CONSTRAINT_PACKAGE   = "edu.ucar.rap.fido.db.constraint";

  public DBConstraintFactory()
  {
  }

  public static DBConstraint createDBConstraint( Constraint c )
  {
    DBConstraint dbc = null;

    Class tempClass = c.getClass();
    String className = tempClass.getName();
    String name;

    if( c instanceof DataConstraint )
    {
      name = "DB" + className.substring( DATA_CONSTRAINT_PACKAGE.length() + 1);
      try
      {
        Class dbcClass = Class.forName( DB_CONSTRAINT_PACKAGE + "." +name );
        Constructor ctor = dbcClass.getConstructor( new Class[] { Constraint.class } );
        dbc = (DBConstraint)ctor.newInstance( new Object[] { c } );
      }
      catch( Throwable t )
      {
        Log.error( "DBConstraintFactory.createDBConstraint() - Couldn't create DBConstraint: " + t, t );
      }
    }
    else if( c instanceof DBConstraint )
    {
      dbc = (DBConstraint)c;
    }

    return dbc;
  }
  public static void main( String args[] )
  {
    ValueConstraint vc = new ValueConstraint( "1", "2" );
    Class duh = vc.getClass();
    System.out.println("Class name "+duh.getName() );

    DBConstraint dbvc = DBConstraintFactory.createDBConstraint( vc );
    duh = dbvc.getClass();
    System.out.println( "DB Class name " + duh.getName() );
  }
}


