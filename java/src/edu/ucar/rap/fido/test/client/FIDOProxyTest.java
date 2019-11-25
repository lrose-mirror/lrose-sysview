// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.client;

import java.util.*;
import edu.ucar.rap.fido.client.*;

public class FIDOProxyTest extends junit.framework.TestCase
{
  FIDOProxy proxy;

  public FIDOProxyTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    proxy = FIDOProxy.getFIDO();
  }

  public void testState()
  {
    int state = proxy.getFIDOState();
    assertTrue( state == FIDOProxy.FIDO_STATE_UNAVAILABLE || state == FIDOProxy.FIDO_STATE_AVAILABLE );
  }

  public void testTimeout()
  {
    Random rand = new Random( Calendar.getInstance().getTime().getTime() );
    int timeout = rand.nextInt( 600 ); // get random timeout between 0 seconds and 10 minutes
    proxy.setMessageTimeout( timeout );
    int timeBetween = proxy.getTimeBetweenRetries();
    int numRetries = proxy.getNumRetries();
    assertTrue( timeBetween >= 0 );
    assertTrue( numRetries >= 0 );
    assertEquals( numRetries, timeout / timeBetween );
  }
}


