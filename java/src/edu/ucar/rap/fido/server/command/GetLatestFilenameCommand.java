// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetLatestFileCommand
//
//  $Id: GetLatestFilenameCommand.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;
import java.io.*;

public class GetLatestFilenameCommand extends DirListCommand
{

  /**
   *  Create a new GetLatestFilenameCommand instance.
   */
  public GetLatestFilenameCommand()
  {
  }

  /**
   *  Handle the command.
   *
   *  @param request The request message.
   *  @param response The response message.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String strDirectory = (String)request.get( FIDOMsgConst.KEY_DIR_NAME );

    if( strDirectory == null )
    {
      ServerLog.error( ServerLog.MODULE_COMMAND, ERROR_NO_KEY_DIR_NAME );
      response.error( ERROR_NO_KEY_DIR_NAME, null );
      return true;
    }

    Object objFilenameFilter = request.get( FIDOMsgConst.KEY_FILENAME_FILTER );

    if( objFilenameFilter != null )
    {
      if( objFilenameFilter instanceof FilenameFilter )
      {
        filenameFilter = (FilenameFilter)objFilenameFilter;
      }
      else if( objFilenameFilter instanceof String )
      {
        strFilenameFilter = (String)objFilenameFilter;
      }
      else
      {
        ServerLog.error( ServerLog.MODULE_COMMAND, ERROR_INVALID_FILE_FILTER );
        response.error( ERROR_INVALID_FILE_FILTER, null );
        return true;
      }
    }

    String [] fileList = getFileList( strDirectory );
    String latestFilename = getLatestFilename( fileList, strDirectory );

    if( latestFilename != null )
    {
      response.put( FIDOMsgConst.KEY_FILE_NAME, latestFilename );
    }
    else
    {
      response.error( ERROR_NO_FILES_FOUND, null );
    }
    return true;
  }

  /**
   *  Look through a list of filenames and return the filename
   *  with the latest modification time.
   */
  protected String getLatestFilename( String [] fileList, String dir )
  {
    ServerLog.debug( ServerLog.MODULE_COMMAND, "Finding latest file from " + dir );
    String latestFilename = null;
    long modTime = 0;

    for (int i = 0; i < fileList.length; i++)
    {
      File file = new File( dir, fileList[ i ] );
      if( file.lastModified() > modTime )
      {
        latestFilename = fileList[ i ];
        modTime = file.lastModified();
      }
    }
    return latestFilename;
  }

}


