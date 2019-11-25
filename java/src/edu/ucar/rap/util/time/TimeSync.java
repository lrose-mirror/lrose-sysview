// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:19 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.time;

import java.io.IOException;
import java.util.Date;

/**
 * An abstract class that compares the local (client) time with a remote server's
 * current time, within a certain window.  Concrete subclasses could provide
 * parsing support for particular methods of getting a remote server's time.
 *
 * @author Aaron Braeckel
 *
 */
public abstract class TimeSync
{
  /** The maximum amount of time the local time and remote time may differ for
   it to be considered that the local time is synced */
  private int _validTimeWindowSecs;
  /** The last difference between the remote time and the local time */
  private transient int _lastMsDifference;

  /**
   * Create a TimeSync with a time window of 5 minutes
   */
  public TimeSync(  )
  {
    this( 60 * 5 );
  }

  public TimeSync( int validTimeWindowSecs )
  {
    setValidTimeWindowSecs( validTimeWindowSecs );
  }

  public void setValidTimeWindowSecs( int secs )
  {
    _validTimeWindowSecs = secs;
  }

  /**
   * Determines whether the local time synced to the remote server's time.
   *
   * @return true if ( abs( localTime - remoteTime ) < validTimeWindowSecs * 1000 )
   */
  public boolean isLocalTimeSynced(  ) throws IOException
  {
    long localTime = System.currentTimeMillis(  );
    long remoteTime = getRemoteTime(  ).getTime(  );
    _lastMsDifference = (int) Math.abs( localTime - remoteTime );

    return _lastMsDifference < ( _validTimeWindowSecs * 1000 );
  }

  public int getLastMsDifference(  )
  {
    return _lastMsDifference;
  }

  public int getValidTimeWindowSecs(  )
  {
    return _validTimeWindowSecs;
  }

  public abstract Date getRemoteTime(  ) throws IOException;

  /**
   * Calculate the difference between the local time and the remote server's time.  This will return a value in milliseconds
   * that when added to the local time is roughly equal to the server time.
   *
   * For example, if the local time is 1 second ahead of the server time, this would return 1000 ms.  This, when added to
   * the local time, gives us the approximated server time.
   *
   * If the local time is 1 second behind the server time, this would return -1000 ms.  This, when added to
   * the local time, gives us the approximated server time.
   *
   * @param remoteServerTime
   * @return
   */
  public static long getLocalTimeOffsetMs( Date remoteServerTime ){
    long offsetMs = remoteServerTime.getTime() - System.currentTimeMillis();
    return offsetMs;
  }
}


