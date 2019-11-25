// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PingThread
//
//  $Id: PingThread.java,v 1.13 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;

import java.util.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.fido.msg.*;

/**
 *  This class implements a thread which periodically sends a ping message to the
 *  FIDO server.
 */
public class PingThread extends Thread implements IFIDOMsgHandler
{
  /** The number of time between ping info logging */
  private int pingLogTime = 120;

  /** The number of seconds to sleep between pings. */
  private int sleep = 20;

  private boolean stop = false;

  private int numPings = 0;

  private int totalPingTime = 0;

  private int avgPingResponseTime = 0;

  private HashMap pendingPings = new HashMap();

  public PingThread( )
  {
  }

  /**
   * Set number of seconds between pings.
   */
  void setSleep( int sleep )
  {
    this.sleep = sleep;
  }

  /**
   *  Get the number of seconds between pings.
   */
  int getSleep()
  {
    return sleep;
  }

  /**
   *  Get the average ping response time.
   */
  int getAvgPingResponseTime()
  {
    return avgPingResponseTime;
  }

  /**
   *  Run the ping thread.
   */
  public void run()
  {
    try
    {
      Log.debug( "Starting ping thread." );
      numPings = 0;
      while( !stop )
      {
        String id = IdGenerator.getId();
        Msg pingMsg = new Msg( id, FIDOMsgConst.COMMAND_PING );
        //Log.debug( "----> Sending ping request." );
        FIDOProxy fp = FIDOProxy.getFIDO();

        long curTime = CalendarWrapper.now().getCalendar().getTime().getTime();
        pendingPings.put( id, new Long( curTime ) );
        fp.sendMsg( pingMsg, this );

        try
        {
          Thread.sleep( sleep * 1000 );
        }
        catch (Throwable t)
        {
        }
      }
    }
    catch (Throwable t)
    {
      Log.error( "PingThread.run()", t );
    }
  }

  /**
   *  Stop the ping thread.
   */
  public void stopPing()
  {
    stop = true;
    Log.debug( "Stopping ping thread." );
  }

  /**
   *  Handle the ping responses.
   *
   * @param reponse The ping response message.
   */
  public boolean handleMsg( Msg response )
  {
    String id = (String)response.get( Msg.KEY_ID );
    String error = (String)response.get( FIDOMsgConst.KEY_FIDO_ERROR );
    if( error != null )
    {
      //  Server is unreachable.
      Log.debug( "Ping failed: " + error );
    }
    else
    {
      Long sentTime = (Long)pendingPings.get( id );
      if( sentTime != null )
      {
        long curTime = CalendarWrapper.now().getCalendar().getTime().getTime();
        long millis = curTime - sentTime.longValue();
        totalPingTime += millis;
        numPings++;
        if( numPings >= ( pingLogTime / sleep ) )
        {
          avgPingResponseTime = totalPingTime / numPings;
          Log.verbose( "Average ping response time: " + avgPingResponseTime + " ms." );
          totalPingTime = 0;
          numPings = 0;
        }
      }
      else
      {
        Log.warning( "PingThread.handleMsg() - Received unexpected ping response.", null );
      }
    }
    return true;
  }

}


