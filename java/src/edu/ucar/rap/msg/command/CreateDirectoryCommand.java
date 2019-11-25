// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.ArrayList;


public class CreateDirectoryCommand implements ICommand
{
  public final static String KEY_DIRECTORY = "Key Directory";

  public CreateDirectoryCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      String   directory = (String)request.get( KEY_DIRECTORY );
      File     dir       = new File( directory );
      boolean exists     = dir.exists();
      boolean created    = false;
      if( ! exists )
      {
        created    = dir.mkdir();
      }

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create directory", t );
      response.error( "CreateDirectoryCommand failed.", t );
      return false;
    }
  }
}


