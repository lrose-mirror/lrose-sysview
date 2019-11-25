// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataRetriever
//
//  $Id: DataRetriever.java,v 1.12 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.data.*;
import java.text.*;

/**
 *  This abstract class is the base class for all retrievers
 *  of data types defined in FIDOMsgConst.
 */
abstract public class DataRetriever implements IRetriever, IMetaRetriever, IDataConst, IRetrieverLog
{
  /** The data type, as defined in FIDOMsgConst. */
  private String fidoDataType = null;

  /**
   *  Create a new DataRetriever instance.
   */
  public DataRetriever( String fidoDataType )
  {
    setFIDODataType( fidoDataType );
  }

  /**
   *  Get the requested data from the database, and
   *  put it in the response.
   */
  abstract public void retrieve( Msg request, Msg response );

  /**
   *  Get the meta data for the request and put it in the response.
   */
  abstract public void retrieveMeta( Msg request, Msg response );

  /**
   *  Get the range of available data for the request and put it in
   *  the response.
   */
  abstract public void queryAvailable( Msg request, Msg response );

  /**
   *  Set the FIDO data type.
   */
  protected void setFIDODataType( String fidoDataType )
  {
    this.fidoDataType = fidoDataType;
  }

  /**
   *  Get the FIDO data type.
   */
  protected String getFIDODataType()
  {
    return fidoDataType;
  }

  protected void error( Msg response, Throwable t, String type, String fmt, String param1 )
  {
    String[] args = { param1 };
    String errorString = MessageFormat.format( fmt, (Object[])( args ));
    response.error( errorString, t );
  }

  protected void warning( Msg response, Throwable t, String type, String fmt, String param1 )
  {
    String[] args = { param1 };
    String errorString = MessageFormat.format( fmt, (Object[])( args ));
    response.warning( errorString, t );
  }
}


