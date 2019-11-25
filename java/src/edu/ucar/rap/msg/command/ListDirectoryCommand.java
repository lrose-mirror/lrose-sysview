// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.ArrayList;


public class ListDirectoryCommand implements ICommand
{
  public final static String KEY_DIRECTORY = "Key Directory";
  public final static String KEY_LISTING = "Key Listing";

  public ListDirectoryCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      String   directory = (String)request.get( KEY_DIRECTORY );
      File     dir       = new File( directory );
      String[] listing   = dir.list();

      response.put( KEY_LISTING, listing );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not list directory", t );
      response.error( "ListDirectoryCommand failed.", t );
      return false;
    }
  }
}


