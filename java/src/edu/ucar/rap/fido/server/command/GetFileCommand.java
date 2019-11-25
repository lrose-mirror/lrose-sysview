// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetFileCommand
//
//  $Id: GetFileCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.file.*;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class handles the GetFile command, which reads a specified file.
 */
public class GetFileCommand implements IRMICommand
{
  private final static String ERROR_NO_KEY_FILE_NAME = "Request must contain value for KEY_FILE_NAME.";

  /**
   *  Create a new GetFileCommand instance.
   */
  public GetFileCommand()
  {
  }

  /**
   *  Handle the GetFile command.
   *
   *  <br><br>
   *  Message keys used by this command are:<br>
   *  <ul>
   *  <li><strong>KEY_FILE_NAME</strong> required - The name of the requested file.</li>
   *  <li><strong>KEY_DIR_NAME</strong> optional - The name of the directory.  If not present,
   *  this handler will assume that KEY_FILE_NAME contains an absolute path to the file.</li>
   *  <li><strong>KEY_FILE_FORMAT</strong> optional - The data format for the file.  If not present,
   *  this handler will read the file as binary data.</li>
   *  </ul>
   *
   *  @param request The request message.
   *  @param response The response message.
   *  @see edu.ucar.rap.fido.msg.FIDOMsgConst
   */
  public boolean handleCommand( Msg request, Msg response )
  {

    if ( ! ( request.hasa( FIDOMsgConst.KEY_FILE_NAME ) ) )
    {
      ServerLog.error( ServerLog.MODULE_COMMAND, ERROR_NO_KEY_FILE_NAME );
      response.error( ERROR_NO_KEY_FILE_NAME, null );
      return true;
    }

    if ( request.hasa( FIDOMsgConst.KEY_FILE_FORMAT ) )
    {
      String format = (String) request.get( FIDOMsgConst.KEY_FILE_FORMAT );

      if (format.equals( FIDOMsgConst.VALUE_FILE_FORMAT_NETCDF ) )
      {
        IFileReader reader = new NetCDFFileReader();
        reader.readFile( request, response );
      }
      else
      {
        ServerLog.error( ServerLog.MODULE_COMMAND, "Unknown file format: " + format );
        response.error( "Unknown file format: " + format, null);
      }
    }
    else
    {
      IFileReader  reader = new DataFileReader();
      reader.readFile( request, response );
    }
    return true;
  }
}


