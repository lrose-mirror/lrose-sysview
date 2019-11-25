// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOResponse
//
//  $Id: FIDOResponse.java,v 1.13 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;

import java.util.List;

/**
 *  This class is a wrapper around a FIDO response message.
 */
public class FIDOResponse extends FIDOMsg
{

  /**
   *  Create a new FIDOResponse instance.
   */
  public FIDOResponse( Msg msg )
  {
    super( msg );
  }

  /**
   *  Get the data type.
   */
  public DataType getDataType()
  {
    Msg msg = getMsg();
    String dataTypeString = (String)msg.get( FIDOMsgConst.KEY_DATA_TYPE );
    DataType dataType = DataType.getDataType( dataTypeString );
    return dataType;
  }

  /**
   *  Determine if this is an error message.
   */
  public boolean isError()
  {
    boolean error = false;
    Msg msg = getMsg();
    //if( msg.hasa( IMsgConst.KEY_ERROR_SEVERITY ) )
    if( msg.hasa( IMsgConst.KEY_ERROR ) )
    {
      error = true;
    }
    return error;
  }

  /**
   * Checks all the ErrorContainers in the message (if any) to see if the severity is ERROR
   *
   * @return True if the response has any ERROR ErrorContainers (as opposed to WARNING ErrorContainers)
   */
  public boolean containsError()
  {
    List list = (List) getMsg().get( IMsgConst.KEY_ERROR );

    if( list == null )
    {
      /* there are no errors/warnings */
      return false;
    }

    for( int i = 0; i < list.size(); i++ )
    {
      ErrorContainer ec = (ErrorContainer) list.get( i );
      if( ec.getSeverity() == Severity.ERROR )
      {
        return true;
      }
    }

    return false;
  }

  /**
   * Checks all the ErrorContainers in the message (if any) to see if the severity is WARNING
   *
   * @return True if the response has any WARNING ErrorContainers (as opposed to ERROR ErrorContainers)
   */
  public boolean containsWarning()
  {
    List list = (List) getMsg().get( IMsgConst.KEY_ERROR );

    if( list == null )
    {
      /* there are no errors/warnings */
      return false;
    }

    for( int i = 0; i < list.size(); i++ )
    {
      ErrorContainer ec = (ErrorContainer) list.get( i );
      if( ec.getSeverity() == Severity.WARNING )
      {
        return true;
      }
    }

    return false;
  }

  /**
   *  Get the data set contained in the response.
   */
  public DataSet getDataSet()
  {
    Msg msg = getMsg();
    DataSet ds = null;
    Object obj = msg.get( FIDOMsgConst.KEY_DATA );
    if( obj != null )
    {
      ds = (DataSet)obj;
    }
    return ds;
  }

  /**
   *  Get a constraint from the response.
   */
  public DataConstraint getConstraint(  Class classType, ConstraintType constraintType )
  {
    Msg msg = getMsg();
    Constraints c = getConstraints();
    DataConstraint constraint = null;
    if( c != null )
    {
      constraint = c.getConstraint( classType, constraintType );
    }
    return constraint;
  }

  /**
   *  Get the site code.
   */
  public String getSiteCode()
  {
    String siteCode = null;
    ValueConstraint siteCodeConstraint = (ValueConstraint)getConstraint( ValueConstraint.class, ConstraintType.SITE_CODE );
    if( siteCodeConstraint != null )
    {
      siteCode = (String)siteCodeConstraint.getValue();
    }
    return siteCode;
  }

  /**
   *  Get user data stored in the response.
   */
  public Object getUserData()
  {
    Msg msg = getMsg();
    Object userData = msg.get( FIDOMsgConst.KEY_USER_DATA );
    return userData;
  }

  /**
   *  Get a string representation of this response.
   */
  public String toString()
  {
    return "FIDOResponse: " + super.toString();
  }
}


