// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOCommand
//
//  $Id: FIDOCommand.java,v 1.11 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.msg.*;

/**
 *  This class represents FIDO command types.
 */
public class FIDOCommand implements FIDOMsgConst
{
  /**  Login to the FIDO server. */
  public final static FIDOCommand LOGIN                  = new FIDOCommand( COMMAND_LOGIN );
  /**  Logout from the FIDO server. */
  public final static FIDOCommand QUIT                   = new FIDOCommand( COMMAND_QUIT );
  /**  Log a message on the FIDO server. */
  public final static FIDOCommand LOG                    = new FIDOCommand( COMMAND_LOG );
  /**  Determine if the FIDO server is available. */
  public final static FIDOCommand PING                   = new FIDOCommand( COMMAND_PING );
  /**  Get a file from the FIDO server. */
  public final static FIDOCommand GET_FILE               = new FIDOCommand( COMMAND_GET_FILE );
  /**  Get data from the FIDO server. */
  public final static FIDOCommand GET_DATA               = new FIDOCommand( COMMAND_GET_DATA );
  /**  Query the available data from the FIDO server. */
  public final static FIDOCommand GET_AVAILABLE_DATA     = new FIDOCommand( COMMAND_GET_AVAILABLE_DATA );
  /**  Get the latest data from the FIDO server. */
  public final static FIDOCommand GET_LATEST_DATA        = new FIDOCommand( COMMAND_GET_LATEST_DATA );
  public final static FIDOCommand GET_LATEST_AVAILABLE_DATA = new FIDOCommand( COMMAND_GET_LATEST_AVAILABLE_DATA );
  /**  Get meta-data from the FIDO server. */
  public final static FIDOCommand GET_META_DATA          = new FIDOCommand( COMMAND_GET_META_DATA );
  public final static FIDOCommand GET_SITE_AVAILABLE_DATA = new FIDOCommand( COMMAND_GET_SITE_AVAILABLE_DATA );
  /**  Register a data observer on the FIDO server. */
  public final static FIDOCommand REGISTER_DATA_OBSERVER = new FIDOCommand( COMMAND_REGISTER_DATA_OBSERVER );
  /**  New data has been received from the FIDO server. */
  public final static FIDOCommand NEW_DATA_NOTIFICATION  = new FIDOCommand( COMMAND_NEW_DATA_NOTIFICATION );
  /**  Remove a data observer from the FIDO server. */
  public final static FIDOCommand REMOVE_DATA_OBSERVER   = new FIDOCommand( COMMAND_REMOVE_DATA_OBSERVER );
  /**  Get a list of files from the FIDO server. */
  public final static FIDOCommand DIR_LIST               = new FIDOCommand( COMMAND_DIR_LIST );
  /**  Get the latest filename from the FIDO server. */
  public final static FIDOCommand GET_LATEST_FILENAME    = new FIDOCommand( COMMAND_GET_LATEST_FILENAME );
  /**  Set the log level on the server. */
  public final static FIDOCommand SET_LOG_LEVEL          = new FIDOCommand( COMMAND_SET_LOG_LEVEL );
  /**  Get server information. */
  public final static FIDOCommand GET_SERVER_INFO        = new FIDOCommand( COMMAND_GET_SERVER_INFO );
  /**  Shutdown the server. */
  public final static FIDOCommand SHUTDOWN               = new FIDOCommand( COMMAND_SHUTDOWN );

  //public final static FIDOCommand DELEGATE_TO_FIDO       = new FIDOCommand( COMMAND_DELEGATE_TO_FIDO );

  /** The command type for this command, which is also the command handler. */
  private String commandType;

  /**
   *  Create a new FIDOCommand instance.
   */
  public FIDOCommand( String commandType )
  {
    this.commandType = commandType;
  }

  /**
   *  Get a string representation for this command.
   */
  public String toString()
  {
    return commandType;
  }

  /**
   *  Get a message to send this command.
   */
  public Msg createMsg()
  {
    return new Msg( edu.ucar.rap.msg.IdGenerator.getId(), commandType );
  }
}


