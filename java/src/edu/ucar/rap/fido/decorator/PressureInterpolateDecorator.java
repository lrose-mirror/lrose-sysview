// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.data.*;

import edu.ucar.rap.util.unit.PressureInterpolate;
import java.io.*;
import java.util.*;

/**
 * Title: PressureInterpolate Decorator
 * Description:  This takes a dataset and assumes it is on sigma levels.  It
 * then grabs the variables it needs from the data set and interpolates all
 * 4 dimensional fields onto new pressure levels (default = every 25 millibars). * Company:
 * @author Hank Fisher
 * @version 1.0
 */
public class PressureInterpolateDecorator extends DataSetDecorator implements IDataConst
{

  private static final int DEFAULT_PRESSURE_INTERVAL = 25;
  private int interval = DEFAULT_PRESSURE_INTERVAL;

  public PressureInterpolateDecorator(IDataSet ids, HashMap params )
  {
    super(ids, params );
    Integer inter = (Integer)params.get( PARAM_PRESSURE_INTERPOLATE_INTERVAL );
    //If user has specified a pressure interval use that, otherwise default.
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
      {
        doPressureInterpolate( response );
      }
    }
    catch( Throwable t)
    {
      response.error( "PressureInterpolateDecorator ",t );
    }
  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * doPressureInterpolate grabs the variables it needs from the data set,
   * creates a pressure interpolator and then interpolates all 4 dimensional
   * variables to new pressure levels.
   *
   *@param response  the message that returns success or a bunch of errors
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void doPressureInterpolate( Msg response )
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

      edu.ucar.rap.fido.data.Variable pressureVar;
      Dimension dimTime = null;
      Dimension dimY    = null;
      Dimension dimX    = null;
      Dimension dimPressureLevel = new edu.ucar.rap.fido.data.Dimension( VAR_LEVEL_PRESSURE );

      /* Grab the variables that the interpolator needs and set the information */
      PressureInterpolate interpolater     = new PressureInterpolate();
      Variable            pstarVariable    = findVariable( VAR_PSTAR );
      Variable            sigmaVariable    = findVariable( VAR_LEVEL_SIGMA );
      Variable            terrainVariable  = findVariable( VAR_ELEVATION );
      Variable            pressureVariable = findVariable( VAR_PRESSURE );

      /* pstar must be available for pressure interpolation */
      if( pstarVariable == null )
      {
        response.warning("Must have PSTAR variable for pressure interpolation",null );
        return;
      }
      /* sigma must be available for pressure interpolation */
      if( sigmaVariable == null )
      {
        response.warning("Must have SIGMA variable for pressure interpolation",null );
        return;
      }
      /* terrain must be available for pressure interpolation */
      if( terrainVariable == null )
      {
        response.warning("Must have TERRAIN variable for pressure interpolation" ,null );
        return;
      }
      /* pressure must be available for pressure interpolation */
      if( pressureVariable == null )
      {
        response.warning("Must have PRESSURE variable for pressure interpolation" , null );
        return;
      }

      /* grab the data values */
      double pstarData[][]           = (double[][]) pstarVariable.getData();
      double sigmaData[]             = (double[])   sigmaVariable.getData();
      double terrainData[][]         = (double[][]) terrainVariable.getData();
      double pressureVarData[][][][] = (double[][][][]) pressureVariable.getData();

      interpolater.setSigmaValues( sigmaData );
      interpolater.setPstarValues( pstarData );
      interpolater.setTerrainValues( terrainData );

      Dimension dims[];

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
          }
          edu.ucar.rap.fido.data.Dimension[] fourDim  = { dimTime, dimPressureLevel, dimY, dimX };


          //**** If it is a 4 dimensional variable, interpolate it ****//
          boolean interpolateNaturalLogFlag = false;
          if( dims.length > 3 )
          {
            double[][][][] data = (double[][][][])v.getData();
            double[][][][] newData = new double[ data.length ][][][];

            double topPressure = 0.0;
            double tempTop;
            for( int j = 0; j < data.length; j++ )
            {
              /** For the initial time, set the top pressure */
              tempTop = interpolater.calculateTopPressure( pressureVarData[j],interval );
              if( tempTop > topPressure )
                topPressure = tempTop;
            }
            interpolater.setTopPressure( topPressure );
            for( int j = 0; j < data.length; j++ )
            {

              /** Set pressure values for each time */
              interpolater.setPressureValues( pressureVarData[j] );

              /** Must interpolate geopotential height logarithmically */
              if( v.getName().equals( VAR_GEOP )  )
                newData[j] = interpolater.interpolateField( data[j], interval, true, true );
              else if( v.getName().equals( VAR_PRESSURE ) )
              {
                //Do nothing since we replace pressure with the constant pressure levels
              }
              else
                newData[j] = interpolater.interpolateField( data[j], interval, false, false );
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

      //Grab the new pressure level data from the interpolator and create
      //a new dimension and variable for inclusion into the DataSet.
      double[] pressureData = interpolater.getPressureVar();
      if( pressureData != null )
      {
        dimPressureLevel.setLength( pressureData.length );
        pressureVar = new Variable( VAR_LEVEL_PRESSURE, dimPressureLevel, pressureData);
        pressureVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_MILLIBARS ) );
        ds.addDimension( dimPressureLevel );
        ds.insertVariable( pressureVar, 1 );
      }
      //Delete the old level information and add the new pressure level
      //data into the data set.  Insert into position 1 for Grads reasons.
      ds.deleteDimension( DIM_HALFLEVEL );
      ds.deleteDimension( DIM_FULLLEVEL );
      ds.deleteVariable( VAR_PRESSURE );
      ds.deleteVariable( VAR_HALFLEVEL );
      ds.deleteVariable( VAR_FULLLEVEL );
      ds.deleteVariable( VAR_LEVEL_SIGMA );
    }
    catch( Throwable t )
    {
      DataSet ds = getDataSet();
      response.error( "Pressure interpolation failed "+ds.toString() , t );
      //Set the DataSet = null because of errors.
      ds = null;
    }
  }
}


