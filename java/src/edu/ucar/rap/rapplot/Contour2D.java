// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 16:2:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * Contour2D
 *
 */
package edu.ucar.rap.rapplot;

import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;

/**
 * Contour2D is a class equipped with a 2-D contouring function. This class
 * was ported and modified from visad.
 */
public class Contour2D {

  private static final Logger _log = Logger.getLogger( Contour2D.class.getName() );

  /**
   * Compute contour lines for a 2-D array.  If the interval is negative,
   * then contour lines less than base will be drawn as dashed lines.
   * The contour lines will be computed for all V such that:<br>
   *           minValue <= V <= maxValue<br>
   *     and   V = base + n*interval  for some integer n<br>
   * Note that the input array, g, should be in column-major (FORTRAN) order.
   *
   * @param    g         the 2-D array to contour.
   * @param    numRows        size of 2-D array in rows
   * @param    numCols        size of 2-D array in columns.
   * @param    interval  contour interval
   * @param    minValue  the lower limit on values to contour.
   * @param    maxValue the upper limit on values to contour.
   * @param    base      base value to start contouring at.
   * @param    vertsX       array to put contour line vertices (x value)
   * @param    vertsY       array to put contour line vertices (y value)
   * @param    maxVertsByLevel     size of vertsX, vertsY arrays
   * @param    numVertsByLevel     pointer to int to return number of vertices in vertsX,vertsY
   */
  public static void contour( float g[], int numRows, int numCols, float interval,
                      float minValue, float maxValue, float base,
                      float vertsX[][], float vertsY[][],  int[] maxVertsByLevel, int[] numVertsByLevel)
                          /* throws VisADException */
  {
    boolean[] dash = new boolean[]{false};
    float[] levels = intervalToLevels(interval, minValue, maxValue, base, dash);

    contour( g, numRows, numCols, levels,
             minValue, maxValue, base, dash[0],
             vertsX, vertsY,  maxVertsByLevel, numVertsByLevel);
  }

  /**
   *
   * @param interval : Interval between contour lines
   * @param low : Lowest value for which contours will be shown
   * @param high : Highest value for which contours will be shown
   * @param ba : A number to which the interval is added to determine display values.  For instance:
   * <pre>
   * Assume low = 5.0, high = 9.0, and interval = 2.0.  A base of "4.0" would yield (6.0, 8.0) as contour values.
   * A base of "3.0" would yield (5.0, 7.0, 9.0) as contour values.
   * </pre>
   * @param dash : a single-value boolean array. The value of the single boolean in this array
   * will be set by this method to indicate whether dashes are to be used to draw contour lines.
   * (Dashes indicate contour lines below the base number.)
   * @return float[] : an array of contour-line values
   */
  public static float[] intervalToLevels(float interval, float low,
                                         float high, float ba, boolean[] dash)
        /* throws VisADException */ {
    float clow, chi;
    float tmp1;
    float[] levs = null;

    if (interval == 0.0) {
      // throw new VisADException("Contour interval cannot be zero");
      return null;
    }

    dash[0] = false;
    if (interval < 0) {
        dash[0] = true;
        interval = -interval;
    }

    /*** compute list of contours ***/

    ////// 1. Compute clow: *actual* low value, once interval has been added to base the proper number of times
    tmp1 = (low - ba) / interval;

    // How many intervals are required to get from base to low?
    int intervalCnt = ((int) (tmp1 + (tmp1 >= 0 ? 0.5 : -0.5)) - 1);
    clow = ba + (interval * intervalCnt);

    // In case clow is still below low, add required intervals...
    while( clow < low )
    {
      clow += interval;
    }

    ////// 2. Compute chi: *actual* high value, once interval has been added to base the proper number of times
    tmp1 = (high - ba) / interval;

    // How many intervals are required to get from base to high?
    intervalCnt =  ((int) (tmp1 + (tmp1 >= 0 ? 0.5 : -0.5)) + 1);
    chi = ba + (interval * intervalCnt);

    // In case chi is above high, subtract required intervals...
    while (chi > high)
    {
      chi -= interval;
    }

    ////// 3. Compute how many contour lines are needed.
    tmp1 = (chi-clow) / interval;

    // numLevels is the rounded-up number of contour levels needed
    int numLevels = (int) (tmp1 + (tmp1 >= 0 ? 0.5 : -0.5)) + 1;
    if( numLevels < 1 || numLevels > 1000 ) return levs; // return null if numLevels is too low or high

    ////// 4. Generate array of levels
    try
    {
      levs = new float[numLevels]; // each level represents a new "altitude" of contour-line
    }
    catch (OutOfMemoryError e)
    {
      return levs; // return null if numLevels is too high
    }

    levs[0] = clow; // first level is at clow
    for (int i = 1; i < numLevels; i++)
    {
      levs[i] = levs[i-1] + interval;
    }

    return levs;
  }

