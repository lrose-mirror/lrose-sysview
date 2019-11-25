// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.time.CalendarWrapper;

public class GetAvailableData
{

  public GetAvailableData()
  {
  }

  public static void main( String[] args )
  {
    try
    {
      EnvironmentVariables.init( args );

      String dataType = EnvironmentVariables.get( "dataType", "Surface" );
      String minDate = EnvironmentVariables.get( "minDate", "1970-01-01 00:00:00" );
      String maxDate = EnvironmentVariables.get( "maxDate", CalendarWrapper.now().toString() );
      String minLat = EnvironmentVariables.get( "minLat", "-90" );
      String maxLat = EnvironmentVariables.get( "maxLat", "90" );
      String minLon = EnvironmentVariables.get( "minLon", "-180" );
      String maxLon = EnvironmentVariables.get( "maxLon", "180" );
      double minLatDouble = -90, maxLatDouble = 90, minLonDouble = -180, maxLonDouble = 180;
      try
      {
        minLatDouble = Double.valueOf( minLat ).doubleValue();
        maxLatDouble = Double.valueOf( maxLat ).doubleValue();
        minLonDouble = Double.valueOf( minLon ).doubleValue();
        maxLonDouble = Double.valueOf( maxLon ).doubleValue();
      }
      catch( Throwable t )
      {
        System.err.println( "Invalid latitude or longitude value: " + t );
      }

      FIDORequest request = FIDORequestFactory.createGetAvailableDataRequest( DataType.getDataType( dataType ) );
      request.addConstraint( new MinMaxConstraint( ConstraintType.CONSTRAINT_DATETIME,
          CalendarWrapper.valueOf( minDate ), CalendarWrapper.valueOf( maxDate ) ) );
      if( dataType.equals( DataType.SATELLITE.toString() ) )
      {
        request.addConstraint( new ValueConstraint( ConstraintType.TYPE, EnvironmentVariables.get( "type", "VIS" ) ) );
      }
      request.setBoundingBox( new edu.ucar.rap.fido.data.LatLonBoundingBox( minLatDouble, maxLatDouble,
          minLonDouble, maxLonDouble ) );

      FIDOConnection connection = new FIDOConnection( EnvironmentVariables.get( "FIDO_SERVER_HOST", FIDOProxy.DEFAULT_HOST ),
          FIDOProxy.DEFAULT_PORT );
      if( ! connection.connect() )
      {
        System.err.println( "Couldn't connect to FIDO." );
        System.exit( 1 );
      }

      FIDOResponse response = connection.sendRequest( request );
      DataSet ds = response.getDataSet();
      Variable dt = ds.findVariable( "dt" );
      long [] times = (long [])dt.getData();
      for( int i = 0; i < times.length; i++ )
      {
        CalendarWrapper cw = new CalendarWrapper( times[ i ] );
        System.out.println( "times[ " + i + "] = " + cw );
      }

      connection.disconnect();
    }
    catch( Throwable t )
    {
      System.err.println( "Couldn't get availabe valid times." );
      t.printStackTrace();
    }
  }
}


