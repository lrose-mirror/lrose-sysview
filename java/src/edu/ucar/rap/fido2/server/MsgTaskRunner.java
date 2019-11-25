// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgRaskRunner
//
//  $Id: MsgTaskRunner.java,v 1.7 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido2.task.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.msg.command.*;
import java.util.*;

/**
 *  This class implements TaskRunner for edu.ucar.rap.util.Msg.
 */
public class MsgTaskRunner extends TaskRunner
{
  /** Create a new MsgTaskRunner instance. */
  public MsgTaskRunner()
  {
  }

  /** Create a new MsgTaskRunner instance. */
  public MsgTaskRunner( Task task )
  {
    super( task );
  }

  /**
   *  Execute the task.
   */
  public void executeTask()
  {
    try
    {
      Msg request = (Msg) getTask().getInput();
      Msg response = request.createResponse();
      ICommand cmd = getCommand(request);
      if (cmd != null) {
        cmd.handleCommand(request, response);
        //
        //  log errors.
        //
        if (response.hasa(Msg.KEY_ERROR)) {
          ArrayList errors = (ArrayList) response.get(Msg.KEY_ERROR);
          Iterator it = errors.iterator();
          while (it.hasNext()) {
            ErrorContainer ec = (ErrorContainer) it.next();
            Throwable t = ec.getThrowable();
            Log.warning("MsgTaskRunner - error in response message " + ec, t);
          }
        }
      }
      getTask().setOutput(response);
    }
    catch( Throwable t )
    {
      Log.error( "MsgTaskRunner - Unexpected exception.", t );
    }
  }

  /**
   *   Get the appropriate command handler for the given request message.
   */
  private ICommand getCommand( Msg request )
  {
    String commandName = (String)request.get( Msg.KEY_COMMAND );
    ICommand cmd = null;
    try
    {
      Class c = Class.forName( commandName );
      cmd = (ICommand)c.newInstance();
    }
    catch ( Throwable t )
    {
      getTask().logError( "MsgTaskRunner", "Could not create command: " + commandName );
      Log.error( "Could not create command: " + commandName, t );
    }
    return cmd;
  }
}


