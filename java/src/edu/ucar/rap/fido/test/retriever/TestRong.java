// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:55:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.retriever;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.msg.Msg;

import edu.ucar.rap.util.time.CalendarWrapper;

public class TestRong implements IFIDOMsgHandler, IFIDOStateChangedObserver
{

  public TestRong()
  {
  }

  public void sendTestMsg()
  {
    FIDOProxy fp = FIDOProxy.getFIDO();
    fp.setMessageTimeout( 20 );
    fp.addFIDOStateChangedObserver( this );
    fp.setPingStrategy( FIDOProxy.PING_STRATEGY_NEVER );
    System.out.println( "Starting FIDO client." );
    fp.startClient( 4556, "4dwx-fido-wsmr" );
  }

  public void fidoStateChanged( int newState )
  {
    if( newState == FIDOProxy.FIDO_STATE_AVAILABLE )
    {
      System.out.println( "FIDO is available.  Sending request." );
      FIDORequest request = FIDORequestFactory.createGetDataRequest( DataType.RONG_MM5 );
      request.setDateRange( new CalendarWrapper( 2002, 1, 1, 0 ,0 ,0 ), new CalendarWrapper( 2002, 1, 1, 23 ,0 ,0 ) );

      request.sendRequest( this );
    }
  }

  public boolean handleMsg(Msg m)
  {
    FIDOResponse response = new FIDOResponse( m );
    System.out.println( "Received message: " + response );
    DataSet ds = response.getDataSet();

    edu.ucar.rap.fido.output.NetCDFWriter ncdfwriter = new edu.ucar.rap.fido.output.NetCDFWriter();
    String filename ="testrong.nc";
    ncdfwriter.writeFile( filename, ds );

    return true;
  }

  public static void main(String[] args)
  {
    TestRong testRong = new TestRong();
    testRong.sendTestMsg();
  }
}


