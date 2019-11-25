// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import edu.ucar.rap.msg.command.GetTimeCommand;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.xml.EnvironmentVariables;

/**
 * This class has a single static method for retrieving the time from 
 * an authoritative time server.
 *
 * @author Arnaud Dumont
 * @date Thur Sep 8 16:52:47 MDT 2005
 */
public class GetTime {

  /**
   * Gets the current time from the time server
   *
   * @return a CalendarWrapper containing the time, or null if it
   *         could not be determined
   */
  public static CalendarWrapper getTime() {
    String timeServer = EnvironmentVariables.get( "AUTHORITATIVE_TIME_SERVER" );
    if( timeServer == null ) {
      return null;
    }
    
    Msg timeRequest = new Msg( IdGenerator.getId(), IMsgConst.COMMAND_GET_TIME );
    Msg response    = RMIProxy.sendMsg( timeRequest, "rmi://" + timeServer + "/" );
    
    if( response != null ) {
      return (CalendarWrapper)( response.get( GetTimeCommand.KEY_TIMESTAMP ) );
    } else {
      return null;
    }
  }
}


