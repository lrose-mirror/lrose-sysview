// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

/**
 * Thread to create animating "..." status msgs while we wait ...
 * Client must implement the interface IAnimatingDotDotDot.
 * Care should be taken when using AnimatingDotDotDot because of Threads.
 * The client's setStatus() method should be synchronized.
 */
public class AnimatingDotDotDot implements Runnable
{
  private IAnimatingDotDotDot client = null;
  private String baseMsg = "";
  private boolean stop = false;
  private int maxStringLength = 80;

  public AnimatingDotDotDot( String msg, IAnimatingDotDotDot client )
  {
    this.baseMsg = msg;
    this.client = client;
  }

  public void run()
  {
//    try
//    {
      String tmpMsg = baseMsg.toString();
      while( ! stop )
      {
        tmpMsg += ".";
        if( tmpMsg.length() > maxStringLength )
        {
          tmpMsg = baseMsg.toString();
        }
        client.setAnimatingDotDotDotStatus( tmpMsg );
        if( stop )
        {
          return;
        }
        try { Thread.sleep( 500L ); } catch( Throwable ignore ){}
        if( stop )
        {
          return;
        }
      }
      // Don't catch possible THreadDeath !!
//    }
//    catch( Throwable t )
//    {
//      System.out.println( "Animating dot dot dot "+ t );
//      t.printStackTrace();
//    }
    try { Thread.sleep( 100L ); } catch( Throwable ignore ){}
  }

  public void setMaxStringLength( int max )
  {
    maxStringLength = max;
  }

  public void stop()
  {
    stop = true;
  }
}


