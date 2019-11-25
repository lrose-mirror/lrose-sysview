// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.msg.*;
import java.util.*;

public class DataConversionBadValueToNaNDecorator extends DataSetDecorator
{

  /**
   *  Create a new DataConversionBadValueToNaNDecorator instance.
   *
   *  @param ids The data set.
   */
  public DataConversionBadValueToNaNDecorator( IDataSet ids, HashMap params )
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
      doNaNConversion( response );
    }
    catch( Throwable t)
    {
      response.error( "DataConversionBadValueToNaNDecorator ", t );
    }
  }

  /**
   *  Convert the bad values for all double[] and float[] data to NaN.
   */
  public void doNaNConversion( Msg response )
  {
    int numVars = component.getNumVariables();
    for( int i = 0; i < numVars; i++ )
    {
      Variable var = component.getVariable( i );
      Attribute attBadValue = var.findAttribute( IDataConst.ATTRIBUTE_BAD_VALUE );
      if( attBadValue == null )
      {
        continue;
      }
      String strBadValue = (String)attBadValue.getValue();

      Object data = var.getData();
      if( data instanceof double[] )
      {
        try
        {
          double badValue = Double.valueOf( strBadValue ).doubleValue();
          convertDoubleArray( (double[])data, badValue );
        }
        catch( Throwable t )
        {
          response.error("Couldn't convert string to double", t );
        }
      }
      else if( data instanceof float[] )
      {
        try
        {
          float badValue = Float.valueOf( strBadValue ).floatValue();
          convertFloatArray( (float[])data, badValue );
        }
        catch( Throwable t )
        {
          response.error("Couldn't convert string to float",  t );
        }
      }
    }
  }

  /**
   *  Convert the bad values in a double[] to NaN.
   */
  protected void convertDoubleArray( double [] data, double badValue )
  {
    for( int i = 0; i < data.length; i++ )
    {
      if( data[ i ] == badValue )
      {
        data[ i ] = Double.NaN;
      }
    }
  }

  /**
   *  Convert the bad values in a float[] to NaN.
   */
  protected void convertFloatArray( float [] data, float badValue )
  {
    for( int i = 0; i < data.length; i++ )
    {
      if( data[ i ] == badValue )
      {
        data[ i ] = Float.NaN;
      }
    }
  }

}


