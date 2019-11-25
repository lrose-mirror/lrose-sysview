// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.ArrayList;

public class RemoveFileCommand implements ICommand
{
  public final static String KEY_FILENAME = "key filename";

  public RemoveFileCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      String filename = (String)request.get( KEY_FILENAME );
      File file = new File( filename );

      boolean delete_class = file.delete();
      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not remove file", t );
      response.error( "RemoveFileCommand failed.", t );
      return false;
    }
  }
}
