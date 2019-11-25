// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;


import java.util.ArrayList;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: GetTimeCommand.java,v 1.3 2012/09/20 22:47:29 gaydos Exp $
 */

public class GetTimeCommand implements ICommand
{
  public final static String KEY_TIMESTAMP = "timestamp";

  public GetTimeCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      response.put( KEY_TIMESTAMP, CalendarWrapper.now() );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get current time", t );
      response.error( "GetTimeCommand failed.", t );
      return false;
    }
  }
}


