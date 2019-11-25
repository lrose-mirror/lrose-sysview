// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DatabaseConfig
//
//  $Id: DatabaseConfig.java,v 1.9 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.db.WxdbSetupFactory;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.util.log.*;
import java.util.*;
import org.jdom2.*;

/**
 *  This class configures the database connections from an XML document.
 */
public class DatabaseConfig extends AbstractServerConfig
{
  /**
   *  Create a new DatabaseConfig instance.
   */
  public DatabaseConfig()
  {
    super( XML_ELEMENT_FIDO_DATABASE_CONNECTION );
  }

  /**
   *  Configure the database connection parameters from an XML configuration document.
   */
  protected void configure( Element databaseConnectionElement )
  {
    List databaseConnectionEntries = getDatabaseConnections( databaseConnectionElement );
    Iterator iter = databaseConnectionEntries.iterator();
    while ( iter.hasNext() )
    {
      Element connectionElement = (Element)iter.next();
      Element typeElement = connectionElement.getChild( XML_ELEMENT_FIDO_DATABASE_CONNECTION_NAME );
      String dbType = null;
      if( typeElement != null )
      {
        dbType = typeElement.getTextNormalize();
      }
      Element userElement = connectionElement.getChild( XML_ELEMENT_FIDO_DATABASE_CONNECTION_USER );
      String user = null;
      if( userElement != null )
      {
        user = userElement.getTextNormalize();
      }
      Element passwordElement = connectionElement.getChild( XML_ELEMENT_FIDO_DATABASE_CONNECTION_PASSWORD );
      String password = null;
      if( passwordElement != null )
      {
        password = passwordElement.getTextNormalize();
      }
      Element hostElement = connectionElement.getChild( XML_ELEMENT_FIDO_DATABASE_CONNECTION_HOST );
      String host = null;
      if( hostElement != null )
      {
        host = hostElement.getTextNormalize();
      }
      Element dbNameElement = connectionElement.getChild( XML_ELEMENT_FIDO_DATABASE_CONNECTION_DBNAME );
      String dbName = null;
      if( dbNameElement != null )
      {
        dbName = dbNameElement.getTextNormalize();
      }

      setDatabaseParameters( dbType, user, password, host, dbName );
    }
  }

  /**
   *  Get a list of the database connections in the XML configuration document.
   */
  private List getDatabaseConnections( Element databaseConnectionElement )
  {
    List databaseConnections = databaseConnectionElement.getChildren( XML_ELEMENT_FIDO_DATABASE_CONNECTION_ENTRY );
    return databaseConnections;
  }

  /**
   *  Set the database connection parameters.
   */
  private void setDatabaseParameters( String dbType, String user, String password, String host, String dbName )
  {
    ServerLog.debug( ServerLog.MODULE_CONFIG, "Setting database parameters for db type " + dbType +
                                              " (" + user +", " + password + ", " + host + ", " + dbName + ")" );
    WxdbSetupFactory.setUser( dbType, user );
    WxdbSetupFactory.setPassword( dbType, password );
    WxdbSetupFactory.setHost( dbType, host );
    WxdbSetupFactory.setDatabase( dbType, dbName );
  }
}


