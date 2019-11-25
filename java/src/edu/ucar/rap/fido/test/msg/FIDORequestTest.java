// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.msg;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.util.time.CalendarWrapper;
import junit.framework.TestCase;

public class FIDORequestTest extends TestCase
{

  public FIDORequestTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    FIDOProxy proxy = FIDOProxy.getFIDO();
    proxy.startClient( 4556, "localhost" );
  }

//  public void tearDown()
//  {
//    FIDOProxy proxy = FIDOProxy.getFIDO();
//    proxy.stopClient();
//  }

  public void testGetDataSurface()
  {
    FIDORequest request =  FIDORequestFactory.createGetDataRequest( DataType.SURFACE );

    request.setSiteCode( "DEN" );
    request.setDateRange( CalendarWrapper.valueOf( "2001-12-01 00:00:00" ),
                          CalendarWrapper.valueOf( "2001-12-01 12:00:00" ) );
    System.out.println( request );

    FIDOResponse response = request.getResponse();
    System.out.println( response );
    DataSet ds = response.getDataSet();
    System.out.println( ds );
  }

  public void testGetDataRong()
  {
    FIDORequest request =  FIDORequestFactory.createGetDataRequest( DataType.RONG_MM5 );

    request.setDirectory( "/data/rongdata" );
    request.setDateRange( CalendarWrapper.valueOf( "2001-12-01 00:00:00" ),
                          CalendarWrapper.valueOf( "2001-12-01 12:00:00" ) );
    System.out.println( request );
    //FIDOResponse response = request.getResponse();
    //System.out.println( response );
  }

  public void testGetDataVmet()
  {
    FIDORequest request = FIDORequestFactory.createGetDataRequest( DataType.VMET_MM5 );

    request.setDirectory( "/data/vmetdata" );
    request.setDateRange( CalendarWrapper.valueOf( "2001-12-01 00:00:00" ),
                          CalendarWrapper.valueOf( "2001-12-01 12:00:00" ) );
    System.out.println( request );

  }

  public void testGetDataProfiler()
  {
    FIDORequest request =  FIDORequestFactory.createGetDataRequest( DataType.PROFILER );

    request.setType( "W" );
    request.setDateRange( CalendarWrapper.valueOf( "2001-12-01 00:00:00" ),
                          CalendarWrapper.valueOf( "2001-12-01 12:00:00" ) );
    request.setSiteCode( "WSM" );
    System.out.println( request );
    FIDOResponse response = request.getResponse();
    System.out.println( response );
  }

  public void testGetDataLightning()
  {
    FIDORequest request =  FIDORequestFactory.createGetDataRequest( DataType.LIGHTNING );

    request.addConstraint( new ValueConstraint( ConstraintType.AMPLITUDE, new Integer(-14)) );
    request.setDateRange( CalendarWrapper.valueOf( "2001-12-01 00:00:00" ),
                          CalendarWrapper.valueOf( "2001-12-01 12:00:00" ) );
    System.out.println( request );
    FIDOResponse response = request.getResponse();
    System.out.println( response );
  }
}


