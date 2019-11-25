// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBConstraint
//
//  $Id: DBConstraint.java,v 1.12 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db.constraint;

import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.log.*;

public abstract class DBConstraint extends Constraint
{
  Constraint constraint;

  public DBConstraint( Constraint constraint )
  {
    super( constraint.getName() );
    this.constraint = constraint;
  }

  public String getName()
  {
    return constraint.getName();
  }

  protected abstract String getClause();

  public final void addWhere( StringBuffer sql )
  {
    String clause = getClause();
    if( clause != null )
    {
      sql.append( " where " + clause );
    }
  }

  public final void addAnd( StringBuffer sql )
  {
    String clause = getClause();
    if( clause != null )
    {
      sql.append( " and " + clause );
    }
  }

  /**
   *  Get the scaled value for a constraint.  This is necessary because
   *  the values in the database for most columns that would be used as
   *  constraints are stored as scaled integers.  There are a few exceptions.
   *
   * @param obj The value of the constraint.
   * @param columnName The column name for the constraint.
   * @return
   */
  protected String getQueryStringScaled( Object obj, String columnName )
  {
    String scaledValue = null;
    if( ( obj instanceof String ) || ( obj instanceof Double ) )
    {
      // The scale factors for each field are retrieved from the database
      // by the DBFields class.
      int scale = DBFields.getInstance().getFieldScale( columnName );
      if( scale == 1 )
      {
        scaledValue = obj.toString();
      }
      else
      {
        try
        {
          Double val = null;
          if( obj instanceof String )
          {
            val = Double.valueOf( (String)obj );
          }
          else if( obj instanceof Double )
          {
            val = (Double)obj;
          }
          scaledValue =  "" + (int)( val.doubleValue() * scale );
        }
        catch( Throwable t )
        {
          Log.warning( "Cannot convert " + obj + " to Double.", t );
          scaledValue =  obj.toString();
        }
      }
    }
    else if( ( obj instanceof CalendarWrapper ) && ( columnName.equals( IDBDataConst.DB_TIMESTAMP ) ) )
    {
      //  This is an instance where the the constraint value is not a string or a double, I believe
      //  it is the only one.
      scaledValue = obj.toString();
    }
    else
    {
      Log.warning( "Scaled constraint " + getName() + " must be String or Double: (" + obj.getClass().getName() + "=" + obj, null );
      scaledValue = "" + obj.toString();
    }
    return scaledValue;
  }

  /**
   *  Some constraint values must be quoted, such as strings and timestamps.  This
   *  method determines if the value must be quoted.
   *
   * @param columnName
   * @return
   */
  protected boolean isQuoted( String columnName )
  {
    boolean quoted = false;

    if( columnName.equals( DBRetriever.DB_TIMESTAMP ) )
    {
      quoted = true;
    }
    else if( columnName.equals( DBRetriever.DB_SITE_CODE ) )
    {
      quoted = true;
    }
    else if( columnName.equals( DBRetriever.DB_PROFILER_TYPE ) )
    {
      quoted = true;
    }
    else if( columnName.equals( DBRetriever.DB_SITE_CNTRY ) )
    {
      quoted = true;
    }
    else if( columnName.equals( DBRetriever.DB_SITE_STATE ) )
    {
      quoted = true;
    }

    return quoted;
  }

}


