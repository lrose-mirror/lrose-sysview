// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataConversionPopulationControlDecorator
//
//  $Id: DataConversionPopulationControlDecorator.java,v 1.14 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;

import java.util.*;

/**
 *  This class thins out data by removing some of the data points.
 */
public class DataConversionPopulationControlDecorator extends DataSetDecorator
{
  private static final double PERCENT_LIGHTNING = 10.0;

  /**
   *  Create a new DataConversionPopulationControlDecorator instance.
   *
   *  @param ids The data set.
   *  @param params The decorator parameters.
   */
  public DataConversionPopulationControlDecorator( IDataSet ids, HashMap params )
  {
    super( ids, params );
  }

  /**
   *  Decorate the data set.
   */
  public void decorate( Msg response )
  {
    try
    {
      doPopulationControl( response );
    }
    catch( Throwable t)
    {
      response.error( "DataConversionPopulationControlDecorator ", t  );
    }
  }

  /**
   *  Remove some data points from the data.
   */
  public void doPopulationControl( Msg response )
  {
    Log.debug( "DataConversionPopulationControlDecorator.doPopulationControl()" );
    String dataType = getDataType();

    if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING ) )
    {
      Variable timeVar = component.findVariable( IDBDataConst.DB_TIMESTAMP );
      long [] time = (long [])timeVar.getData();
      Variable latVar = component.findVariable( IDBDataConst.DB_LATITUDE );
      double [] lat = (double [])latVar.getData();
      Variable lonVar = component.findVariable( IDBDataConst.DB_LONGITUDE );
      double [] lon = (double [])lonVar.getData();
      Variable ampVar = component.findVariable( IDBDataConst.DB_AMPLITUDE );
      int [] amp = (int [])ampVar.getData();

      Dimension dimIndex = component.findDimension( IDataConst.DIM_INDEX );
      int numData = dimIndex.getLength();
      int newNumData = (int)( ( numData * PERCENT_LIGHTNING ) / 100.0 );
      dimIndex.setLength( newNumData );

      Log.debug( "Reducing " + dataType + "data set from " + numData + " to " + newNumData + " elements" );
      long [] newTime = new long[ newNumData ];
      double [] newLat = new double[ newNumData ];
      double [] newLon = new double[ newNumData ];
      int [] newAmp = new int[ newNumData ];

      for( int i = 0; i < newNumData; i++ )
      {
        int oldi = (int) (( i * 100.0 ) / PERCENT_LIGHTNING);
        newTime[ i ] = time[ oldi ];
        newLat[ i ] = lat[ oldi ];
        newLon[ i ] = lon[ oldi ];
        newAmp[ i ] = amp[ oldi ];
      }

      timeVar.setData( newTime );
      latVar.setData( newLat );
      lonVar.setData( newLon );
      ampVar.setData( newAmp );
    }
    else
    {
      response.warning( "DataConversionPopulationControlDecorator.doPopulationControl() - " +
                   "Population control not implemented for data type: " +
                   dataType, null );
    }

  }
}


