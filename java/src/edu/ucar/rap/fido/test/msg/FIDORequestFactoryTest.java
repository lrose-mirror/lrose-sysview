// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.msg;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.unit.StaticUnitConverter;
import edu.ucar.rap.util.time.CalendarWrapper;
import junit.framework.*;


public class FIDORequestFactoryTest extends TestCase
{

  /**
   *  Data types to be tested.
   */
  DataType [] dataTypes = { DataType.SURFACE,
                            DataType.SATELLITE,
                            DataType.PROFILER,
                            DataType.SOUNDING,
                            DataType.LIGHTNING,
                            DataType.RONG_MM5,
                            DataType.VMET_MM5,
                            DataType.CLIMO_MM5,
                            DataType.RANGESURFACE,
                            DataType.PSEUDO_SOUNDING,
                            DataType.PSEUDO_SURFACE,
                            DataType.PSEUDO_PROFILER
                          };

  /**
   *  Site codes for the data types requiring them.
   */
  String [] siteCodes = { "DEN",       // Surface
                          null,        // Satellite
                          "WSM",    // Profiler
                          "atc_atc",   // Sounding
                          null,        // Lightning
                          null,        // Rong MM5
                          "wsmr_s1",   // Range Surface
                          "atc_atc",   // Pseudo Sounding
                          "ypg_s1",        // Pseudo Surface
                          "ypg_p1"     // Pseudo Profiler
                        };

  /**
   *  If true, then get data for the data type.
   */
  boolean [] getData     = { true,     // Surface
                             false,    // Satellite
                             true,     // Profiler
                             true,     // Sounding
                             true,     // Lightning
                             false,    // Rong MM5
                             true,     // Range Surface
                             false,    // Pseudo Sounding
                             true,     // Pseudo Surface
                             true      // Pseudo Profiler
                           };

  /**
   *  If true, then get meta data for the data type.
   */
  boolean [] getMetaData     = { true,     // Surface
                                 false,    // Satellite
                                 true,     // Profiler
                                 true,     // Sounding
                                 true,     // Lightning
                                 false,    // Rong MM5
                                 true,     // Range Surface
                                 false,    // Pseudo Sounding
                                 true,     // Pseudo Surface
                                 true      // Pseudo Profiler
                               };

  /**
   *  If true, then register a data observer for the data type.
   */
  boolean [] registerDataObserver     = { true,     // Surface
                                          false,    // Satellite
                                          true,     // Profiler
                                          true,     // Sounding
                                          true,     // Lightning
                                          false,    // Rong MM5
                                          true,     // Range Surface
                                          false,    // Pseudo Sounding
                                          true,     // Pseudo Surface
                                          true      // Pseudo Profiler
                                        };

  /**
   *  Message handler for the new data notifications.
   */
  IFIDOMsgHandler updateHandler = new IFIDOMsgHandler() {
    public boolean handleMsg( Msg msg )
    {
      FIDOResponse response = new FIDOResponse( msg );
      System.out.println( "Received new data notification: " + response );
      return false;
    }
  };

  /**
   *  Create a new FIDORequestFactoryTest instance.
   */
  public FIDORequestFactoryTest( String name )
  {
    super( name );

    FIDOProxy proxy = FIDOProxy.getFIDO();
    proxy.startClient();
  }

  /**
   *  Test the GetMeta command.
   */
  public void testGetMeta()
  {
    for (int i = 0; i < dataTypes.length; i++)
    {
      DataType dataType = dataTypes[ i ];

      FIDORequest request = FIDORequestFactory.createGetMetaDataRequest( dataType );

      //  Print out the request
      System.out.println( request );

      //  Get meta data if indicated.
      if( getMetaData[ i ] )
      {
        FIDOResponse response = request.getResponse();
        //  Print out the response
        System.out.println( response );
      }
    }
  }

  /**
   *  Test the RegisterDataObserver command.
   */
  public void testRegisterDataObserver()
  {
    for( int i = 0; i < dataTypes.length; i++ )
    {
      DataType dataType = dataTypes[ i ];

      FIDORequest request = FIDORequestFactory.createRegisterDataObserverRequest( dataType );
      System.out.println( request );
      if( registerDataObserver[ i ] )
      {
        request.sendRequest( updateHandler );
      }

    }
  }

  /**
   *  Test the GetData command.
   */
  public void testGetData()
  {
    for( int i = 0; i < dataTypes.length; i++ )
    {
      DataType dataType = dataTypes[ i ];
      FIDORequest request = FIDORequestFactory.createGetDataRequest( dataType );
      request.addUnitConverter( StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.FAHRENHEIT ) );
      request.addUnitConverter( StaticUnitConverter.makeConverter( StaticUnitConverter.METERS_PER_SECOND, StaticUnitConverter.MILES_PER_HOUR ) );
      request.setDateRange( CalendarWrapper.valueOf( "2001-11-26 12:00:00" ), CalendarWrapper.valueOf( "2001-11-26 13:00:00" ) );

      //  Set the site code
      String siteCode = siteCodes[ i ];
      if( siteCode != null )
      {
        request.setSiteCode( siteCode );
      }

      //  Set specific data type constraints.
      String strDataType = dataType.getDataType();
      if( strDataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_PROFILER ) )
      {
        //  Set the profiler specific constraints
        request.setType( "W" );
      }
      else if( strDataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING ) )
      {
        //  Set the light
        request.addConstraint( new ValueConstraint( ConstraintType.AMPLITUDE, new Integer( -14 ) ) );
      }

      //  Print out the request
      System.out.println( request );

      //  Get data if indicated.
      if( getData[ i ] )
      {
        FIDOResponse response = request.getResponse();
        //  Print out the response
        System.out.println( response );
      }

    }
  }

  public static void main( String [] args )
  {
    FIDOProxy.getFIDO().setPingStrategy( FIDOProxy.PING_STRATEGY_NEVER );
    FIDORequestFactoryTest tester = new FIDORequestFactoryTest( "Test" );

    //tester.testGetMeta();
    //tester.testRegisterDataObserver();
    tester.testGetData();
  }
}


