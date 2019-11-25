// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.ArrayList;


public class GetFileCommand implements ICommand
{
  public final static String KEY_FILENAME = "key filename";
  public final static String KEY_FILE_CONTENTS = "Key File Contents";

  public GetFileCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      String filename = (String)request.get( KEY_FILENAME );
      DataInputStream in = new DataInputStream( new FileInputStream( filename ));
      byte[] fileContents = new byte[ in.available() ];

      in.read( fileContents, 0, fileContents.length );

      response.put( KEY_FILE_CONTENTS, fileContents );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get file", t );
      response.error( "GetFileCommand failed.", t );
      return false;
    }
  }
}


