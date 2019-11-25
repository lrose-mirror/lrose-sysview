// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IServerConfigConst
//
//  $Id: IServerConfigConst.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.config;

/**
 *  This interface contains the constants needed to configure the FIDO server
 *  from an XML document.
 */
public interface IServerConfigConst
{
  //  FIDO server config constants
  public static final String XML_ELEMENT_FIDO_CONFIGURE = "configure";
  public static final String XML_ELEMENT_FIDO_CONFIGURE_ENTRY = "configure-entry";
  public static final String XML_ATTRIBUTE_FIDO_CONFIGURE_ENTRY_ORDER = "order";

  //  Database config constants
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION = "database-connection";
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION_ENTRY = "database-connection-entry";
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION_USER = "database-connection-user";
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION_PASSWORD = "database-connection-password";
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION_HOST = "database-connection-host";
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION_DBNAME = "database-connection-dbname";
  public static final String XML_ELEMENT_FIDO_DATABASE_CONNECTION_NAME = "database-connection-name";

  //  Datatype config constants
  public static final String XML_ELEMENT_FIDO_DATATYPE = "datatype";
  public static final String XML_ELEMENT_FIDO_DATATYPE_ENTRY = "datatype-entry";
  public static final String XML_ATTRIBUTE_FIDO_DATATYPE_SOURCE = "source";

  //  Hostmap config constants
  public static final String XML_ELEMENT_FIDO_HOSTMAP = "hostmap";
  public static final String XML_ELEMENT_FIDO_HOSTMAP_ENTRY = "hostmap-entry";
  public static final String XML_ELEMENT_FIDO_HOSTMAP_COMMAND = "hostmap-command";
  public static final String XML_ELEMENT_FIDO_HOSTMAP_DATATYPE = "hostmap-datatype";
  public static final String XML_ELEMENT_FIDO_HOSTMAP_HOST = "hostmap-host";

  //  Log config constants
  public static final String XML_ELEMENT_FIDO_LOG = "log";
  public static final String XML_ELEMENT_FIDO_LOG_LEVEL = "log-level";
  public static final String XML_ELEMENT_FIDO_LOG_TO = "log-to";
  public static final String XML_ELEMENT_FIDO_LOG_MODULE = "log-module";
  public static final String XML_ATTRIBUTE_FIDO_LOG_MODULE_NAME = "name";
  public static final String XML_ATTRIBUTE_FIDO_LOG_MODULE_LEVEL = "level";

  //  File location constants
  public static final String XML_ELEMENT_FIDO_FILE_LOCATION = "file-location";
  public static final String XML_ELEMENT_FIDO_FILE_LOCATION_ENTRY = "file-location-entry";
  public static final String XML_ATTRIBUTE_FIDO_FILE_LOCATION_DATATYPE = "datatype";
  public static final String XML_ATTRIBUTE_FIDO_FILE_LOCATION_TYPE = "type";

  //  Server setting constants
  public static final String XML_ELEMENT_FIDO_SERVER = "server";
  public static final String XML_ELEMENT_FIDO_SERVER_SETTING = "server-setting";
  public static final String XML_ATTRIBUTE_FIDO_SERVER_SETTING_NAME = "name";

  //  Access control constants
  public static final String XML_ELEMENT_FIDO_ACCESS_CONTROL = "access-control";
  public static final String XML_ELEMENT_FIDO_ACCESS_CONTROL_CLIENT_DEFAULT = "client-default";
  public static final String XML_ELEMENT_FIDO_ACCESS_CONTROL_CLIENT = "client";
  public static final String XML_ELEMENT_FIDO_ACCESS_CONTROL_COMMAND_DEFAULT = "command-default";
  public static final String XML_ELEMENT_FIDO_ACCESS_CONTROL_COMMAND = "command";
  public static final String XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_ALLOWED = "allowed";
  public static final String XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_CLIENT_NAME = "name";



}


