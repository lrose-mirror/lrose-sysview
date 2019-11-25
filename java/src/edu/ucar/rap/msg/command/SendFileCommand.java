// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.ArrayList;

public class SendFileCommand implements ICommand
{
  public final static String KEY_FILENAME = "key filename";
  public final static String KEY_FILE_CONTENTS = "Key File Contents";

  public SendFileCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      String filename = (String)request.get( KEY_FILENAME );
      byte[] filecontents = (byte[])request.get(KEY_FILE_CONTENTS);
//      Object o = null;
//      try {
//          // Deserialize the object
//          ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(filecontents));
//          o =  in.readObject();
//          in.close();
//
//      } catch (ClassNotFoundException e) {
//      } catch (IOException e) {
//      }
//      if( o instanceof String )
//      {
//        DataOutputStream out = new DataOutputStream( new FileOutputStream( filename ));
//        out.write(filecontents);
//        out.close();
//      }
//      else if (o instanceof BufferedImage)
//      {
//        File newfile = new File( filename );
//        BufferedImage image = (BufferedImage)o;
//        ImageIO.write(image, "jpg", newfile);
//      }

     DataOutputStream out = new DataOutputStream( new FileOutputStream( filename ));
     out.write(filecontents);
     out.close();


      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get file", t );
      response.error( "SendFileCommand failed.", t );
      return false;
    }
  }
}


