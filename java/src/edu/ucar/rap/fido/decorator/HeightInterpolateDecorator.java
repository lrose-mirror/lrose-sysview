// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.msg.*;

import java.io.*;
import java.util.*;


/**
 * Title:
 * Description:
 * Company:
 * @author Hank Fisher
 * @version $Id: HeightInterpolateDecorator.java,v 1.26 2012/09/05 22:56:12 gaydos Exp $
 */

public class HeightInterpolateDecorator extends DataSetDecorator implements IDataConst
{
  private static final int DEFAULT_HEIGHT_INTERVAL = 300;

  private int interval = DEFAULT_HEIGHT_INTERVAL;

  public HeightInterpolateDecorator( IDataSet ids, HashMap params )
  {
    super(ids, params );

    Integer inter = (Integer)params.get( PARAM_HEIGHT_INTERPOLATE_INTERVAL );
    //If the user has set an interval use that, otherwise use default.
    if( inter != null  )
    {
      interval = inter.intValue();
    }
  }

  public void decorate( Msg response )
  {
    try
    {
      if( params.size() > 0 )
        doHeightInterpolate( response );
    }
    catch( Throwable t)
    {
      response.error( "HeightInterpolateDecorator ", t );
    }
  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * doHeightInterpolate creates a HeightInterpolator, grabs the data
   * that it needs from the incoming dataset, interpolates all 4 dimensional
   * fields onto new height levels and puts the data back on the data set.
   * @param response success message or message full of errors.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void doHeightInterpolate( Msg response )
  {
    try
    {
      /* check to see if we have data to interpolate */
      DataSet dataSet = getDataSet();
      if( dataSet == null || ! dataSet.iterator().hasNext() )
      {
        response.error( "DataSet was null nothing to interpolate ", null);
        return;
      }

      edu.ucar.rap.fido.data.Variable heightVar;
      edu.ucar.rap.fido.data.Variable refHeightVar;
      Dimension dimTime = null;
      Dimension dimSigma = null;
      Dimension dimY    = null;
      Dimension dimX    = null;
      //Create new dimension since we are now interpolating to heigh levels
      Dimension dimHeightLevel = new edu.ucar.rap.fido.data.Dimension( VAR_LEVEL_HEIGHT );
      edu.ucar.rap.fido.data.Dimension[] threeDim = new Dimension[3];

      //Create a new height interpolator and grab and set the data that it needs.
      edu.ucar.rap.util.unit.HeightInterpolate interpolater = new edu.ucar.rap.util.unit.HeightInterpolate();
      double pstarData[][]   = (double[][])((Variable)findVariable( VAR_PSTAR )).getData();
      double sigmaData[]     = (double[])((Variable)findVariable( VAR_LEVEL_SIGMA )).getData();
      double terrainData[][] = (double[][])((Variable)findVariable( VAR_ELEVATION )).getData();
      interpolater.setSigmaValues( sigmaData );
      interpolater.setPstarValues( pstarData );
      interpolater.setTerrainValues( terrainData );

      Dimension dims[] = null;

      for( int i = 0; i < getNumVariables(); i++ )
      {
        Variable v = (Variable) getVariable( i );
        if( v != null )
        {
          dims = v.getDimensions();

          //**** Run through all possible dimensions and grab the ones we want ****//
          for( int j = 0; j < dims.length; j++ )
          {
            if( dims[j].getName().equals( DIM_TIME ) )
            {
              dimTime = dims[j];
            }
            else if( dims[j].getName().equals( DIM_LAT ) )
            {
              dimY = dims[j];
            }
            else if( dims[j].getName().equals( DIM_LON ) )
            {
              dimX = dims[j];
            }
            else if( dims[j].getName().equals( DIM_HALFLEVEL) )
            {
              dimSigma = dims[j];
            }
          }
          edu.ucar.rap.fido.data.Dimension[] fourDim  = { dimTime, dimHeightLevel, dimY, dimX };
          threeDim[0] = dimSigma;
          threeDim[1] = dimY;
          threeDim[2] = dimX;


          //**** If it is a 4 dimensional variable, interpolate it ****//
          boolean interpolateNaturalLogFlag = false;
          if( dims.length > 3 )
          {
            double[][][][] data = (double[][][][])v.getData();
            double[][][][] newData = new double[ data.length ][][][];
            for( int j = 0; j < data.length; j++ )
            {
              newData[j] = interpolater.interpolateField( data[j], interval, false );
            }
            if( newData != null && newData instanceof Serializable )
            {
              v.setData( (Serializable)newData );
              v.setDimensions( fourDim );
            }
          }
        }
      }

      DataSet ds = getDataSet();
      double[] heightData = interpolater.getHeightVar();
//      double[][][]refHeightData = interpolater.getRefHeight();
      if( heightData != null )
      {
        dimHeightLevel.setLength( heightData.length );
        heightVar = new edu.ucar.rap.fido.data.Variable( VAR_LEVEL_HEIGHT, dimHeightLevel, heightData);
        heightVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_METERS ) );
        ds.addDimension( dimHeightLevel );
        ds.insertVariable( heightVar,1 );
//      refHeightVar = new edu.ucar.rap.fido.data.Variable( "reference_height", threeDim, refHeightData );
//      refHeightVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_METERS ) );
      }
      // Since we are changing coordinates we need to get rid of the old
      // coordinate variables (deletes) and add the new height coordinate
      // (insert) at position 1 for Grads purposes.
      ds.deleteDimension( DIM_HALFLEVEL );
      ds.deleteDimension( DIM_FULLLEVEL );
      ds.deleteVariable( VAR_HALFLEVEL );
      ds.deleteVariable( VAR_FULLLEVEL );
      ds.deleteVariable( VAR_LEVEL_SIGMA );
    }
    catch( Throwable t )
    {
      response.error( "Unable to decorate data set", t );
      //Grab the data set and null it out because of errors.
      DataSet ds = getDataSet();
      ds = null;
    }
  }
}


