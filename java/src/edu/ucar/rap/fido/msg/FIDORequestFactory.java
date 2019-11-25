// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDORequestFactory
//
//  $Id: FIDORequestFactory.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.fido.data.*;

/**
 *   This class provides convenience methods for create
 *   FIDORequests.
 */
public class FIDORequestFactory
{

  public FIDORequestFactory()
  {
  }

  public static FIDORequest createRequest( FIDOCommand command, DataType dataType )
  {
    FIDORequest request = new FIDORequest( command );
    request.setDataType( dataType );
    return request;
  }

  public static FIDORequest createRequest( FIDOCommand command )
  {
    FIDORequest request = new FIDORequest( command );
    return request;
  }

  public static FIDORequest createGetDataRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_DATA, dataType );
  }

  public static FIDORequest createGetLatestDataRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_LATEST_DATA, dataType );
  }

  public static FIDORequest createGetLatestAvailableDataRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_LATEST_AVAILABLE_DATA, dataType );
  }

  public static FIDORequest createGetSiteAvailableDataRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_SITE_AVAILABLE_DATA, dataType );
  }

  public static FIDORequest createDirListRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.DIR_LIST, dataType );
  }

  public static FIDORequest createGetAvailableDataRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_AVAILABLE_DATA, dataType );
  }

  public static FIDORequest createGetFileRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_FILE, dataType );
  }

  public static FIDORequest createGetLatestFilenameRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_LATEST_FILENAME, dataType );
  }

  public static FIDORequest createGetMetaDataRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.GET_META_DATA, dataType );
  }

  public static FIDORequest createLoginRequest( String clientName )
  {
    FIDORequest request = createRequest( FIDOCommand.LOGIN );
    request.put( FIDOMsgConst.KEY_CLIENT_NAME, clientName );
    return request;
  }

  public static FIDORequest createPingRequest()
  {
    return createRequest( FIDOCommand.PING );
  }

  public static FIDORequest createQuitRequest()
  {
    return createRequest( FIDOCommand.QUIT );
  }

  public static FIDORequest createRegisterDataObserverRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.REGISTER_DATA_OBSERVER, dataType );
  }

  public static FIDORequest createRegisterDataObserverRequest( DataType dataType, boolean alertUpdate )
  {
    FIDORequest request = createRequest( FIDOCommand.REGISTER_DATA_OBSERVER, dataType );
    if( alertUpdate )
    {
      request.put( MsgKey.KEY_ALERT_UPDATE, new Boolean( alertUpdate ) );
    }
    return request;
  }

  public static FIDORequest createRemoveDataObserverRequest( DataType dataType )
  {
    return createRequest( FIDOCommand.REMOVE_DATA_OBSERVER, dataType );
  }

  public static FIDORequest createRemoveDataObserverRequest( Object id )
  {
    FIDORequest request = new FIDORequest( FIDOCommand.REMOVE_DATA_OBSERVER );
    request.put( MsgKey.KEY_ID, id );
    return request;
  }

}


