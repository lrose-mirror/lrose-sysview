// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

import java.lang.Math;
import edu.ucar.rap.util.log.*;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public class PressureInterpolate
{

  private double[] sigmaValues;
  private double[][] pstarValues;
  private double[][] terrainValues;
  /** The 1D pressure variable that goes in the data set */
  private double[] pressureVar;
  /** The 3d pressure values coming out of MM5 */
  private double[][][] pressureValues;
  private double pTop = 50;
  private double R = 287.04;
  private double G = 9.8;
  private double scaleHeight = R*256.0/G;
  private double topPressure;

  public PressureInterpolate()
  {
  }

  public void setTopPressure( double pressure )
  {
    topPressure = pressure;
  }
  /**
   * Sets the array of sigma values
   * @param values
   */
  public void setSigmaValues( double[] values )
  {
    sigmaValues = values;
  }

  /**
   * @return the array of sigma values.
   */
  public double[] getSigmaValues()
  {
    return sigmaValues;
  }

  /**
   * Sets the 3D actual pressur values from the model.
   * sigma*pstar+ptop+PP
   * @param values
   */
  public void setPressureValues( double[][][] values )
  {
//    pressureValues = new double[ values.length ][ values[0].length ][ values[0][0].length ];
//    for( int levels = 0; levels < values.length; levels++ )
//    {
//      for( int y = 0; y < values[levels].length; y++ )
//      {
//        for( int x = 0; x < values[levels][y].length; x++ )
//        {
//          /** convert from pascals to mb/hectopascals */
//          pressureValues[levels][y][x] = values[levels][y][x]/100.0;
//        }
//      }
//    }
    pressureValues = values;
  }

  public double[][][] getPressureValues()
  {
    return pressureValues;
  }
  /**
   * Sets the double array of pstar values.
   * @param values
   */
  public void setPstarValues( double[][] values )
  {
    pstarValues = values;
  }

  /**
   *
   * @return the double array of pstar values.
   */
  public double[][] getPstarValues()
  {
    return pstarValues;
  }

  /**
   * Sets the double array of terrain values.
   * @param values
   */
  public void setTerrainValues( double[][] values )
  {
    terrainValues = values;
  }

  /**
   *
   * @return the double array of terrain values.
   */
  public double[][] getTerrainValues()
  {
    return terrainValues;
  }

  /**
   * @return The array of pressure values.
   */
  public double[] getPressureVar()
  {
    return pressureVar;
  }

  /**
   * Sets the top of the atmosphere in mb.
   * @param top
   */
  public void setPTop( double top )
  {
    pTop = top;
  }

  /**
   *
   * @return the top of the atmosphere values (mb).
   */
  public double getPTop()
  {
    return pTop;
  }


  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Calculates the reference pressure which is the mb value at each
   * sigma level which is what we are converting from.
   * @return  3d array of pressure values.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[][][] calculateReferencePressure()
  {
    double referenceP[][][] = new double[ sigmaValues.length ][][];

    //**** i = levels, j = Y, k = X ****//
    for( int i = 0; i < sigmaValues.length; i ++ )
    {
      referenceP[i] = new double[ pstarValues.length ][];
      for( int j = 0; j < pstarValues.length; j++ )
      {
        referenceP[i][j] = new double[ pstarValues[j].length ];
        for( int k = 0;  k < pstarValues[0].length; k++ )
        {
           referenceP[i][j][k] = ( (pstarValues[j][k]/100.0) * sigmaValues[i]) + pTop;
        }
      }
    }
    return referenceP;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Interpolates a given atmospheric field from sigma levels to
   * pressure above ground coordinates.
   *
   * @param field is the atmospheric field to be interpolated
   * @param increment in mb. Interpolates to every <increment> levels.
   * @param logFlag.  Interpolate linearly or logarithmically.
   * @return 3d array of values represent on levels of height above ground.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[][][] interpolateField( double[][][] field, int increment, boolean logFlag, boolean geopFlag )
  {

    int pressureIndex, refPressureIndex;
    double pressureabove, pressurebelow;
//    double topPressure = calculateTopPressure( referencePressure, increment );
    double pressure = topPressure;
    int numLevels = (int)((1000-topPressure)/increment) + 1;
    int yDim = field[0].length;
    int xDim = field[0][0].length;
    int yDim_1 = yDim-1;
    int xDim_1 = xDim-1;

    double[][][] interpedField = new double[ numLevels ][ yDim ][ xDim ];
    pressureVar = new double[ numLevels ];
    while( pressure <= 1000 )
    {
      pressureIndex = (int)(pressure/increment - topPressure/increment);
      pressureVar[ pressureIndex ] = pressure;
//      Log.verbose( "PressureInterpolate "+pressureIndex+" "+pressure);
      for( int level = 0; level < field.length; level++ )
      {
//        interpedField[pressureIndex] = new double[ field[0].length ][];
        for( int y = 0; y < yDim; y++ )
        {
//          interpedField[pressureIndex][y] = new double[ field[0][y].length ];
          for( int x = 0; x < xDim; x++ )
          {
            // This is a bunch of crappy code that deals with the fact
            // that most fields of mm5 output have null values for the
            // last row and last column.  I mirror the second to last row
            // and second to last column for the last ones.
            if( x == xDim_1 && y == yDim_1 )
            {
              interpedField[ pressureIndex ][y][x] = interpedField[pressureIndex][y-1][x-1];
            }
            else if( x == xDim_1 )
            {
              interpedField[ pressureIndex ][y][x] = interpedField[ pressureIndex][y][x-1];
            }
            else if( y == yDim_1 )
            {
              interpedField[ pressureIndex ][y][x] = interpedField[ pressureIndex ][y-1][x];
            }
            else
            {
              refPressureIndex = 0;
//              Log.verbose( "PressureInterpolate "+referencePressure.length );
              while( pressureValues[ refPressureIndex ][y][x]/100.0 < pressure && refPressureIndex < pressureValues.length-1 )
              {
                refPressureIndex++;
              }
              pressureabove = pressureValues[ refPressureIndex-1 ][y][x]/100.0;
              pressurebelow = pressureValues[ refPressureIndex ][y][x]/100.0;
              if ( pressurebelow < pressure )
              {
                interpedField[ pressureIndex][y][x] = -9999.0;
              }
              else
              {
                if( !logFlag )
                {
                  double temp1 = field[ refPressureIndex - 1 ][y][x];
                  double temp2 = field[ refPressureIndex ][y][x];

                  try
                  {
                    interpedField[ pressureIndex ][y][x] = ( ( (temp1-temp2) /
                                           (pressureabove - pressurebelow) ) *
                                           (pressure - pressurebelow) ) + temp2;
                  }
                  catch( ArrayIndexOutOfBoundsException e )
                  {
                    Log.error("HeightInterpolater "+refPressureIndex+" "+y+" "+x+
                                     " "+pressure+" "+pressureIndex+" "+level, e );
                    return null;
                  }
                }
                else if( geopFlag )
                {
                  double dataAbove = field[ refPressureIndex-1 ][y][x];
                  double dataBelow = field[ refPressureIndex ][y][x];
                  double result;
                  double dataAbove2 = Math.exp( -dataAbove/scaleHeight );
                  double dataBelow2 = Math.exp( -dataBelow/scaleHeight );

                  result = ( ( ( dataAbove2-dataBelow2 ) /
                               ( pressureabove - pressurebelow ) ) *
                               ( pressure - pressurebelow ) ) + dataBelow2;
                  result = -scaleHeight*Math.log( result );
//                  result = Math.exp(
//                             ( Math.log( dataBelow ) * Math.log( pressureabove/pressure ) +
//                             Math.log( dataAbove ) * Math.log( pressure/pressurebelow ) ) /
//                             Math.log( pressureabove/pressurebelow )
//                           );
                  interpedField[ pressureIndex ][y][x] = result;
                }
                else if( logFlag && !geopFlag )
                {
                  interpedField[ pressureIndex ][y][x] = pressureVar[ pressureIndex ];
                }

              }

            }

          }
        }
      }
      pressure+=increment;
    }
    return interpedField;
  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Calculate the smallest pressure value that will be interpolated.
   * @param referencePressure
   * @param increment
   * @return double value of the top of the data (mb)
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double calculateTopPressure( double[][][] referencePressure, int increment )
  {
    double minPressure = referencePressure[0][0][0]/100.0;
    for( int y = 0; y < referencePressure[0].length; y++ )
    {
      for( int x = 0; x < referencePressure[0][y].length; x++ )
      {
        minPressure = Math.max( minPressure, referencePressure[0][y][x]/100.0 );
      }
    }
    return ((int)(minPressure/increment)+1)*increment;
  }
}


