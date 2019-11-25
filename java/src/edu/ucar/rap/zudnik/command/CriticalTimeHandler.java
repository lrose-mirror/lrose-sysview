// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.command;

import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.log.Log;
import java.io.*;

/**
 * This command will read the critical time file from a MAC so it can build
 * the output file names.
 *
 * @author David Hahn
 * @date Wed May 30 12:47:10 MDT 2001
 * @version $Id: CriticalTimeHandler.java,v 1.11 2012/09/25 16:51:57 gaydos Exp $
 */
public class CriticalTimeHandler implements edu.ucar.rap.msg.command.ICommand
{
  /**
   * Read the critical time file for the RT-FDDA system and calculate the critical time value
   *
   * @request The message request
   * @response The response
   * @return True if the operation was a success, otherwise false
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    try
    {
      Integer criticalTime = null;
      String  file         = (String) request.get(ZudnikMsgConst.KEY_CRITICAL_FILE_NAME);

      criticalTime = new Integer( getCriticalTime( file ) );

      response.put(ZudnikMsgConst.KEY_CRITICAL_TIME, criticalTime);
    }
    catch( Throwable t )
    {
      Log.error( "Could not read critical time", t );
      return false;
    }

    return true;
  }


  /**
   * Get the critical time from the server
   *
   * @param file The file to read the critical time information from
   * @return The critical time
   */
  public int getCriticalTime( String file ) throws IOException
  {
    BufferedReader in         = new BufferedReader( new InputStreamReader( new FileInputStream(file) ) );
    int            number     = (new Integer(in.readLine())).intValue();

    number = (number - 240) / 180 + 1;  // numbers provided by Yubao Liu (yliu@ucar.edu)

    return number;
  }


  /**
   * Test the functionality of this class.
   *
   * @param args See usage statement in the code (if any)
   */
  public static void main( String[] args ) throws Exception
  {
    if( args.length != 2 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.command.CriticalTimeHandler [host] [file_name]" );
      System.exit(0);
    }

    edu.ucar.rap.msg.IMsgHandlerRMI messageHandler = (edu.ucar.rap.msg.IMsgHandlerRMI) java.rmi.Naming.lookup("rmi://" + args[0] + "/" + edu.ucar.rap.msg.IMsgHandlerRMI.SERVICE_NAME);
    Msg            req            = new Msg("", ZudnikMsgConst.COMMAND_GET_CRITICAL_TIME);
    req.put( ZudnikMsgConst.KEY_CRITICAL_FILE_NAME, args[1] );
    Msg            res            = messageHandler.handleMsg(req);
    Integer        ct             = (Integer) res.get(ZudnikMsgConst.KEY_CRITICAL_TIME);

    System.out.println( "Critical time: " + ct );
  }
}


