// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.output;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;

import java.io.*;
import java.util.HashMap;
import java.lang.reflect.*;
import java.text.DecimalFormat;
import edu.ucar.rap.xml.EnvironmentVariables;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author Hank Fisher
 * @version 1.0
 */

public class TwoDSlabWriter implements IFileWriter, IGribConst, IDataConst
{
  private static String directory        = EnvironmentVariables.get( "GRIB_EXE_DIR", "/home/fisherh/bin/" );
  private static String BINARY_FILE_NAME = directory+"binaryslab.bin";
  private static String TEXT_FILE_NAME   = directory+"headerText.txt";

  int[] truelat1;
  int[] truelat2;
  int[] firstlat;
  int[] firstlon;
  int[] centerlon;
  int[] griddist;
  int nI2 = ni2;
  int nJ2 = nj2;
  int firstLat1 = first_lat1;
  int firstLat2 = first_lat2;
  int firstLat3 = first_lat3;
  int firstLon1 = first_lon1;
  int firstLon2 = first_lon2;
  int firstLon3 = first_lon3;
  int resFlag = 8;
  int centerLon1 = center_lon1;
  int centerLon2 = center_lon2;
  int centerLon3 = center_lon3;
  int refLat11 = ref_lat11;
  int refLat12 = ref_lat12;
  int refLat13 = ref_lat13;
  int refLat21 = ref_lat21;
  int refLat22 = ref_lat22;
  int refLat23 = ref_lat23;
  int dX1 = dx1;
  int dX2 = dx2;
  int dX3 = dx3;
  int dY1 = dy1;
  int dY2 = dy2;
  int dY3 = dy3;
  int _month = month;
  int _day = day;
  int _hour = hour;
  int _minute = minute;
  int _century = century;
  int timePer1 = time_per1;
  int levelId = level_id;

  DecimalFormat df = new DecimalFormat();

