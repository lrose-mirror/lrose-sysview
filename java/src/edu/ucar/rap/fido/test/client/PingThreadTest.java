// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.client;

import java.util.*;
import junit.framework.TestCase;
import edu.ucar.rap.fido.client.PingThread;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.fido.msg.*;

public class PingThreadTest extends TestCase
{
  PingThread pingThread;

  public PingThreadTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    pingThread = new PingThread();
  }

  public void testHandleMsg()
  {
    boolean remove = pingThread.handleMsg( new Msg( "1", FIDOMsgConst.COMMAND_PING ) );
    assertTrue( remove );
  }

  public void testSleep()
  {
    Random rand = new Random( Calendar.getInstance().getTime().getTime() );
    int sleep = rand.nextInt( 600 );
    //pingThread.setSleep( sleep );
    //assertTrue( sleep == pingThread.getSleep() );
  }

}


