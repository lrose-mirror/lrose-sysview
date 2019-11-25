// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:19 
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

public class HeightInterpolate
{

  private double[] sigmaValues;
  private double[][] pstarValues;
  private double[][] terrainValues;
  private double[] heightVar;
  private double[][][]refHeight;
  private double pTop = 50;

  public HeightInterpolate()
  {
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Set the array of sigma data to be used by other methods.
   * @param values
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void setSigmaValues( double[] values )
  {
    sigmaValues = values;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Return the array of sigma data that was used.
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[] getSigmaValues()
  {
    return sigmaValues;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Set the array of pstar data to be used by other methods.
   * @param values
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void setPstarValues( double[][] values )
  {
    pstarValues = values;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Return the array of pstar data that was used.
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[][] getPstarValues()
  {
    return pstarValues;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Set the elevation values to be used by other methods.
   * @param values
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void setTerrainValues( double[][] values )
  {
    terrainValues = values;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Return the array values of elevation data used.
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[][] getTerrainValues()
  {
    return terrainValues;
  }

  public double[] getHeightVar()
  {
    return heightVar;
  }

  public void setPTop( double top )
  {
    pTop = top;
  }

  public double[][][] getRefHeight()
  {
    return refHeight;
  }

  public double getPTop()
  {
    return pTop;
  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   *  Calculates the reference pressure which is the mb value at each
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
          try
          {
            referenceP[i][j][k] = (pstarValues[j][k]/100.0 * sigmaValues[i]) + pTop;
          }
          catch( Throwable t )
          {
            Log.error( "HeightInterpolate.calculateReferencePressure ",t);
            Log.error( "probably missing or bad pstar or sigma values ",t);
            return null;
          }
        }
      }
    }
    return referenceP;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Calculates the height above ground for each sigma level.
   * It requires reference pressure.
   * @return 3d array of height values.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[][][] calculateReferenceHeight()
  {
    double[][][] referenceP = null;
    double[][][] height = null;
    try
    {
      referenceP = calculateReferencePressure();
      height = new double[ referenceP.length ][][];
    }
    catch( Throwable t )
    {
      Log.error( "HeightInterpolate calculateReferenceHeight ",t);
      Log.error( "Reference pressure calculation didn't work ",t);
      return null;
    }
    double R = 287.04;
    double A = 50.0;
    double Ts0 = 290.0;
    double P00 = 1000.0;
    double g = 9.81;
    double temp1, temp2, temp3, temp4, temp5;
    temp1 = (R*A)/(2*g);
    temp3 = (R*Ts0/g);
    for( int i = 0; i < referenceP.length; i++ )
    {
      height[i] = new double[referenceP[i].length][];
      for( int j = 0; j < referenceP[i].length; j++ )
      {
        height[i][j] = new double[ referenceP[i][j].length ];
        for( int k = 0; k < referenceP[i][j].length; k++ )
        {
          temp1 = Math.log( referenceP[i][j][k]/P00);
          temp2 = temp1 * temp1;
          temp3 = -R*A*temp2/(2.0*g);
          temp4 = R*Ts0*temp1/g;
          // Adding the line below would calcuate heigh above sea level
          //height[i][j][k] = temp3 - temp4 - terrainValues[j][k];
          height[i][j][k] = temp3 - temp4;
        }
      }
    }
    return height;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Interpolates a given atmospheric field from sigma levels to
   * height above ground coordinates.
   *
   * @param field
   * @param increment
   * @param logFlag
   * @return 3d array of values represent on levels of height above ground.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double[][][] interpolateField( double[][][] field, int increment, boolean logFlag )
  {
    double[][][] referenceHeight = null;
    try
    {
      referenceHeight = calculateReferenceHeight();
    }
    catch( Throwable t )
    {
      Log.error( "HeightInterpolate.interpolateField refHeight is null",t);
      return null;
    }
    refHeight = referenceHeight;  //temporary output for debugging.
    int heightIndex, refHeightIndex;
    double heightabove, heightbelow;
    double topHeight = calculateTopHeight( referenceHeight, increment );
    double height = topHeight;

    double[][][] interpedField = new double[ (int)(topHeight/increment) ][][];
    heightVar = new double[ (int)(topHeight/increment) ];
    while( height > 0 )
    {
      heightIndex = (int)(topHeight/increment - height/increment);
      heightVar[ heightIndex ] = height;
      Log.verbose( "HeightInterpolate "+heightIndex+" "+height);
      for( int level = 0; level < field.length; level++ )
      {
        interpedField[heightIndex] = new double[ field[0].length ][];
        for( int y = 0; y < field[0].length; y++ )
        {
          interpedField[heightIndex][y] = new double[ field[0][y].length ];
          for( int x = 0; x < field[level][y].length; x++ )
          {
            // This is a bunch of crappy code that deals with the fact
            // that most fields of mm5 output have null values for the
            // last row and last column.  I mirror the second to last row
            // and second to last column for the last ones.
            if( x == field[level][y].length-1 && y == field[0].length-1 )
            {
              interpedField[ heightIndex ][y][x] = interpedField[heightIndex][y-1][x-1];
            }
            else if( x == field[level][y].length-1 )
            {
              interpedField[ heightIndex ][y][x] = interpedField[ heightIndex][y][x-1];
            }
            else if( y == field[0].length-1 )
            {
              interpedField[ heightIndex ][y][x] = interpedField[ heightIndex ][y-1][x];
            }
            else
            {

//
//  FIXED ArrayIndexOutOfBoundsException IN THIS LOOP
//
//              refHeightIndex = 0;
              refHeightIndex = 1;
//              while( referenceHeight[ refHeightIndex ][y][x] > height && refHeightIndex < referenceHeight.length - 1 )
              while( referenceHeight[ refHeightIndex ][y][x] > height && refHeightIndex < field.length - 2 )
              {
                double temp = referenceHeight[ refHeightIndex ][y][x];
                refHeightIndex++;
              }
              heightabove = referenceHeight[ refHeightIndex - 1 ][y][x];
              heightbelow = referenceHeight[ refHeightIndex ][y][x];
              if ( heightbelow > height )
              {
                interpedField[ heightIndex][y][x] = -9999.0;
              }
              else
              {
                // Most variables are interpolated linearly
                if( !logFlag )
                {
                  try
                  {
                    double temp1 = field[ refHeightIndex - 1 ][y][x];
                    double temp2 = field[ refHeightIndex ][y][x];

                    interpedField[ heightIndex ][y][x] = ( ( (temp1-temp2) / (heightabove - heightbelow) ) *
                                                       (height - heightbelow) ) + temp2;
                  }
                  catch( ArrayIndexOutOfBoundsException e )
                  {
                    Log.error("HeightInterpolater "+refHeightIndex+" "+y+" "+x+" "+height+" "+heightIndex+" "+level, e );
                    return null;
                  }
                }
                // Precipitation needs to be interpolated in a logarithmic fashion
                else
                {
                  double dataAbove = field[ refHeightIndex-1 ][y][x];
                  double dataBelow = field[ refHeightIndex ][y][x];
                  double result;
//                  result = Math.exp( Math.log( dataBelow ) +
//                      ( ( Math.log( dataBelow/dataAbove ) *
//                          Math.log( height/heightbelow ) ) / Math.log( heightbelow/heightabove ) ) );
//
                  result = Math.exp(
                             ( Math.log( dataBelow ) * Math.log( heightabove/height ) +
                             Math.log( dataAbove ) * Math.log( height/heightbelow ) ) /
                             Math.log( heightabove/heightbelow )
                           );
                  interpedField[ heightIndex ][y][x] = result;
                }
              }
            }
          }
        }
      }
      height-=increment;
    }

    return interpedField;
  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Calculate the largest height value that will be interpolated.
   * @param referenceHeight
   * @param increment
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double calculateTopHeight( double[][][] referenceHeight, int increment )
  {
    double minHeight = referenceHeight[0][0][0];
    for( int y = 0; y < referenceHeight[0].length; y++ )
    {
      for( int x = 0; x < referenceHeight[0][y].length; x++ )
      {
        minHeight = Math.min( minHeight, referenceHeight[0][y][x] );
      }
    }
    return ((int)(minHeight/increment))*increment;
  }
}


