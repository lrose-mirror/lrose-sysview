// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DirListCommand
//
//  $Id: DirListCommand.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

import java.io.*;
import java.util.*;

/**
 *  This class handles the DirList command, which gets a listing of files from a given
 *  directory.
 */
public class DirListCommand implements IRMICommand
{
  protected final static String ERROR_NO_KEY_DIR_NAME =
      "Request must contain value for KEY_DIR_NAME.";
  protected final static String ERROR_INVALID_FILE_FILTER =
      "Invalid value for KEY_FILE_FILTER (must be either FilenameFilter or String)";
  protected final static String ERROR_NO_FILES_FOUND =
      "No files found.";

  /**
   *  The filter string.
   */
  protected String strFilenameFilter = null;

  /**
   *  The Comparator used for sorting file listings.
   */
  protected Comparator fileComparator = new Comparator() {
    public int compare( Object o1, Object o2 )
    {
      return ( (String)o1 ).compareTo( (String)o2 );
    }
  };

  /**
   *  The default FilenameFilter, which uses strFilenameFilter to
   *  filter files.
   */
  protected FilenameFilter defaultFilenameFilter = new FilenameFilter() {
    public boolean accept( File dir, String name )
    {
      if( strFilenameFilter == null || ( name.indexOf( strFilenameFilter ) != -1 ) )
      {
        return true;
      }
      return false;
    }
  };

  /**
   *  The Filename filter used for filtering files.
   */
  protected FilenameFilter filenameFilter = defaultFilenameFilter;

  /**
   *  Create a new DirListCommand instance.
   */
  public DirListCommand()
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

    if( fileList != null )
    {
      response.put( FIDOMsgConst.KEY_DIR_LIST, fileList );
    }
    return true;
  }

  /**
   *  Get a list of files from a directory.
   *
   *  @param dir The directory.
   */
  protected String [] getFileList( String dir )
  {
    ServerLog.verbose( ServerLog.MODULE_COMMAND, "Getting list of files from " + dir );
    File directory = new File( dir );
    String [] fileList = directory.list( filenameFilter );
    if( fileList != null )
    {
      Arrays.sort( fileList, fileComparator );
    }
    return fileList;
  }

}


