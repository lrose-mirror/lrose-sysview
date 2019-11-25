// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.util.unit.DerivedFields;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.*;

/**
 * Title:  SoundingInterpolate
 * Description:  Interpolates sounding data on pressure or height levels. * Company:
 * @author  Hank Fisher
 * @version 1.0
 */

public class SoundingInterpolate implements IDBDataConst, IDataConst
{

  public SoundingInterpolate()
  {
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Interpolates Variables in a DataSet to height levels specified
   * by interval.
   *
   * @param DataSet ds  The data set you want interpolated.        DOES THIS ASSUME HEIGHT AGL or ASL?!?!?!
   * @param int interval  The height interval for the levels i.e. 300meters
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void heightInterpolate( DataSet ds, int interval ) throws Throwable
  {
    Variable heightVarTemp      = (Variable)ds.findVariable( DB_HGHT );
    int heightData[][] = null;
    if( ds.findVariable( DB_HGHT )  == null )
    {
      Log.debug( DB_HGHT+" not found in dataset ");
      throw( new Throwable( DB_HGHT+" not found in dataset SoundingInterpolate.heightInterpolate" ) );
    }
    else
    {
      heightData          = (int[][])heightVarTemp.getData();
      if( heightData.length < 1 )
      {
        Log.debug( DB_HGHT+" does not contain data " );
        throw( new Throwable( DB_HGHT+" did not come into the interpolator with data " ) );
      }
      if( heightData[0].length < 1 )
      {
        Log.debug( DB_HGHT+" does not contain data ");
        throw( new Throwable( DB_HGHT+" did not come into the interpolator with data " ) );
      }
    }

    double maxHeight      = getMaxHeight( heightData );
    double minHeight      = heightData[0][0];
    int numLevels         = (int)( (maxHeight - minHeight) / interval);
    double[][] interpedData = new double[1][ numLevels ];
    int height;
    int heightVar[][]       = new int[1][ numLevels ];
    int heightIndex       = 0;
    int rawHeightIndex;
    Dimension dims[];
    double[][] data;

      //**** Loop throught the variables ****//
      for( int i = 0; i < ds.getNumVariables(); i++ )
      {
        Variable v = (Variable)ds.getVariable( i );
        dims = v.getDimensions();

        if( dims.length == 1 )
        {
          //Do nothing to the 1 dimensional variables
        }
        else if( v.getName().equals( DB_HGHT ) )
        {
          heightVar[0][0] = (int)Math.round(minHeight);
          for( int j = 1; j < heightVar[0].length; j++ )
          {
            heightVar[0][j] = heightVar[0][ j-1 ]+interval;
          }
          v.setData( heightVar );
        }
        else
        {
          height = ( (int) ( heightData[0][0] / interval ) + 1 ) * interval;
          heightIndex = 0;
          interpedData = new double[1][ numLevels ];
          while ( height < maxHeight && heightIndex < numLevels )
          {
            //**** Change heights to double for the interpolation ****//
            //**** round them back to ints when we put them in the data set ****//
            if( v.getName().equals( DB_HGHT ) )
            {
              int[][] intData = (int[][])v.getData();
              data = new double[ intData.length ][];
              for( int x = 0; x < intData.length; x++ )
              {
                data[x] = new double[ intData[x].length ];

                for( int y = 0; y < intData[x].length; y++ )
                {
                  data[x][y] = (double)intData[x][y];
                }
              }
            }
            else
            {
              data = (double[][])v.getData();
            }

            rawHeightIndex = 1;
            while( height > heightData[0][ rawHeightIndex ] && rawHeightIndex < heightData[0].length-1 )
              rawHeightIndex++;

            //**** Grab the observation data and height values surrounding the ****//
            //**** height level we wish to interpolate to                      ****//
            double heightAbove = heightData[0][ rawHeightIndex ];
            double heightBelow = heightData[0][ rawHeightIndex  - 1 ];
            double dataAbove = data[0][ rawHeightIndex ];
            double dataBelow = data[0][ rawHeightIndex  - 1 ];

            //**** Check for bad values and interpolate between the nearest good values ****//
            int badValueIndex = rawHeightIndex - 1;
            while( dataAbove == MISSING_DOUBLE && badValueIndex < heightData[0].length-1 )
            {
              dataAbove = data[0][ badValueIndex + 1 ];
              badValueIndex++;
            }
            while( dataBelow == MISSING_DOUBLE && badValueIndex > 0 )
            {
              dataBelow = data[0][ badValueIndex - 1  ];
              badValueIndex--;
            }

            //**** If either one of the values are still bad/missing then ****//
            //**** fill the interped value with -9999                     ****//
            if( dataBelow == MISSING_DOUBLE || dataAbove == MISSING_DOUBLE )
            {
              interpedData[0][ heightIndex ] = MISSING_DOUBLE;
            }
            else
            {
              //**** Pressure is interpolated logrithmically, all other variables ****//
              //**** interpolate linearly.                                        ****//
              if( v.getName().equals( IDBDataConst.DB_PRES ) )
              {
                interpedData[0][ heightIndex ] = Math.exp(
                    ( Math.log( dataBelow ) * Math.log( heightAbove/height ) +
                    Math.log( dataAbove ) * Math.log( height/heightBelow ) ) /
                    Math.log( heightAbove / heightBelow )
                    );

              }
              else if( v.getName().equals( IDBDataConst.DB_DRCT ) )
              {
                double[][] speedData = (double[][]) ( ds.findVariable( IDBDataConst.DB_SPED ).getData() );
                double speedAbove = speedData[0][ rawHeightIndex ];
                double speedBelow = speedData[0][ rawHeightIndex  - 1 ];

                double uAbove = DerivedFields.calcUWind( dataAbove, speedAbove );
                double vAbove = DerivedFields.calcVWind( dataAbove, speedAbove );
                double uBelow = DerivedFields.calcUWind( dataBelow, speedBelow );
                double vBelow = DerivedFields.calcVWind( dataBelow, speedBelow );
                double uInter = ( ( ( uAbove - uBelow ) / ( heightAbove - heightBelow ) ) * ( height - heightBelow ) ) + uBelow;
                double vInter = ( ( ( vAbove - vBelow ) / ( heightAbove - heightBelow ) ) * ( height - heightBelow ) ) + vBelow;

                interpedData[0][ heightIndex ] = DerivedFields.calcWindDirection( uInter, vInter );
              }
              else
              {
                interpedData[0][ heightIndex ] = ( ( ( dataAbove - dataBelow ) / ( heightAbove - heightBelow ) ) *
                    ( height - heightBelow ) ) + dataBelow;
              }
            }

            height += interval;
            heightIndex++;

          }
          v.setData( interpedData );
        }
      }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Interpolates Variables in a DataSet to pressure levels specified
   * by interval.
   *
   * @param DataSet ds  The data set you want interpolated.
   * @param int interval  The pressure interval for the levels i.e. 50mb
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void pressureInterpolate( DataSet ds, int interval ) throws Throwable
  {
    Variable pressureVarTemp = null;
    double pressureData[][] = null;
    if( ds.findVariable( DB_PRES )  == null )
    {
      Log.debug( DB_PRES+" not found in dataset ");
      throw( new Throwable( DB_PRES+" not found in dataset SoundingInterpolate.pressureInterpolate" ) );
    }
    else
    {
      pressureVarTemp      = (Variable)ds.findVariable( DB_PRES );
      Dimension dims[] = (Dimension[])pressureVarTemp.getDimensions();
      pressureData         = (double[][])pressureVarTemp.getData();
      if( pressureData.length < 1 )
      {
        Log.debug( DB_PRES+" does not contain data ");
        throw( new Throwable( DB_PRES+" did not come into the interpolator with data " ) );
      }
      if( pressureData[0].length < 1 )
      {
        Log.debug( DB_PRES+" does not contain data " );
        throw( new Throwable( DB_PRES+" did not come into the interpolator with data " ) );
      }
    }
    double minPressure            = getMinPressure( pressureData );
    double maxPressure            = pressureData[0][0] - ( pressureData[0][0] % 25 );
    int numLevels                 = (int)( (maxPressure - minPressure) / interval)+1;
    double[][] interpedData       = new double[1][ numLevels ];
    int pressure;
    int pressureVar[][]           = new int[1][ numLevels ];
    int pressureIndex             = 0;
    int rawPressureIndex;
    Dimension dims[];
    double[][] data = null;

    //**** Loop throught the variables ****//
    for( int i = 0; i < ds.getNumVariables(); i++ )
    {
      Variable v = (Variable)ds.getVariable( i );
      dims = v.getDimensions();

      //**** Grab only the multidimensional vars, not the description variables ****//
      if( dims.length > 1 )
      {
        pressure = (int) maxPressure;
        pressureIndex = 0;
        interpedData = new double[1][ numLevels ];
        while ( pressure > minPressure )
        {
          //**** Change heights to double for the interpolation ****//
          //**** round them back to ints when we put them in the data set ****//
          if( v.getName().equals( DB_HGHT ) )
          {
            int[][] intData = (int[][])v.getData();
            for( int x = 0; x < intData.length; x++ )
              for( int y = 0; y < intData[x].length; y++ )
                data[x][y] = (double)intData[x][y];
          }
          else
          {
            data = (double[][])v.getData();
          }
          rawPressureIndex = 1;
          while( pressure < pressureData[0][ rawPressureIndex ] && rawPressureIndex > 0 && rawPressureIndex < pressureData[0].length-1 )
            rawPressureIndex++;

          //**** Grab the observation data and pressure values surrounding the ****//
          //**** pressure level we wish to interpolate to                      ****//
          double pressureAbove = pressureData[0][ rawPressureIndex ];
          double pressureBelow = pressureData[0][ rawPressureIndex -1 ];
          double dataAbove = data[0][ rawPressureIndex ];
          double dataBelow = data[0][ rawPressureIndex -1 ];

          //**** Check for bad values and interpolate between the nearest good values ****//
          int badValueIndex = rawPressureIndex - 1;
          while( dataAbove == MISSING_DOUBLE && badValueIndex < pressureData[0].length-1 )
          {
            dataAbove = data[0][ badValueIndex + 1 ];
            badValueIndex++;
          }
          while( dataBelow == MISSING_DOUBLE && badValueIndex > 0 )
          {
            dataBelow = data[0][ badValueIndex - 1  ];
            badValueIndex--;
          }

          //**** If either one of the values are still bad/missing then ****//
          //**** fill the interped value with -9999                     ****//
          if( dataBelow == MISSING_DOUBLE || dataAbove == MISSING_DOUBLE || pressure > pressureData[0][0] )
          {
            interpedData[0][ pressureIndex ] = MISSING_DOUBLE;
          }
          else
          {
            if( v.getName().equals( DB_PRES ) )
            {
              interpedData[0][ pressureIndex ] = pressure;
            }
            else if( v.getName().equals( IDBDataConst.DB_DRCT ) )
            {
              double[][] speedData = (double[][]) ( ds.findVariable( IDBDataConst.DB_SPED ).getData() );
              double speedAbove = speedData[0][ rawPressureIndex ];
              double speedBelow = speedData[0][ rawPressureIndex  - 1 ];

              double uAbove = DerivedFields.calcUWind( dataAbove, speedAbove );
              double vAbove = DerivedFields.calcVWind( dataAbove, speedAbove );
              double uBelow = DerivedFields.calcUWind( dataBelow, speedBelow );
              double vBelow = DerivedFields.calcVWind( dataBelow, speedBelow );
              double uInter = ( ( ( uAbove - uBelow ) / ( pressureAbove - pressureBelow ) ) * ( pressure - pressureBelow ) ) + uBelow;
              double vInter = ( ( ( vAbove - vBelow ) / ( pressureAbove - pressureBelow ) ) * ( pressure - pressureBelow ) ) + vBelow;

              interpedData[0][ pressureIndex ] = DerivedFields.calcWindDirection( uInter, vInter );
            }
            else
            {
              interpedData[0][ pressureIndex ] = ( ( (dataAbove-dataBelow) / (pressureAbove - pressureBelow) ) *
                  (pressure - pressureBelow) ) + dataBelow;
            }

          }
          pressure -= interval;
          pressureIndex++;
        }
        //**** Change heights to double for the interpolation ****//
        //**** round them back to ints when we put them in the data set ****//
        if( v.getName().equals( DB_HGHT ) )
        {
          int[][] intInterpedData = new int[ interpedData.length ][];
          for( int x = 0; x < interpedData.length; x++ )
          {
            intInterpedData[x] = new int[ interpedData[x].length ];
            for( int y = 0; y < interpedData[x].length; y++ )
              intInterpedData[x][y] = (int)Math.round( interpedData[x][y] );
          }
          v.setData( intInterpedData );
        }
        else
        {
          v.setData( interpedData );
        }
      }
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Returns the maximum height for this sounding.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  private double getMaxHeight( int[][] heightData  )
  {
    int maxheight = 0;
    for( int i = 0; i < heightData[0].length; i++ )
    {
      if ( heightData[0][i] >  maxheight )
        maxheight = heightData[0][i];
    }
    return maxheight;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Returns the minimum or top of the atmosphere pressure for
   * this sounding.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  private double getMinPressure( double[][] pressureData  )
  {
    double minpressure = 1000;
    for( int i = 0; i < pressureData[0].length; i++ )
    {
      if ( pressureData[0][i] <  minpressure && pressureData[0][i] != -9999 )
        minpressure = pressureData[0][i];
    }
    return minpressure;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Returns the max or ground level pressure of this
   * sounding.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  private double getMaxPressure( double[][] pressureData  )
  {
    double maxpressure = 0;
    for( int i = 0; i < pressureData[0].length; i++ )
    {
      if ( pressureData[0][i] > maxpressure )
        maxpressure = pressureData[0][i];
    }
    return maxpressure;
  }

  /**
   * Used with the test main class.  Move to its own test class 1.2
   * @return
   */
  private static DataSet getTestDataSet()
  {
    // big hack
    FileInputStream in = null;
    ObjectInputStream objectIn = null;

    try
    {
      // This method will not work unless you fill something
      // useful in for FileInputStream.  It needs a sounding
      // file.
      in = new FileInputStream( "" );
      objectIn = new ObjectInputStream( in );
      DataSet ds = (DataSet) objectIn.readObject();
      return ds;
    }
    catch( Throwable t )
    {
       /** I can do this because this is a main helper class */
       t.printStackTrace();
    }
    finally
    {
      // Close this stuff no matter what
      try
      {
        in.close();
        objectIn.close();
      }
      catch( Throwable t )
      {
      }
    }
    return null;
  }

  public static void main( String[] args )
  {
    DataSet ds = getTestDataSet();
    SoundingInterpolate si = new SoundingInterpolate();
    try
    {
      si.heightInterpolate( ds, 300 );
    }
    catch(Throwable t )
    {
      t.printStackTrace();
    }
    System.out.println( "TEST " + ds );
  }
}