  public TwoDSlabWriter()
  {
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Grabs initial default data from IGribConst and some hard coded
   * projection info.
   * @param ds
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void loadInitialHeaderData( DataSet ds )
  {

    //fprintf(stdout,"Load Header %f %f\n",beglat, beglon );
    /* encode three bytes takes a float and converts it to */
    /* a three part integer byte representation            */
    /* the four methods below have no config files to read */
    /* values from..... something must be changed.         */
//    truelat1    = encodeThreeByte( header->bhr[0][4] );
//    truelat2    = encodeThreeByte( header->bhr[0][5] );
//    centerlon   = encodeThreeByte( header->bhr[0][2] );
//    griddist    = encodeThreeByte( header->bhr[0][8]/1000.0 );
    //**** Everything needs to be multiplied by 1000 to preserve ****//
    //**** precision within the grib file                        ****//
    truelat1    = Pds10Encode.encodeThreeByteDirect( 60.0 *1000.0 );
    truelat2    = Pds10Encode.encodeThreeByteDirect( 30.0  *1000.0);
    centerlon   = Pds10Encode.encodeThreeByteDirect( -114.39  *1000.0);
    griddist    = Pds10Encode.encodeThreeByteDirect( 1111.0 );

    double beglat = ((double[])ds.findVariable( VAR_LAT ).getData() )[0];
    double beglon = ((double[])ds.findVariable( VAR_LON ).getData() )[0];
    firstlat    = Pds10Encode.encodeThreeByteDirect( beglat*1000.0 );
    firstlon    = Pds10Encode.encodeThreeByteDirect( beglon*1000.0 );

    nI2 = ds.findDimension( DIM_LON ).getLength();
    nJ2 = ds.findDimension( DIM_LAT ).getLength();
    firstLat1    = firstlat[0];
    firstLat2    = firstlat[1];
    firstLat3    = firstlat[2];
    firstLon1    = firstlon[0];
    firstLon2    = firstlon[1];
    firstLon3    = firstlon[2];
    resFlag      = 8;
    centerLon1   = centerlon[0];
    centerLon2   = centerlon[1];
    centerLon3   = centerlon[2];
    refLat11     = truelat1[0];
    refLat12     = truelat1[1];
    refLat13     = truelat1[2];
    refLat21     = truelat2[0];
    refLat22     = truelat2[1];
    refLat23     = truelat2[2];
    dX1           = griddist[0];
    dX2           = griddist[1];
    dX3           = griddist[2];
    dY1           = griddist[0];
    dY2           = griddist[1];
    dY3           = griddist[2];
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Goes through three steps, 1. writes a text header file with the
   * grib parameters set in it. 2. writes a binary slab file with nI2xnJ2
   * int values in it. 3. calls gribw with the other two files as parameters
   * and creates a single slab grib file.
   * @param name
   * @param ids
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public boolean writeFile( String name, IDataSet ids )
  {
    df.setMaximumFractionDigits(6);
    DataSet ds = ids.getDataSet();
    loadInitialHeaderData( ds );
    int t,i,j,k,numVars,levels;   //loop variables
    Variable tempVar;
    double[][][][] varData4d;
    double[][][]   varData3d;
    double[][]      varData2d;
    double[][] slabData;
    double levelScale = 1.0;
    String fileName;
    DataOutputStream out;
    double[] levelData = null;

    if( ds.findVariable( VAR_LEVEL_SIGMA ) != null )
    {
      levelData = (double[])ds.findVariable( VAR_LEVEL_SIGMA ).getData();
      levelId = 107;
      levelScale = 10000.0;
    }
    else if (ds.findVariable( VAR_LEVEL_PRESSURE ) != null )
    {
      levelData = (double[])ds.findVariable( VAR_LEVEL_PRESSURE ).getData();
      levelId = 100;
      levelScale = 1.0;
    }
    else if ( ds.findVariable( VAR_LEVEL_HEIGHT ) != null )
    {
      levelData = (double[])ds.findVariable( VAR_LEVEL_HEIGHT ).getData();
      levelId = 105;
      levelScale = 1.0;
    }
    else
    {
      //Throw an error someday
    }

    long[] time = (long[])ds.findVariable( VAR_TIME ).getData();

    try
    {
      for( numVars = 0; numVars < ds.getNumVariables(); numVars++ )
      {
        tempVar = ds.getVariable( numVars );
        /** do the 4 d variables */

        if( !(tempVar == null) && tempVar.getDimensions().length == 4 )
        {
          varData4d = (double[][][][])tempVar.getData();
          /** Loop through the number of time steps */
          for( t = 0; t < varData4d.length; t++ )
          {
            CalendarWrapper cw = new CalendarWrapper( time[ t ] );
            /** Months go from 0 - 11 in CalendarWrapper */
            _month   = cw.getMonth()+1;
            _day     = cw.getDay();
            _hour    = cw.getHour();
            _minute = 0;
            if( t == 0 )
              _hour    = cw.getHour();
//            // change minutes to minutes from the first time step
//            _minute  = (cw.getHour() - _hour)*60+cw.getMinute();
//            if( _minute > 60 )
//            {
//              _hour++;
//              _minute-=60;
//            }
            timePer1 = cw.getMinute();
            _century = cw.getYear();

            /** Loop through the number of levels */
            if( varData4d[t] == null )
            {
              Log.error( "Null varData4D[t] t = " + t+" VarName = "+tempVar.getName()+" timesteps = "+varData4d.length, null );
            }
            for( levels = 0; levels < varData4d[t].length; levels++ )
            {
              slabData = varData4d[t][levels];

              boolean surfaceFlag = false;
              //fileName = t+"."+tempVar.getName()+"."+levels+".bin";
              fileName = BINARY_FILE_NAME;
              out = new DataOutputStream( new FileOutputStream( fileName ) );
              writeHeaderFile( t, tempVar.getName(), levels, surfaceFlag, levelData[levels]*levelScale );
              System.out.println( tempVar.getName()+" level "+levels+" Max "+max(slabData)+" Min "+min(slabData) );
              for( j = 0; j < slabData.length; j++ )
              {
                for( k = 0; k < slabData[j].length; k++ )
                {
                  float outdata = (float)slabData[j][k];
                  //Gribw only reads little endian for now so
                  //we must swap the bytes
                  if( outdata == 0.0 )
                  {
                    int duh = 0;
                  }
                  int tempNum = iswap( Float.floatToIntBits( outdata ) );
                  out.writeInt( tempNum );
                  if( tempNum == 0.0 )
                  {
                    int hi = 0;
                  }
                  if( fswap( tempNum ) == 0.0 )
                  {
                    int howdy = 0;
                  }
                }
              }
              writeGribFile( _month+"."+_day+"."+_hour+"."+_minute+"."+tempVar.getName()+"."+levels );
            }
          }
        }
        /** Do the 3d variables */
        else if ( !(tempVar == null) && tempVar.getDimensions().length == 3 )
        {
          varData3d = (double[][][])tempVar.getData();
          /** Loop through the number of time steps */
          for( t = 0; t < varData3d.length; t++ )
          {
            CalendarWrapper cw = new CalendarWrapper( time[ t ] );
            /** Months go from 0 - 11 in CalendarWrapper */
            _month   = cw.getMonth()+1;
            _day     = cw.getDay();
            _hour    = cw.getHour();
            _minute  = cw.getMinute();
            timePer1 = cw.getMinute();
            _century = cw.getYear();

            levels = 0;
            boolean surfaceFlag = true;
            slabData = varData3d[t];

            //fileName = t+"."+tempVar.getName()+"."+levels+".bin";
            fileName = BINARY_FILE_NAME;
            out = new DataOutputStream( new FileOutputStream( fileName ) );
            double levelValue = 0.0;
            writeHeaderFile( t, tempVar.getName(), levels, surfaceFlag, levelValue );
            System.out.println( tempVar.getName()+" level "+levels+" Max "+max(slabData)+" Min "+min(slabData) );
            for( j = 0; j < slabData.length; j++ )
            {
              for( k = 0; k < slabData[j].length; k++ )
              {
                //Gribw only reads little endian for now so
                //we must swap the bytes
                if( slabData[j][k] == 0.0 )
                {
                  System.out.println( "Slabdata is 0.0 at "+j+" "+k );
                }
                out.writeFloat( fswap( (float)slabData[j][k] ) );
              }
            }
            writeGribFile( _month+"."+_day+"."+_hour+"."+_minute+"."+tempVar.getName()+"."+levels );
          }
        }
        /** 2D variables */
        else if ( !(tempVar == null) && tempVar.getDimensions().length == 2 )
        {
          varData2d = (double[][])tempVar.getData();

            CalendarWrapper cw = new CalendarWrapper( time[ 0 ] );
            /** Months go from 0 - 11 in CalendarWrapper */
            _month   = cw.getMonth()+1;
            _day     = cw.getDay();
            _hour    = cw.getHour();
            _minute  = 0;
            timePer1 = cw.getMinute();
            _century = cw.getYear();

            levels = 0;
            boolean surfaceFlag = true;
            slabData = varData2d;
            //fileName = t+"."+tempVar.getName()+"."+levels+".bin";
            fileName = BINARY_FILE_NAME;
            out = new DataOutputStream( new FileOutputStream( fileName ) );
            double levelValue = 0.0;
            writeHeaderFile( 0, tempVar.getName(), levels, surfaceFlag, levelValue );
            for( j = 0; j < slabData.length; j++ )
            {
              for( k = 0; k < slabData[j].length; k++ )
              {
                //Gribw only reads little endian for now so
                //we must swap the bytes
                out.writeFloat( fswap( (float)slabData[j][k] ) );
              }
            }
            writeGribFile( 0+"."+tempVar.getName()+"."+levels );
        }
        /** Skip all 1d  variables */
        else
        {

        }
      }

      //**** After all 2d slabs have been written cat them together ****//
      //catAllGribFiles( name );

    }
    catch( Throwable th )
    {
      Log.error( " File write failed ", th );
    }
    return true;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Writes the grib header file for input into gribw.
   * @param timeStep
   * @param varName
   * @param levelNum
   * @param surfaceFlag
   * @param levelValue
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void writeHeaderFile( int timeStep, String varName, int levelNum,
                               boolean surfaceFlag, double levelValue )
  {
    DataOutputStream out;
    String headerString = null;
    String  fileName = TEXT_FILE_NAME;
    String initialHeader = null;
    String pdsHeader = null;
    String gdsHeader = null;
    int scale_1 = scale1;
    int scale_2 = scale2;
    int timeUnit = time_unit;

    //fileName = timeStep+"."+varName+"."+levelNum+".txt";

    // Just for VPG timeUnit = 0 = minutes will have to add a parameter some day
    timeUnit = 0;

    /** local variables initially gets value from final const IGribConst */
    int localLevelId = levelId;
    int levelVal1 = level_val1;
    int levelVal2 = level_val2;
    int[] levelOctets = new int[2];


    /* Store some values into temporary holding variables so  */
    /* changeForecastTime does not overwrite them permanently */
    int tempday   = day;
    int tempmonth = month;
    int tempyear  = century;

    /* Call changeForecastTime to have forecast times < 24 */
    /* this will change the model start time so that the   */
    /* forecast hour will always be less than 24           */
//    changeForecastTime( pdsdata, forecasttime );

    String date = "2002011323";   // dummy variable, not really neccessary I think
    String variable = "UGRD";

    /* If the variable is mixing ratio then scale accordingly */
    if( varName.equals( VAR_Q ) )
    {
      scale_2 = 5;
    }
    else
    {
      scale_2 = 1;
    }
    /* If it is not a surface variable then encode the levels accordingly */
    /* otherwise label it as a surface variable.                         */
    if( !surfaceFlag )
    {
        localLevelId = levelId;
        levelOctets = Pds10Encode.encodeThreeByteDirect( levelValue );
        levelVal1 = levelOctets[1];
        levelVal2 = levelOctets[2];
    }
    else if( surfaceFlag )
    {
      if(  varName.equals( VAR_U10 )  ||   varName.equals( VAR_V10 ) ||
           varName.equals( VAR_T2 )   ||  varName.equals( VAR_Q2 )  )
      {
        localLevelId = 105;
        if( varName.equals( VAR_U10 ) || varName.equals( VAR_V10 ) )
        {
          levelValue = 10.0;
        }
        if( varName.equals( VAR_T2 ) || varName.equals( VAR_Q2 ) )
        {
          levelValue = 2.0;
        }
        levelOctets = Pds10Encode.encodeThreeByteDirect( levelValue );
        levelVal1 = levelOctets[1];
        levelVal2 = levelOctets[2];
      }
      else
      {
        localLevelId = 1;
        levelVal1 = 0;
        levelVal2 = 0;
      }
    }

    // Load the Grib codes with the constants as a key into
    // a HashMap using reflection for easy access
    HashMap gribCodes = new HashMap();
    Class constClass    = IGribConst.class;
    Field[] constFields = constClass.getDeclaredFields();
    String value;
    String paramName;
    String fieldName;
    int numFields = constFields.length;
    try
    {
      for( int i = 0; i < numFields; i++)
      {
        fieldName = constFields[ i ].getName();
        if( fieldName.indexOf( "CODE" ) != -1 )
        {
          try
          {
            value = (String) constFields[ i ].get( constClass );
            paramName      = fieldName.substring( 0, fieldName.indexOf( "CODE" )-1 );
            gribCodes.put( paramName, value );
          }
          catch( Throwable t )
          {

          }
        }
      }
    }
    catch( Throwable t )
    {

    }

    /* Grab the actual Grib encoding number for the variable */
    /* from the previously loaded HashMap */
    /** Local variable initially gets the final constant from IGribConst */
    String paramId = param_id;
    paramId = (String)gribCodes.get( varName );


    initialHeader = "1:0:d="+date+":"+variable+":kpds5="+paramId+":kpds6="+localLevelId+":kpds7="+
                     df.format(levelValue)+":TR=0:P1="+timePer1+":P2=0:TimeU=1:1000 mb:"+
                     time_per2+"hr fcst:NAve="+ave_incl2+":";

    pdsHeader = "PDS10= "+pds_length1+" "+pds_length2+" "+pds_length3+" "+table_version+" "+center_id+" "+
                          process_id+" "+grid_id+" "+gds_flag+" "+paramId+" "+localLevelId+" "+levelVal1+" "+
                          levelVal2+" "+(_century-2000)+" "+_month+" "+_day+" "+_hour+" "+_minute+" "+timeUnit+" "+
                          timePer1+" "+time_per2+" "+time_range+" "+ave_incl1+" "+ave_incl2+" "+missing_num+" "+
                          ((_century/100)+1)+" "+sub_center+" "+scale_1+" "+scale_2+":";

    gdsHeader = "GDS10= "+gds_length1+" "+gds_length2+" "+gds_length3+" "+vert_param+" "+vert_location+" "+
                          data_type+" "+ni1+" "+nI2+" "+nj1+" "+nJ2+" "+firstLat1+" "+firstLat2+" "+
                          firstLat3+" "+firstLon1+" "+firstLon2+" "+firstLon3+" "+res_flag+" "+centerLon1+
                          " "+centerLon2+" "+centerLon3+" "+dX1+" "+dX2+" "+dX3+" "+dY1+" "+dY2+" "+dY3+" "+
                          proj_flag+" "+ scan_mode+" "+refLat11+" "+ refLat12+" "+refLat13+" "+refLat21+" "+
                          refLat22+" "+ refLat23+" "+pole_lat1+" "+pole_lat2+" "+pole_lat3+" "+pole_lon1+" "+
                          pole_lon2+" "+pole_lon3+" 0 0";

    try
    {
      FileOutputStream fos = new FileOutputStream( fileName );
      PrintStream ps = new PrintStream( fos );
      ps.println( initialHeader+pdsHeader+gdsHeader );

    }
    catch( Throwable t )
    {
      Log.error( "Couln't write header file ", t );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Use the information in the write file and header file sections to
   * call gribw and write a grib 2d slab which we will concatenate all
   * together later.
   * @param fileRoot
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void writeGribFile( String fileRoot )
  {

    Runtime           r      = Runtime.getRuntime( );
    Process           p      = null;
    BufferedReader    in     = null;
    BufferedReader    err    = null;
    String     execString    = null;
    int recordlength = nI2 * nJ2;

    String txtFileName = TEXT_FILE_NAME;
    String binFileName = BINARY_FILE_NAME;
//    String grbFileName = GRIB_FILE_NAME;
    /** Uncomment the lines below if you want to look at intermediate files */
//    String txtFileName = "/d1/fisherh/java/"+fileRoot+".txt";
//    String binFileName = "/d1/fisherh/java/"+fileRoot+".bin";
//    String grbFileName = "/d1/fisherh/java/"+fileRoot+".grb";
    String grbFileName = directory+fileRoot+".grb";

    execString = directory+"gribit.pl "+grbFileName+" "+binFileName+" "+recordlength+" "+txtFileName;
//    execString = "/data/fisherh/gribit.perl "+grbFileName+" "+binFileName+" "+recordlength+" "+txtFileName;
    while( !checkFileExists( binFileName) && !checkFileExists( txtFileName ) );

    try
    {
      p = r.exec( execString );
      in  = new BufferedReader( new InputStreamReader( p.getInputStream( )) );
      err = new BufferedReader( new InputStreamReader( p.getErrorStream( )) );
      p.waitFor();
    }
    catch( Throwable t )
    {
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Checks to see if a file exists.
   * @param fileName
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public boolean checkFileExists( String fileName )
  {
    try
    {
      FileReader in = new FileReader( fileName );
      in.close();
      return true;
    }
    catch( Throwable t )
    {
      return false;
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Turn a bigEndian float value into a littleEndian float value
   * @param bigEndianFloat
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public float fswap( float bigEndianFloat )
  {
    float littleEndianFloat = 0;
    int s = Float.floatToIntBits( bigEndianFloat );
    int s2 = s;
    s2 = ( ((s&0xff)<<24) | (((s>>8)&0xff)<<16)
           | (((s>>16)&0xff)<<8) | ((s>>24)&0xff) );

    littleEndianFloat = Float.intBitsToFloat( s2 );
    return littleEndianFloat;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Turn a bigEndian float value into a littleEndian float value
   * @param bigEndianFloat
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public int iswap( int bigEndianInt )
  {
    float littleEndianFloat = 0;
    int s =   bigEndianInt;
    if( s == 0.0 )
    {
      int duh = 0;
    }
    int s2 = ( ((s&0xff)<<24) | (((s>>8)&0xff)<<16)
           | (((s>>16)&0xff)<<8) | ((s>>24)&0xff) );

    return s2;
  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Return the min value of the 2D slab
   * @param slab
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double min( double[][] slab )
  {
    double minvalue = Double.MAX_VALUE;
    for(int i = 0; i < slab.length; i++ )
      for( int j = 0; j < slab[i].length; j++ )
        if( slab[i][j] < minvalue ) minvalue = slab[i][j];

    return minvalue;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Return the max value of the 2D slab
   * @param slab
   * @return
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double max( double[][] slab )
  {
    double maxvalue = slab[0][0];
    for(int i = 0; i < slab.length; i++ )
      for( int j = 0; j < slab[i].length; j++ )
        if( slab[i][j] > maxvalue ) maxvalue = slab[i][j];

    return maxvalue;

  }

  public void catAllGribFiles( String name )
  {
    try
    {
      String allFileName = directory+name;
      Runtime           r      = Runtime.getRuntime( );
      Process           p      = null;
      BufferedReader    in     = null;
      BufferedReader    err    = null;
      String     execString    = directory+"catit.pl "+name;
      System.out.println( execString );
      p = r.exec( execString );
      in  = new BufferedReader( new InputStreamReader( p.getInputStream( )) );
      err = new BufferedReader( new InputStreamReader( p.getErrorStream( )) );
      String intext = in.readLine();
      System.out.println( intext );
      String errtext = err.readLine();
      System.out.println( errtext );
      p.waitFor();
    }
    catch( Throwable t )
    {
      Log.error( "Couln't cat files together ", t );
    }
  }

}