  /**
   * Compute contour lines for a 2-D array.  If the interval is negative,
   * then contour lines less than base will be drawn as dashed lines.
   * The contour lines will be computed for all V such that:<br>
   *           minValue <= V <= maxValue<br>
   *     and   V = base + n*interval  for some integer n<br>
   * Note that the input array, g, should be in column-major (FORTRAN) order.
   *
   * @param    g           the 2-D array to contour.
   * @param    numRows          size of 2-D array in rows
   * @param    numCols          size of 2-D array in columns.
   * @param    levels[] the values to be plotted
   * @param    minValue    the lower limit on values to contour.
   * @param    maxValue   the upper limit on values to contour.
   * @param    base        base value to start contouring at.
   * @param    dash        boolean to dash contours below base or not
   * @param    vertsX         array to put contour line vertices (x value)
   * @param    vertsY         array to put contour line vertices (y value)
   * @param    maxVertsByLevel       size of vertsX, vertsY arrays
   * @param    numVertsByLevel       int to return number of vertices in vertsX,vertsY
   */
  public static boolean  contour( float g[], int numRows, int numCols, float[] levels,
                      float minValue, float maxValue, float base, boolean dash,
                      float vertsX[][], float vertsY[][],  int[] maxVertsByLevel, int[] numVertsByLevel)
                          /* throws VisADException */ {

    if (levels == null) return false; // WLH 24 Aug 99

    int rowIndex, colIndex;
    int numRowsDecremented, numColsDecremented;
    int contourLevelCount;
    float xd, yd, xx, yy;
    float xdd, ydd;
    float gCurrent;
    int[] maxSizeByLevel = new int[levels.length];

    int[] nump = new int[levels.length];
    int[] numv = new int[levels.length];
    int[] ip = new int[levels.length];
    int[][] ipnt = new int[levels.length][numRows*numCols+4];

    // Initialize arrays
    for (int q = 0; q < levels.length; q++)
    {
      numVertsByLevel[q] = 0; // Start with 0 verts per level

      maxSizeByLevel[q] = 2*maxVertsByLevel[0]; // Start with twice the default maxVerts per level
      numv[q] = nump[q] = 0;
      ip[q] = 0;
    }

    float[][] vx = new float[levels.length][maxSizeByLevel[0]];
    float[][] vy = new float[levels.length][maxSizeByLevel[0]];

/* DRM 1999-05-18, CTR 29 Jul 1999: levels could be null */

    float[] myIntvls = null;
    if (levels != null)
    {
      myIntvls = (float[]) levels.clone();
      try
      {
        sort(myIntvls);
      }
      catch (Exception e)
      {
        _log.log( RapLogLevel.DVLPR_WARNING, "Contour2D.contour: Error while sorting:\n" + e );
        return false;
      }
    }

    int minContourLevel;
    int maxContourLevel;
    int t;

    numRowsDecremented = numRows-1;
    numColsDecremented = numCols-1;

    xdd = (numRowsDecremented-0.0f)/(numRows-1.0f); // = 1.0
    ydd = (numColsDecremented-0.0f)/(numCols-1.0f); // = 1.0
    xd = xdd - 0.0001f;
    yd = ydd - 0.0001f;


    /*** compute contours ***/

    // cellNumber starts at 0 at the top of the leftmost column and counts downwards.
    // Upon reaching the bottom of this column, the count continues at the top of the
    // next column to the right.
    int cellNumber = 0;

  // Loop through rows
    for( rowIndex=0; rowIndex < numRowsDecremented; rowIndex++ )
    {
      xx = (xdd * rowIndex) + 0.0f; // = rowIndex

      // At each row, loop through columns
      for( colIndex=0; colIndex < numColsDecremented; colIndex++ )
      {
        // Values at NW, SW, NE, and SE cells of the 4-cell box
        float gNW, gSW, gNE, gSE;
        float gAvg, gMin, gMax;
        float tmp1, tmp2;

        yy = ydd*colIndex+0.0f; // = colIndex
        cellNumber = (colIndex) * numRows + (rowIndex);

        /*** Get the 4 corner values of a 4-cell box, where the current cell defines the NW corner of the box.
             Skip the box if any cells missing. ***/

        gNW = g[ cellNumber ];
        // test for missing (Does this test for NaN?)
        if (gNW != gNW) continue;

        gSW = ( g[ cellNumber+1 ] );
        // test for missing  (Does this test for NaN?)
        if (gSW != gSW) continue;

        gNE = ( g[ (colIndex+1) * numRows + (rowIndex) ] );
        // test for missing (Does this test for NaN?)
        if (gNE != gNE) continue;

        gSE = ( g[ (colIndex+1) * numRows + (rowIndex+1) ] );
        // test for missing (Does this test for NaN?)
        if (gSE != gSE) continue;

        /*** find average, min, and max of 4 corner values ***/
        gAvg = ( gNW+gSW+gNE+gSE )/4.0f;

        // gMin = MIN4(gNW,gSW,gNE,gSE);
        tmp1 = ( (gNW) < (gSW) ? (gNW) : (gSW) );
        tmp2 = ( (gNE) < (gSE) ? (gNE) : (gSE) );
        gMin = ( (tmp1) < (tmp2) ? (tmp1) : (tmp2) );

        // gMax = MAX4(gNW,gSW,gNE,gSE);
        tmp1 = ( (gNW) > (gSW) ? (gNW) : (gSW) );
        tmp2 = ( (gNE) > (gSE) ? (gNE) : (gSE) );
        gMax = ( (tmp1) > (tmp2) ? (tmp1) : (tmp2) );

        minContourLevel = 0;
        maxContourLevel = myIntvls.length - 1;


        /*** Determine min and max contour levels ***/

        // If value at minContourLevel > maxValue, or value at maxContourLevel < minValue...
        if (myIntvls[minContourLevel] > gMax || myIntvls[maxContourLevel] < gMin) // no contours
        {
            contourLevelCount = 1;
        }
        else
        {
            for( int i=0; i < myIntvls.length; i++ )
            {
                 // If the value at contourLevel '0' is within range, set minContourLevel to '0'
                 if( i == 0 && myIntvls[i] >= gMin )
                 {
                   minContourLevel = i;
                 }
                 // If the value at contourLevel 'i' is the lowest value *within range*...
                 else if( myIntvls[i] >= gMin && myIntvls[i-1] < gMin )
                 {
                   minContourLevel = i;
                 }
                 // If the value at contourLevel 'i' is the highest value *within range*...
/* BUG:
                 else if( myIntvls[i] > gMax && myIntvls[i-1] < gMin )
                 {
                   maxContourLevel = i;
                 }
*/               // BUG FIX:
                 else if( myIntvls[i] > gMax && myIntvls[i-1] <= gMax )
                 {
                   maxContourLevel = i-1;
                 }
            }
            // Count the number of contour levels
            contourLevelCount = (maxContourLevel - minContourLevel) + 1;
        }

        // Loop through contour levels
        gCurrent = myIntvls[minContourLevel];
        for( int il=0; il < contourLevelCount; il++ )
        {
          int lev = minContourLevel+il;

          gCurrent = myIntvls[lev];
          ipnt[lev][ nump[lev]++ ] = numv[lev];

          if (numv[lev]+8 >= maxSizeByLevel[lev]) {
            // allocate more space
            maxSizeByLevel[lev] = 2 * maxSizeByLevel[lev];
            float[] tx = vx[lev];
            float[] ty = vy[lev];
            vx[lev] = new float[maxSizeByLevel[lev]];
            vy[lev] = new float[maxSizeByLevel[lev]];
            System.arraycopy(tx, 0, vx[lev], 0, numv[lev]);
            System.arraycopy(ty, 0, vy[lev], 0, numv[lev]);
          }

          float gba, gca, gdb, gdc;
          int ii;

          // make sure gCurrent is within contouring limits
          if (gCurrent < gMin) continue;
          if (gCurrent > gMax) break;
          if (gCurrent < minValue) continue;
          if (gCurrent > maxValue) break;

          // compute orientation of lines inside box
          ii = 0;
          if (gCurrent > gNW) ii = 1;
          if (gCurrent > gSW) ii += 2;
          if (gCurrent > gNE) ii += 4;
          if (gCurrent > gSE) ii += 8;
          if (ii > 7) ii = 15 - ii;
          if (ii <= 0) continue;

          switch (ii) {
            case 1:
              gba = gSW-gNW;
              gca = gNE-gNW;

              if (( (gba) < 0 ? -(gba) : (gba) ) < 0.0000001) {
                vx[lev][numv[lev]] = xx;
              }
              else {
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNW)/gba;
              }
              vy[lev][numv[lev]] = yy;
              numv[lev]++;
              if (( (gca) < 0 ? -(gca) : (gca) ) < 0.0000001) {
                 vy[lev][numv[lev]] = yy;
              }
              else {
                vy[lev][numv[lev]] = yy+yd*(gCurrent-gNW)/gca;
              }
              vx[lev][numv[lev]] = xx;
              numv[lev]++;
              break;

            case 2:
              gba = gSW-gNW;
              gdb = gSE-gSW;

              if (( (gba) < 0 ? -(gba) : (gba) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNW)/gba;
              vy[lev][numv[lev]] = yy;
              numv[lev]++;
              if (( (gdb) < 0 ? -(gdb) : (gdb) ) < 0.0000001)
                vy[lev][numv[lev]] = yy;
              else
                vy[lev][numv[lev]] = yy+yd*(gCurrent-gSW)/gdb;
              vx[lev][numv[lev]] = xx+xd;
              numv[lev]++;
              break;

            case 3:
              gca = gNE-gNW;
              gdb = gSE-gSW;

              if (( (gca) < 0 ? -(gca) : (gca) ) < 0.0000001)
                vy[lev][numv[lev]] = yy;
              else
                vy[lev][numv[lev]] = yy+yd*(gCurrent-gNW)/gca;
              vx[lev][numv[lev]] = xx;
              numv[lev]++;
              if (( (gdb) < 0 ? -(gdb) : (gdb) ) < 0.0000001)
                vy[lev][numv[lev]] = yy;
              else
                vy[lev][numv[lev]] = yy+yd*(gCurrent-gSW)/gdb;
              vx[lev][numv[lev]] = xx+xd;
              numv[lev]++;
              break;

            case 4:
              gca = gNE-gNW;
              gdc = gSE-gNE;

              if (( (gca) < 0 ? -(gca) : (gca) ) < 0.0000001)
                vy[lev][numv[lev]] = yy;
              else
                vy[lev][numv[lev]] = yy+yd*(gCurrent-gNW)/gca;
              vx[lev][numv[lev]] = xx;
              numv[lev]++;
              if (( (gdc) < 0 ? -(gdc) : (gdc) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNE)/gdc;
              vy[lev][numv[lev]] = yy+yd;
              numv[lev]++;
              break;

            case 5:
              gba = gSW-gNW;
              gdc = gSE-gNE;

              if (( (gba) < 0 ? -(gba) : (gba) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNW)/gba;
              vy[lev][numv[lev]] = yy;
              numv[lev]++;
              if (( (gdc) < 0 ? -(gdc) : (gdc) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNE)/gdc;
              vy[lev][numv[lev]] = yy+yd;
              numv[lev]++;
              break;

            case 6:
              gba = gSW-gNW;
              gdc = gSE-gNE;
              gca = gNE-gNW;
              gdb = gSE-gSW;

              if (( (gba) < 0 ? -(gba) : (gba) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNW)/gba;
              vy[lev][numv[lev]] = yy;
              numv[lev]++;
              // here's a brain teaser
              if ( (gCurrent>gAvg) ^ (gNW<gSW) ) {  // (XOR)
                if (( (gca) < 0 ? -(gca) : (gca) ) < 0.0000001)
                  vy[lev][numv[lev]] = yy;
                else
                  vy[lev][numv[lev]] = yy+yd*(gCurrent-gNW)/gca;
                vx[lev][numv[lev]] = xx;
                numv[lev]++;
                if (( (gdb) < 0 ? -(gdb) : (gdb) ) < 0.0000001)
                  vy[lev][numv[lev]] = yy;
                else
                  vy[lev][numv[lev]] = yy+yd*(gCurrent-gSW)/gdb;
                vx[lev][numv[lev]] = xx+xd;
                numv[lev]++;
              }
              else {
                if (( (gdb) < 0 ? -(gdb) : (gdb) ) < 0.0000001)
                  vy[lev][numv[lev]] = yy;
                else
                  vy[lev][numv[lev]] = yy+yd*(gCurrent-gSW)/gdb;
                vx[lev][numv[lev]] = xx+xd;
                numv[lev]++;
                if (( (gca) < 0 ? -(gca) : (gca) ) < 0.0000001)
                  vy[lev][numv[lev]] = yy;
                else
                  vy[lev][numv[lev]] = yy+yd*(gCurrent-gNW)/gca;
                vx[lev][numv[lev]] = xx;
                numv[lev]++;
              }
              if (( (gdc) < 0 ? -(gdc) : (gdc) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNE)/gdc;
              vy[lev][numv[lev]] = yy+yd;
              numv[lev]++;
              break;

            case 7:
              gdb = gSE-gSW;
              gdc = gSE-gNE;

              if (( (gdb) < 0 ? -(gdb) : (gdb) ) < 0.0000001)
                vy[lev][numv[lev]] = yy;
              else
                vy[lev][numv[lev]] = yy+yd*(gCurrent-gSW)/gdb;
              vx[lev][numv[lev]] = xx+xd;
              numv[lev]++;
              if (( (gdc) < 0 ? -(gdc) : (gdc) ) < 0.0000001)
                vx[lev][numv[lev]] = xx;
              else
                vx[lev][numv[lev]] = xx+xd*(gCurrent-gNE)/gdc;
              vy[lev][numv[lev]] = yy+yd;
              numv[lev]++;
              break;

          } // switch

          // If contour level is negative, make dashed line
          if (gCurrent < base && dash) {           /* DRM: 1999-05-19 */
            float vxa, vya, vxb, vyb;
            vxa = vx[lev][numv[lev]-2];
            vya = vy[lev][numv[lev]-2];
            vxb = vx[lev][numv[lev]-1];
            vyb = vy[lev][numv[lev]-1];
            vx[lev][numv[lev]-2] = (3.0f*vxa+vxb) * 0.25f;
            vy[lev][numv[lev]-2] = (3.0f*vya+vyb) * 0.25f;
            vx[lev][numv[lev]-1] = (vxa+3.0f*vxb) * 0.25f;
            vy[lev][numv[lev]-1] = (vya+3.0f*vyb) * 0.25f;
          }

          // if (rowIndex > 50 && rowIndex < 75 && colIndex > 50 && colIndex < 75) {
          //   System.out.println("Got " + numv[lev] + " points for level " + lev);
          // }

        }  // for il       -- NOTE:  gCurrent incremented in 'for' statement
      }  // for colIndex
    }  // for rowIndex

    ipnt[levels.length-1][nump[levels.length-1]] = numv[levels.length-1];

    // copy vertices from vx, vy arrays to either v1 arrays
    for( rowIndex=0; rowIndex < numRowsDecremented; rowIndex++ )
    {
      for( colIndex=0; colIndex < numColsDecremented; colIndex++ )
      {
        for( int il = 0; il < levels.length && ip[il] < (ipnt[il].length-1); il++ )
        {
          int start, len;
          start = ipnt[il][ ip[il]   ];
          len   = ipnt[il][ ip[il]+1 ] - start;

          if( len > 0 )
          {
            if( numVertsByLevel[il]+len >= maxVertsByLevel[il] )
            {
              // allocate more space
              maxVertsByLevel[il] = 2 * ( numVertsByLevel[il] + len );
              float[] tx = vertsX[il];
              float[] ty = vertsY[il];
              vertsX[il] = new float[maxVertsByLevel[il]];
              vertsY[il] = new float[maxVertsByLevel[il]];
              System.arraycopy(tx, 0, vertsX[il], 0, numVertsByLevel[il]);
              System.arraycopy(ty, 0, vertsY[il], 0, numVertsByLevel[il]);
            }

            for (int vtx=0; vtx<len; vtx++)
            {
              vertsX[il][numVertsByLevel[il]+vtx] = vx[il][start+vtx];
              vertsY[il][numVertsByLevel[il]+vtx] = vy[il][start+vtx];
            }

            numVertsByLevel[il] += len;
          } // END if len > 0

          ip[il]++;
        } // END for il = 0
      }
    }

    return true;
  }

  public static void labelContours(float[][] contoursX, float[][] contoursY,
                                   int[] numv, float[] levels,
                                   float cropLLx, float cropLLy,
                                   float cropURx, float cropURy,
                                   float[][] labelPoints,
                                   String[] labels, int[] maxL, int[] numL)
  {
    if (labelPoints == null || labelPoints.length != 2 || labels == null) {

      System.out.println("Can't label contours because out arrays wrong size.");
      return;
    }

    // Shrink the crop box by some percentage;
    float shrinkPct = 0.10f;
    float shrinkX = (cropURx - cropLLx) / 2.0f * shrinkPct;
    float shrinkY = (cropURy - cropLLy) / 2.0f * shrinkPct;
    cropLLx += shrinkX;
    cropURx -= shrinkX;
    cropLLy += shrinkY;
    cropURy -= shrinkY;

    int numRows = 6;
    int numCols = 8;
    float[] rowPositions = new float[numRows];
    float[] colPositions = new float[numCols];
    byte usedPositions[][] = new byte[numRows][numCols];

    float labelDx = (cropURx - cropLLx) / numCols;
    for (int i = 0; i < numCols; i++) {
      colPositions[i] = cropLLx + labelDx * (float) i;
    }

    float labelDy = (cropURy - cropLLy) / numRows;
    for (int i = 0; i < numRows; i++) {
      rowPositions[i] = cropLLy + labelDy * (float) i;
    }

    boolean[] hasLabel = new boolean[levels.length];
    for (int i = 0; i < levels.length; i++) {
      hasLabel[i] = false;
    }

    // System.out.println("Contour2D.labelContours(...) "
    //                     + "got these points in level seven:");
    // for (int l = 0; l < 20; l++) {
    //   System.out.println("    " + contoursY[7][l] + ", " + contoursX[7][l]);
    // }

    // int debugCounter = 0;

    for (int lev = 0; lev < levels.length; lev++) {

      if (numv[lev] == 0) {
        continue;
      }

      for (int row = 0; row < numRows; row++) {
        for (int vtx = 0; vtx < numv[lev]; vtx += 2) {
          float x1 = contoursY[lev][vtx];
          float y1 = contoursX[lev][vtx];
          float x2 = contoursY[lev][(vtx+1)%numv[lev]];
          float y2 = contoursX[lev][(vtx+1)%numv[lev]];

          // Check for segment outside the crop rectangle.
          if ( (x1 < cropLLx && x2 < cropLLx) ||
               (x1 > cropURx && x2 > cropURx) ||
               (y1 < cropLLy && y2 < cropLLy) ||
               (y1 > cropURy && y2 > cropURy) ) {
            continue;
          }

          if (x1 - x2 > 1 || x2 - x1 > 1 ||
              y1 - y2 > 1 || y2 - y1 > 1) {

            // TODO: Replace the following with a log message?.
            //System.out.println("Contour2D.labelContours(...) Got funky segment: (" + x1 + ", " + y1 + ") (" + x2 + ", " + y2 + "). vtx: " + vtx + " numv[lev]: " + numv[lev]);
          }

          if ( (y1 > rowPositions[row] && y2 < rowPositions[row]) ||
               (y1 < rowPositions[row] && y2 > rowPositions[row]) ) {

            // Got an intersection. See if position is used.
            float m = (y1 - y2) / (x1 - x2);
            float b = y1 - m * x1;
            // float xIntercept = (x1 + x2) / 2;
            float xIntercept = (rowPositions[row] - b) / m;

            // Check for Nan.
            if (xIntercept != xIntercept) continue;

            // if (debugCounter < 20) {
            //   System.out.println("Got xIntercept: " + xIntercept + " for point: (" + x1 + ", " + y1 + ") (" + x2 + ", " + y2 + "). vtx: " + vtx + " numv[lev]: " + numv[lev]);
            //   debugCounter++;
            // }

            // Check for label outside the crop rectangle.
            if ( xIntercept < cropLLx || xIntercept > cropURx ||
                 rowPositions[row] < cropLLy || rowPositions[row] > cropURy ) {
              // if (debugCounter < 20) {
              //   System.out.println("Label Point: (" + rowPositions[row] + ", " + xIntercept + ") is outside crop rect: (" + cropLLx + ", " + cropLLy + ") (" + cropURx + ", " + cropURy + ")");
              // }
              continue;
            }

            int colPos = 0;
            for (int col = 0; col < numCols; col++) {
              colPos = col;
              if (colPositions[col] > xIntercept) {
                break;
              }
            }

            boolean used = (usedPositions[row][colPos] == 1 ? true : false);

            if (!used) {

              // Randomly choose whether to place a label here.
              double rndm = Math.random();
              if ( hasLabel[lev] &&
                   rndm > (1.0 / ((double) levels.length - (double) lev)) ) {
                continue;
              }

              // if (levels[lev] - ((float) ((int) levels[lev])) < 0.001f) {
              //   labels[numL[0]] = new String("" + (int) levels[lev]);
              // }
              // else {
              //   labels[numL[0]] = new String("" + levels[lev]);
              // }

              // Round the number.
              int numDec = 0;
              if (levels[lev] - ((float) ((int) levels[lev])) > 0.001f) {
                numDec = 1;
              }
              double factor = Math.pow(10, numDec);
              int top = (int)Math.round(((double) levels[lev])*factor);
              double round = top/factor;
              labels[numL[0]] = "" + round;

              labelPoints[0][numL[0]] = xIntercept;
              labelPoints[1][numL[0]] = rowPositions[row];
              numL[0]++;

              hasLabel[lev] = true;
              usedPositions[row][colPos] = 1;

              // System.out.println("New Label at position [" + row
              //                    + "][" + colPos + "] Level: " + lev
              //                    + " (" + xIntercept
              //                    + ", " + rowPositions[row] + ")");
              // System.out.println("    For points: (" + x1 + ", " + y1
              //                   + ") (" + x2 + ", " + y2
              //                   + ") Col: " + colPositions[colPos]
              //                   + " Row: " + rowPositions[row]
              //                   + " (xIntercept=" + xIntercept + ").");

            }
          }
        }
      }
    }
  }

  static void sort(float[] array) throws Exception
  {
    sort(array, 0, array.length-1);
  }

    static void sort(float a[], int lo0, int hi0) throws Exception {
        int lo = lo0;
        int hi = hi0;
        if (lo >= hi) {
            return;
        }
        else if( lo == hi - 1 ) {
            /*
             *  sort a two element list by swapping if necessary
             */
            if (a[lo] > a[hi]) {
                float T = a[lo];
                a[lo] = a[hi];
                a[hi] = T;
            }
            return;
        }


        /*
         *  Pick a pivot and move it out of the way
         */
        float pivot = a[(lo + hi) / 2];
        a[(lo + hi) / 2] = a[hi];
        a[hi] = pivot;

        while( lo < hi ) {
            /*
             *  Search forward from a[lo] until an element is found that
             *  is greater than the pivot or lo >= hi
             */
            while (a[lo] <= pivot && lo < hi) {
                lo++;
            }

            /*
             *  Search backward from a[hi] until element is found that
             *  is less than the pivot, or lo >= hi
             */
            while (pivot <= a[hi] && lo < hi ) {
                hi--;
            }

            /*
             *  Swap elements a[lo] and a[hi]
             */
            if( lo < hi ) {
                float T = a[lo];
                a[lo] = a[hi];
                a[hi] = T;
            }
        }

        /*
         *  Put the median in the "center" of the list
         */
        a[hi0] = a[hi];
        a[hi] = pivot;

        /*
         *  Recursive calls, elements a[lo0] to a[lo-1] are less than or
         *  equal to pivot, elements a[hi+1] to a[hi0] are greater than
         *  pivot.
         */
        sort(a, lo0, lo-1);
        sort(a, hi+1, hi0);
    }

/*
  static void sort(float[] array, int from, int to) {
    int i = from,
        j = to;
    float center = array[ (from + to) / 2 ];
    do {
      while ( (i < to) &&  (center > array[i]) ) i++;
      while ( (j > from) &&  (center < array[j]) ) i++;
      if (i < j) {
        float tmp = array[i];
        array[i] = array[j];
        array[j] = tmp;
      }
      if (i <= j) {
        i++;
        j--;
      }
    } while (i <= j);

    if (from < j) sort(array, from,  j);
    if (i < to)   sort(array,    i, to);
  }
*/

} // end class







