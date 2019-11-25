// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.data.constraint.IConstraintTypeConst;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.decorator.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.output.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.unit.DerivedFields;
import edu.ucar.rap.xml.EnvironmentVariables;


import java.lang.reflect.*;
import java.io.*;
import java.util.*;


/**
 * Title:
 * Description:  Reads MM5 output in Rong Shang Sheu's format and
 *               loads it into a DataSet.
 * Company:
 * @author       Hank Fisher + Troy Sandblom
 * @version $Id: RongMM5Retriever.java,v 1.66 2012/09/05 22:56:12 gaydos Exp $
 */

public class RongMM5Retriever extends FileRetriever implements IDataConst
{
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_RONG_MM5;

  //********************************************************//
  //**** If you add a variable here you must add the real name
  //**** in IDataConst
  //********************************************************//


  private static final int oneDimConst       = 1;
  private static final int twoDimConst       = 2;
  private static final int threeDimConst     = 3;
  private static final int halfSigmaDimConst = 4;
  private static final int fullSigmaDimConst = 5;

  protected static final int UNKNOWN_TYPE  = 0;
  protected static final int CLW_TYPE      = halfSigmaDimConst;
  protected static final int PRESSURE_TYPE = halfSigmaDimConst;
  protected static final int Q_TYPE        = halfSigmaDimConst;
  protected static final int RNW_TYPE      = halfSigmaDimConst;
  protected static final int TEMPERATURE_TYPE = halfSigmaDimConst;
  protected static final int UWIND_TYPE    = halfSigmaDimConst;
  protected static final int VWIND_TYPE    = halfSigmaDimConst;
  protected static final int WWIND_TYPE    = fullSigmaDimConst;
  protected static final int GROUNDT_TYPE  = threeDimConst;
  protected static final int LHFX_TYPE     = threeDimConst;
  protected static final int LWDOWN_TYPE   = threeDimConst;
  protected static final int PBL_TYPE      = threeDimConst;
  protected static final int PREC_TYPE     = threeDimConst;
  protected static final int SHFX_TYPE     = threeDimConst;
  protected static final int SNOWCOVR_TYPE = threeDimConst;
  protected static final int SOILT1_TYPE   = threeDimConst;
  protected static final int SOILT2_TYPE   = threeDimConst;
  protected static final int SOILT3_TYPE   = threeDimConst;
  protected static final int SOILT4_TYPE   = threeDimConst;
  protected static final int SOILT5_TYPE   = threeDimConst;
  protected static final int SOILT6_TYPE   = threeDimConst;
  protected static final int SWDOWN_TYPE   = threeDimConst;
  protected static final int T2_TYPE       = threeDimConst;
  protected static final int TSEASFC_TYPE  = threeDimConst;
  protected static final int U10_TYPE      = threeDimConst;
  protected static final int V10_TYPE      = threeDimConst;


  //**************** DERIVED FIELDS **********************//
  protected static final String RH_UNITS       = "percent";
  protected static final int    RH_TYPE        = threeDimConst;
  protected static ArrayList nonDerivedFields = new ArrayList();


  private static final String FDDARUN = "dpg-c1:/data/climo/mm5_raw/";
  /** final or fcst */
  private String fddatypeString;
  /** d3,d4 etc */
  private String domainString;
  /** New compact binary format requires a 12 character length string to be parsed for the date */
  private boolean newFormat           = true;
  public Hashtable fileNameHash = new Hashtable();
  public Hashtable fieldNameHash = new Hashtable();
  public double sigmadata[];
  public double pstardata[][];

  edu.ucar.rap.fido.data.Dimension dimHalfLevel;
  edu.ucar.rap.fido.data.Dimension dimFullLevel;
  edu.ucar.rap.fido.data.Variable latVar;
  edu.ucar.rap.fido.data.Variable lonVar;
  edu.ucar.rap.fido.data.Variable latVar2;
  edu.ucar.rap.fido.data.Variable lonVar2;
  edu.ucar.rap.fido.data.Variable halfLevelVar;
  edu.ucar.rap.fido.data.Variable fullLevelVar;
  edu.ucar.rap.fido.data.Variable sigmaVar;
  edu.ucar.rap.fido.data.Variable pstarVar;
  edu.ucar.rap.fido.data.Variable terrainVar;
  edu.ucar.rap.fido.data.Variable landuseVar;

  ArrayList temperatureArrayList = new ArrayList();
  ArrayList pressureArrayList    = new ArrayList();
  ArrayList mixingratioArrayList = new ArrayList();
  ArrayList rhArrayList          = new ArrayList();

  int numHours;

  //**** Internal class for storing Field information ****//
  class FieldInfo
  {
    public String units;
    public edu.ucar.rap.fido.data.Dimension[] dimArray;
    public FieldInfo(String name, edu.ucar.rap.fido.data.Dimension[] dim, String units )
    {
      this.units = units;
      dimArray = dim;
    }
  }

  private boolean swapFlag = true;
  private boolean levelsAll = true;
  private String[] fileNameArray = {"P","T","U10","V10" };

  public RongMM5Retriever()
  {
    super( FIDO_DATATYPE );
  }

  public void retrieve(Msg request, Msg response)
  {
    DataSet ds = new DataSet();
    String mm5RunName  = FDDARUN;

    //**** setup default dimensions and hashtable to hold them ****//
    edu.ucar.rap.fido.data.Dimension dimTime =
        new edu.ucar.rap.fido.data.Dimension( DIM_TIME);
    dimHalfLevel = new edu.ucar.rap.fido.data.Dimension( DIM_HALFLEVEL);
    dimFullLevel = new edu.ucar.rap.fido.data.Dimension( DIM_FULLLEVEL);
    edu.ucar.rap.fido.data.Dimension dimY =
        new edu.ucar.rap.fido.data.Dimension( DIM_LAT );
    edu.ucar.rap.fido.data.Dimension dimX =
        new edu.ucar.rap.fido.data.Dimension( DIM_LON );
    edu.ucar.rap.fido.data.Dimension[] threeDim = { dimTime, dimY, dimX };
    edu.ucar.rap.fido.data.Dimension[] fourDim  = { dimTime, dimHalfLevel, dimY, dimX };
    edu.ucar.rap.fido.data.Dimension[] wDim     = { dimTime, dimFullLevel, dimY, dimX };

    String    fieldName;
    FieldInfo tempInfo;
    Field     dimensionField;
    Field     unitsField;
    Field     realNameField;
    String    dimensionTypeFieldName;
    String    unitsFieldName;
    String    realNameFieldName;
    int       dimensionValue;
    String    units;
    String    name;
    String    realName;
    edu.ucar.rap.fido.data.Dimension[] currentDimension = null;

    //**** Use reflection to load all attributes from declared fields into ****//
    //**** the hashtable to be used later to create DataSet Variables ****//
    Class constClass    = RongMM5Retriever.class;
    Class constClass2   = IDataConst.class;
    Field[] constFields = constClass2.getDeclaredFields();
    int numFields = constFields.length;
    try
    {
    for( int i = 0; i < numFields; i++)
    {
      fieldName = constFields[ i ].getName();
      if( fieldName.indexOf( "FILENAME" ) != -1 )
      {
        try
        {
          name = (String) constFields[ i ].get( constClass );
          nonDerivedFields.add( name );
          realNameFieldName      = "LONG_NAME_"+fieldName.substring( 0, fieldName.indexOf( "FILENAME" )-1 );
          realNameField          = constClass2.getDeclaredField( realNameFieldName );
          realName               = (String)realNameField.get( constClass2 );
          fieldNameHash.put( realName, name );
          dimensionTypeFieldName = fieldName.substring( 0, fieldName.indexOf( "FILENAME" ) )+"TYPE";
          dimensionField         = constClass.getDeclaredField( dimensionTypeFieldName );
          dimensionValue         = (int)dimensionField.getInt( constClass );
          switch (dimensionValue)
          {
            case 3: currentDimension = threeDim; break;
            case 4: currentDimension = fourDim; break;
            case 5: currentDimension = wDim; break;
          }

          unitsFieldName = fieldName.substring( 0,fieldName.indexOf( "FILENAME" ) )+"UNITS";
          unitsField     = constClass2.getDeclaredField( unitsFieldName );
          units          = (String) unitsField.get( constClass );
          tempInfo = new FieldInfo( name, currentDimension, units );
          fileNameHash.put( name, tempInfo );
        }
        catch( Throwable t )
        {
          response.warning("Couldn't reflect well ", t);
        }
      }
    }
    //********************* End hashtable and default dimension creation ******//



    //**** Read in the constraints and message information ****//
    Constraints constraints = Constraints.getMsgConstraints( request );
    Fields fields = (Fields)request.get( FIDOMsgConst.KEY_DATA_FIELDS );
    DataSetDecorators decorators = (DataSetDecorators)request.get( FIDOMsgConst.KEY_DECORATOR );
    if( decorators.hasA( DataSetDecorator.DECORATOR_PRESSURE_INTERPOLATE ) && !fields.contains( VAR_PRESSURE ) )
    {
      fields.addField(0, VAR_PRESSURE );
    }

    if( fields != null )
    {
      checkFields( fields );
      fileNameArray = fields.getFieldArray();
    }

    CalendarWrapper minTimestamp = getMinTime( constraints );
    CalendarWrapper maxTimestamp = getMaxTime( constraints );
    String dirString = null;
    fddatypeString = (String)request.get( FIDOMsgConst.KEY_FDDA_RUN_TYPE );
    try
    {
      dirString = getDirectory( constraints );
    }
    catch( Throwable t )
    {
    }
    if( dirString == null )
    {
      dirString = (String)request.get( FIDOMsgConst.KEY_DIR_NAME );
    }
    if( dirString == null )
    {
      response.error( "Directory parameter not found ", null );
      return;
    }

    DataConstraint domainConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_DOMAIN );
    DataConstraint fddatypeConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_FDDATYPE );

    //**** load values into the lat and lon variables ****//
    readConfigFile( dirString, dimY, dimX, ds, response );

    if( minTimestamp == null || maxTimestamp == null )
    {
      response.warning( "RongMM5Retriever.retrieve() - Message has no timestamp constraint.", null );
    }

    long minTime = minTimestamp.getTime();
    long maxTime = maxTimestamp.getTime();

    //**** Add all of our known dimensions to the DataSet ****//
    ds.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_RONG_MM5 );
    ds.addDimension( dimTime );
    ds.addDimension( dimHalfLevel );
    ds.addDimension( dimFullLevel );
    ds.addDimension( dimY );
    ds.addDimension( dimX );

    CalendarWrapper calendarIndex;
    ArrayList time_steps = new ArrayList();
    ArrayList data = null;

    //**** Loop through all of the desired fields and read the data ****//
    for( int i = 0; i < fileNameArray.length; i++ )
    {
      data = new ArrayList();
      calendarIndex = new CalendarWrapper( minTimestamp );

      //**** If multiple days are requested, loop through them ****//
      while( calendarIndex.getTime() <= maxTimestamp.getTime() )
      {
        String dirName = createDirName( dirString, calendarIndex.getYear(), calendarIndex.getMonth(), calendarIndex.getDay() );
        File file = createFileName( dirName, fileNameArray[i]);
        System.out.println( file.toString()+" time "+calendarIndex );

        if( nonDerivedFields.contains ( fileNameArray[i] ) )
        {
          readData( file, data, time_steps, i, minTimestamp, maxTimestamp, calendarIndex, fileNameArray[i], response );
        }
        calendarIndex.add( Calendar.DAY_OF_MONTH, 1);
        calendarIndex.set( Calendar.HOUR_OF_DAY,0 );

      }
      numHours = time_steps.size();

      //**** Only add dimensions and 1D variables the first time through the loop ****//
      if( i == 0 )
      {
        dimTime.setLength( numHours );
        int j;
        long[] time = new long[ numHours ];
        for( j = 0; j < numHours; j++ )
        {
          Long l = (Long)time_steps.get(j);
          time[j] = l.longValue();
        }
        edu.ucar.rap.fido.data.Variable timeVar =
          new edu.ucar.rap.fido.data.Variable( VAR_TIME, dimTime, time);
        timeVar.setAttribute( new Attribute( "units","seconds since 1970-1-1 00:00:0.0 " ) );
        ds.addVariable( timeVar );
        ds.addVariable( latVar );
        ds.addVariable( lonVar );
        ds.addVariable( latVar2 );
        ds.addVariable( lonVar2 );
        ds.addVariable( halfLevelVar );
        ds.addVariable( fullLevelVar );
        ds.addVariable( sigmaVar );
        ds.addVariable( pstarVar );
        ds.addVariable( terrainVar );
        ds.addVariable( landuseVar );
      }

      //**** Create and add our 3 and 4 dimensional data ****//
      tempInfo = (FieldInfo)fileNameHash.get( fileNameArray[i] );
      boolean logFlag = false;

      //**** Save some of the data for the derived fields ****//
      if( fileNameArray[i].equals( VAR_TEMPERATURE ) )
      {
        logFlag = true;
        temperatureArrayList = (ArrayList)data.clone();
      }
      if( fileNameArray[i].equals( VAR_PRESSURE ) ) pressureArrayList    = (ArrayList)data.clone();
      if( fileNameArray[i].equals( VAR_Q ) ) mixingratioArrayList = (ArrayList)data.clone();

      //**** Derived fields ****//
      if( fileNameArray[i].equals( VAR_RH ) && ds.findVariable( VAR_RH) == null )
      {
        addDerivedFieldRH( ds, numHours, fourDim );
      }
      else if( fileNameArray[i].equals( VAR_DEWPOINT ) )
      {
        addDerivedFieldRH( ds, numHours, fourDim );
        addDerivedFieldDewPoint( ds, numHours, fourDim );
      }
      else if( fileNameArray[i].equals( VAR_DEWPOINTD )  )
      {
        addDerivedFieldRH( ds, numHours, fourDim );
        addDerivedFieldDewPoint( ds, numHours, fourDim );
        addDerivedFieldDewPointDepression( ds, numHours, fourDim );
      }
      else if( fileNameArray[i].equals( VAR_GEOP ) && ds.findVariable( VAR_GEOP ) == null )
      {
        addDerivedFieldGeopotentialHeight( ds, numHours, fourDim );
      }
      else
      {
        String tempUnits = tempInfo.units;
        edu.ucar.rap.fido.data.Dimension[] tempDimension = tempInfo.dimArray;

        //**** 3 and 4 dimensional arrays to hold the data ****//
        double [][][][] allData      = new double[ numHours ][][][];
        double [][][]   allDataThree = new double[ numHours ][][];
        boolean threeDimFlag = false;

        for( int j = 0; j < data.size(); j++ )
        {
          double [][][] hourData = (double [][][])data.get( j );
          if( hourData.length == 1 )
          {
            allDataThree[ j ] = hourData[ 0 ];
            threeDimFlag = true;
          }
          else
          {
              allData[ j ] = hourData;
          }
        }
        edu.ucar.rap.fido.data.Variable tempVar = null;
        if( threeDimFlag )
        {
          tempVar = new edu.ucar.rap.fido.data.Variable( fileNameArray[i], tempDimension, allDataThree );
        }
        else
        {
          tempVar = new edu.ucar.rap.fido.data.Variable( fileNameArray[i], tempDimension, allData );
        }
        tempVar.setUnits( tempUnits );
        Double missingValue = new Double( MISSING_DOUBLE );
        tempVar.setAttribute( new Attribute( "missing_value", missingValue ) );
        ds.addVariable( tempVar );
      }
    }
    }
    catch( OutOfMemoryError ome )
    {
      ds = null;
      System.gc();
      response.error( "file  "+ ome.getMessage(), ome );
      response.put( FIDOMsgConst.KEY_DATA, new DataSet() );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      return;
    }
    catch( Throwable t )
    {
      response.error( "RongMM5Retriever problem", t );
    }
    response.put( FIDOMsgConst.KEY_DATA, ds );
    response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   *  Takes a file which specifies an MM5 output file in Rong format and
   *  reads the data.
   *  The data is returned via a ArrayList with other global parameters being set
   *  after the data is read.
   *  @param dataArrayList holds "time_steps" number of elements which are arrays of doubles.
   *  @param time_steps is the number of time_steps requested and available in the file.
   *  @param Calendars min, max and index specifiy the times requested and being read.
   *  @param field is used for setting the number of levels.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void readData(File file, ArrayList dataArrayList, ArrayList time_steps, int varIndex, CalendarWrapper min,
                       CalendarWrapper max, CalendarWrapper index, String field,
                       Msg response )
  {
    int numLevels = 0;
    double[][][] data = null;
    try
    {
      FileInputStream fis = new FileInputStream( file );
      //**** Give the BufferedInputStream a block size of 4K ****//
      BufferedInputStream bis = new BufferedInputStream(fis, 4096);
      DataInputStream dis = new DataInputStream( bis );

      //------  Read the header and get information   ---------//
      int rows;
      int cols;
      int levels;
      int scaleFactor;
      double scale;
      int interval = 1;  //will grab every "interval" time_steps i.e. every hour or every 6 time_steps

      //**** Fortran pads each write statement with 4 bytes on either end ****//
      readPadding( dis );
      rows = swap( dis.readShort() );
      cols = swap( dis.readShort() );
      numLevels = swap( dis.readShort() );
      scaleFactor = swap( dis.readShort() );
      scale = Math.pow(10, scaleFactor*-1);
      readPadding( dis );
      if( numLevels > 1 )
      {
        setNumLevelVariable( numLevels, field );
      }
      //--------------------- End Header Reading ----------------//

      //**** Check to see if a partial day has been requested ****//
      int stopHour;
      int startHour;
      int stopMinute = 0;
      int startMinute = 0;
      if ( index.getDay() == min.getDay() )
      {
        startHour = index.getHour();
        startMinute = index.getMinute();
      }
      else
      {
        startHour = 0;
      }
      if( index.getDay() == max.getDay() )
      {
        stopHour = max.getHour();
        stopMinute = max.getMinute();
      }
      else
      {
        stopHour = 24;
      }
      int hour = 0;
      int i = 0,j = 0,k = 0;
      int dataHour = 1;
      int forecastHour = min.getHour();
      int minute = 0;
      char dataChar;
      String minuteString = "0";
      String hourString;
      //**** Right now the file reading is fixed at 24 hours ****//
      while( hour < 24 )
      {
        readPadding(dis);

        if( newFormat )
        {
          byte hourBytes[] = new byte[12];
          for( int x = 0 ; x < 12; x++ )
          {
            hourBytes[x] = dis.readByte();
          }
          String dataHourString = new String( hourBytes );
          String yearString     = dataHourString.substring(0,4);
          String monthString    = dataHourString.substring(4,6);
          String dayString      = dataHourString.substring(6,8);
          hourString            = dataHourString.substring(8,10);
          minuteString          = dataHourString.substring(10,12);
          dataHour              = Integer.parseInt( hourString );
          minute                = Integer.parseInt( minuteString );
        }
        else
        {
          dataHour = swap(dis.readShort() );
          hourString = dataHour+"";
        }

        if( hour == 0 )
          forecastHour = dataHour;

        if( varIndex == 0 && dataHour >= 0 && dataHour < 24 && hour >= startHour && hour <= stopHour && minute >=startMinute && minute <= stopMinute )
        {
          CalendarWrapper cw = new CalendarWrapper( index.getTime() );
          //**** set a temporary Calender with the hour of the data ****//
          //**** and the minutes and seconds set to 0               ****//
          cw.set(Calendar.HOUR_OF_DAY, Integer.parseInt( hourString ) );
          cw.set(Calendar.MINUTE, ( Integer.parseInt( minuteString ) ) );
//          cw.set(Calendar.MINUTE, 0 );
          cw.set(Calendar.SECOND, 0 );
          Long l = new Long( cw.getTime() );
          if( hour%interval == 0 )
            time_steps.add( l );
        }

        data = new double[numLevels][rows][cols];
        for( i = 0; i < numLevels; i++ )
        {
          for( j = 0; j < cols; j++ )
          {
            for( k = 0; k < rows; k++ )
            {
              double blah = swap(dis.readShort() );
              double blah2 =  blah * scale;
              data[i][k][j] = blah2;
            }
          }
        }
        //**** Need to deal with the edge effect      ****//
        //**** Do it here so we get all the variables ****//
        //**** Not just 3d ones in the interpolators  ****//
        for( i = 0; i < numLevels; i++ )
        {
          for( j = 0; j < cols; j++ )
          {
            data[i][j][ rows-1 ] = data[i][j][ rows-2 ];
          }
          for( k = 0; k < rows; k++ )
          {
            data[i][cols-1][k] = data[i][cols-2][k];
          }
          data[i][cols-1][rows-1] = data[i][cols-2][rows-2];
        }

        if( hour >= startHour && hour <= stopHour && hour%interval == 0 && minute >=startMinute && minute <= stopMinute )
        {
          dataArrayList.add( data );
        }
        readPadding(dis);
        hour = dataHour;
      }
    }
    catch( EOFException eof )
    {
      // Less than 24 hours is not an error
      Log.debug( "Either less than 24 hours in file or error "+file.toString()+" levels "+numLevels );
      return;
    }
    catch( OutOfMemoryError ome )
    {
      data = null;
      System.gc();
      response.error( "Cant read data - out of memory ", ome );
    }
    catch( FileNotFoundException e )
    {
      Log.debug( "Error finding file: "+file.toString() );
      return;
    }
    catch( IOException ioe )
    {
      response.warning("Error reading from file: "+file.toString(), ioe );
      return;
    }
    catch( Throwable t )
    {
      response.error( "Something wrong with reading data "+file.toString(), t );
      return;
    }

  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Returns strings of fileNames from field name inputs.
   * @param fields is a Class holding names of input fields.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public String[] createFileNameArray( Fields fields )
  {
    String[] fieldsArray = fields.getFieldArray();
    String[] returnVal = new String[ fieldsArray.length ];
    for( int i=0; i < fieldsArray.length; i++ )
    {
      returnVal[ i ] = (String)fieldNameHash.get( fieldsArray[ i ] );
    }

    return returnVal;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Strips off Fortran size descriptor bytes from a data input stream.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void readPadding( DataInputStream dis ) throws IOException
  {
    dis.readShort();
    dis.readShort();
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * swap swaps bytes on a 2 byte short.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public short swap( short s )
  {
    short return_val;
    if( swapFlag ) return_val =  (short)((s<<8) | ((s>>8)&0xff));
    else  return_val = s;

    return return_val;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * swaps bytes on a 4 byte integer.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public int swap( int s )
  {
    int return_val;
    if( swapFlag ) return_val = ( ((s&0xff)<<24) | (((s>>8)&0xff)<<16) | (((s>>16)&0xff)<<8) | ((s>>24)&0xff) );
    else return_val = s;

    return return_val;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * swaps bytes on a 4 byte integer.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public char cswap( char c )
  {
    char return_val;
    if( swapFlag ) return_val = (char)((c<<8) | ((c>>8)&0xff));
    else return_val = c;

    return return_val;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Swaps bytes on an int and returns a double.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public double fswap( int s )
  {
    int tempint =  ( ((s&0xff)<<24) | (((s>>8)&0xff)<<16) | (((s>>16)&0xff)<<8) | ((s>>24)&0xff) );
    return (double)Float.intBitsToFloat( tempint );
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Creates the directory name(s) based on the date(s) requested.
   * @param dirSTring is the base directory where everything is stored.
   * @param year is the year requested.
   * @param month is the month requested.
   * @param day is the day of the month requested.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public String createDirName( String dirString, int year, int month, int day )
  {
    String monthString = null;
    String dayString = null;
    if( month < 9 )
    {
      monthString = "0"+(month+1);
    }
    else
    {
      monthString = ""+(month+1);
    }
    if( day < 10 )
    {
      dayString = "0"+day;
    }
    else
    {
      dayString = ""+day;
    }

    return dirString+"/"+fddatypeString+"/d4/"+year+"/"+monthString+""+dayString;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Creates the filename based on the directory already created and the field
   * name.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public File createFileName( String dirName, String field )
  {
    return new File(dirName+"/"+field);
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Sets the number of levels based on what is found in the file and which
   * field was read first.
   * @param levels is the number of levels read.
   * @param field is the field the levels were read from.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void setNumLevelVariable( int levels, String field )
  {
    if( dimHalfLevel.getLength() == 0 )
    {
      double[] halfdata;
      double[] fulldata;
      if( field.equals("W") )
      {
        dimHalfLevel.setLength( levels-1 );
        dimFullLevel.setLength( levels );
        halfdata = new double[ levels-1 ];
        fulldata = new double[ levels ];
        for( int i = 0;  i<levels-1; i++ )
        {
          halfdata[i] = i+1;
          fulldata[i] = i+1;
        }
        fulldata[ levels-1 ] = levels;
      }
      else
      {
        dimHalfLevel.setLength( levels );
        dimFullLevel.setLength( levels+1 );
        halfdata = new double[ levels ];
        fulldata = new double[ levels+1];
        for( int i = 0;  i<levels; i++ )
        {
          halfdata[i] = i+1;
          fulldata[i] = i+1;
        }
        fulldata[ levels ] = levels+1;
      }

      halfLevelVar = new edu.ucar.rap.fido.data.Variable( VAR_HALFLEVEL, dimHalfLevel, halfdata );
      halfLevelVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_HALF_SIGMA ) );
      fullLevelVar = new edu.ucar.rap.fido.data.Variable( VAR_FULLLEVEL, dimFullLevel, fulldata );
      fullLevelVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_FULL_SIGMA ) );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Reads a configuration file containing either latitude or longitude values
   * specifing geolocation for this data.
   * @param dirString the base directory for the config files.
   * @param dimY is the Dimension for the Y axis.  These values are loaded here.
   * @param dimX is the Dimension for the X axis.  These values are loaded here.
   * @param ds  is the DataSet that is being created in this class.
   *
   */
   //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
 public void readConfigFile( String dirString, edu.ucar.rap.fido.data.Dimension dimY,
                              edu.ucar.rap.fido.data.Dimension dimX, DataSet ds,
                              Msg response )
  {
    try
    {
      File latFile = new File( dirString+"/config/d4/LATCRS" );
      File lonFile = new File( dirString+"/config/d4/LONCRS" );
      File sigmaFile = new File( dirString+"/config/d4/SIGMAH" );
      File pstarFile = new File( dirString+"/config/d4/PSTAR" );
      File terrainFile = new File( dirString+"/config/d4/TERRAIN" );
      File mapfacFile = new File( dirString+"/config/d4/MAPFACCR" );
      File landuseFile = new File( dirString+"/config/d4/LANDUSE" );

      FileInputStream latfis = new FileInputStream( latFile );
      DataInputStream latdis = new DataInputStream( latfis );
      FileInputStream lonfis = new FileInputStream( lonFile );
      DataInputStream londis = new DataInputStream( lonfis );
      FileInputStream sigmafis = new FileInputStream( sigmaFile );
      DataInputStream sigmadis = new DataInputStream( sigmafis );
      FileInputStream pstarfis = new FileInputStream( pstarFile );
      DataInputStream pstardis = new DataInputStream( pstarfis );
      FileInputStream terrainfis = new FileInputStream( terrainFile );
      DataInputStream terraindis = new DataInputStream( terrainfis );
      FileInputStream mapfacfis = new FileInputStream( mapfacFile );
      DataInputStream mapfacdis = new DataInputStream( mapfacfis );
      FileInputStream landusefis = new FileInputStream( landuseFile );
      DataInputStream landusedis = new DataInputStream( landusefis );
     //DataInputStream dis = new DataInputStream( new BufferedInputStream( fis ) );

      //------  Read the header and get information   ---------//
      int rows;
      int cols;
      int levels = 31;
      int i,j,k;
      int toss;  //dummy throw away variable

      //**** Fortran pads each write statement with 4 bytes on either end ****//
      readPadding( sigmadis );
      levels = swap( sigmadis.readInt() );
      toss = swap( sigmadis.readInt() );
      toss = swap( sigmadis.readInt() );
      toss = swap( sigmadis.readInt() );
      readPadding( sigmadis );
      readPadding( pstardis );
      rows = swap( pstardis.readInt() );
      cols = swap( pstardis.readInt() );
      toss = swap( pstardis.readInt() );
      toss = swap( pstardis.readInt() );
      readPadding( pstardis );
      readPadding( latdis );
      rows = swap( latdis.readInt() );
      cols = swap( latdis.readInt() );
      toss = swap( latdis.readInt() );
      readPadding( latdis );
      readPadding( londis );
      rows = swap( londis.readInt() );
      cols = swap( londis.readInt() );
      toss = swap( londis.readInt() );
      readPadding( londis );
      readPadding( landusedis );
      rows = swap( landusedis.readInt() );
      cols = swap( landusedis.readInt() );
      toss = swap( landusedis.readInt() );
      readPadding( landusedis );
      readPadding( terraindis );
      rows = swap( terraindis.readInt() );
      cols = swap( terraindis.readInt() );
      toss = swap( terraindis.readInt() );
      readPadding( terraindis );


      //**** Set the number of rows and columns now that we know them ****//
      dimY.setLength( rows );
      dimX.setLength( cols );
      edu.ucar.rap.fido.data.Dimension[] twoDim = { dimY, dimX };

      double latdata[][] = new double[rows][cols];
      double londata[][] = new double[rows][cols];
      pstardata = new double[rows][cols];
      double latdata2[]  = new double[ rows ];
      double londata2[]  = new double[ cols ];
      double terraindata[][] = new double[rows][cols];
      double landusedata[][] = new double[rows][cols];
      sigmadata  = new double[ levels ];
      for( j = 0; j < cols; j++ )
      {
        for( k = 0; k < rows; k++ )
        {
          latdata[k][j] = fswap( latdis.readInt() );
          londata[k][j] = fswap( londis.readInt() );
          pstardata[k][j] = fswap( pstardis.readInt() );
          terraindata[k][j] = fswap( terraindis.readInt() );
          landusedata[k][j] = fswap( landusedis.readInt() );
          if( j == 0 )
          {
            latdata2[k] = latdata[k][0];
          }
        }
      }
      for( j = 0; j < levels; j++ )
      {
        sigmadata[j] = fswap( sigmadis.readInt() );
      }

      londata2 = londata[1];
      latdata2[0] = latdata2[1] - (latdata2[2] - latdata2[1]);

      //**** Stupid MM5 data that is blank for the last row and column ****//
      for( i = 0; i < cols; i++ )
      {
        latdata[0][i] = latdata[1][i] - (latdata[2][i] - latdata[1][i]) ;
        londata[0][i] = londata[1][i] - (londata[2][i] - londata[1][i]);
        pstardata[0][i] = pstardata[1][i] - (pstardata[2][i] - pstardata[1][i] );
        terraindata[0][i] = terraindata[1][i] - (terraindata[2][i] - terraindata[1][i] );
        landusedata[0][i] = landusedata[1][i] - (landusedata[2][i] - landusedata[1][i] );
      }
      for( i = 0; i < rows; i++ )
      {
        latdata[i][cols-1] = latdata[i][cols-2] - (latdata[i][cols-3] - latdata[i][cols-2] );
        londata[i][cols-1] = londata[i][cols-2] - (londata[i][cols-3] - londata[i][cols-2] );
        pstardata[i][cols-1] = pstardata[i][cols-2];
        terraindata[i][cols-1] = terraindata[i][cols-2];
        landusedata[i][cols-1] = landusedata[i][cols-2];
      }

      londata2[ londata2.length - 1 ] = londata2[ londata2.length - 2 ] +
        ( londata2[ londata2.length - 2 ] - londata2[ londata2.length - 3 ] );

      //**** Create the latitude and longitude variables and add them to the DataSet ****//
      latVar = new edu.ucar.rap.fido.data.Variable( VAR_LATITUDE, twoDim, latdata);
      latVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_DEGREES_NORTH ) );
      lonVar = new edu.ucar.rap.fido.data.Variable( VAR_LONGITUDE, twoDim, londata);
      lonVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_DEGREES_EAST ) );
      latVar2 = new edu.ucar.rap.fido.data.Variable( "lat", dimY, latdata2 );
      latVar2.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_DEGREES_NORTH ) );
      lonVar2 = new edu.ucar.rap.fido.data.Variable( "lon", dimX, londata2);
      lonVar2.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_DEGREES_EAST ) );
      sigmaVar = new edu.ucar.rap.fido.data.Variable( "sigma", dimHalfLevel, sigmadata );
      sigmaVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_HALF_SIGMA ) );
      pstarVar = new edu.ucar.rap.fido.data.Variable( "pstar", twoDim, pstardata );
      pstarVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_PSTAR ) );
      terrainVar = new edu.ucar.rap.fido.data.Variable( VAR_ELEVATION, twoDim, terraindata );
      terrainVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_METERS ) );
      landuseVar = new edu.ucar.rap.fido.data.Variable( VAR_LANDUSE, twoDim, landusedata );
      landuseVar.setAttribute( new Attribute( "units", ATTRIBUTE_UNITS_CATEGORIES ) );


      latfis.close();
      lonfis.close();
      sigmafis.close();
      pstarfis.close();
      terrainfis.close();
      landusefis.close();

    }
    catch( OutOfMemoryError ome )
    {
      response.error( "Error handling config files - out of memory", ome );
      System.gc();
    }
    catch( Throwable t )
    {
      response.error( "Error handling config files ", t );
      return;
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field RH/
   * @param ds  The data set to load the new field into.
   * @param numHours The number of time_steps to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldRH( DataSet ds, int numHours, edu.ucar.rap.fido.data.Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//
    /** If it doesn't exist, add it, if it does do nothing (not an error) */
    if( ds.findVariable( VAR_RH ) == null )
    {
      String tempUnits = RH_UNITS;
      double [][][][] allData      = new double[ numHours ][][][];
      for( int j = 0; j < numHours; j++ )
      {
        double [][][] tempHourData = (double [][][])temperatureArrayList.get( j );
        double [][][] pressHourData = (double [][][])pressureArrayList.get( j );
        double [][][] mixingHourData = (double [][][])mixingratioArrayList.get( j );


        rhArrayList.add( j,  (double[][][])edu.ucar.rap.util.unit.DerivedFields.calcRelativeHumidity(  pressHourData, tempHourData, mixingHourData ) );
        allData[ j ] = (double[][][])rhArrayList.get( j );
      }

      edu.ucar.rap.fido.data.Variable tempVar = new edu.ucar.rap.fido.data.Variable( VAR_RH, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field DewPoint
   * @param ds  The data set to load the new field into.
   * @param numHours The number of time_steps to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldDewPoint( DataSet ds, int numHours, edu.ucar.rap.fido.data.Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//
    /** If it doesn't exist, add it, if it does do nothing (not an error) */
    if( ds.findVariable( VAR_DEWPOINT ) == null )
    {
      String tempUnits = DEWPOINT_UNITS;

      double [][][][] allData  = (double[][][][])edu.ucar.rap.util.unit.DerivedFields.calcDewPoint(  temperatureArrayList, rhArrayList );
      edu.ucar.rap.fido.data.Variable tempVar = new edu.ucar.rap.fido.data.Variable( VAR_DEWPOINT, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field Dewpoint depression by retrieving temperature
   * and dewpoint from the dataset and subtracting.
   * @param ds  The data set to load the new field into.
   * @param numHours The number of time_steps to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldDewPointDepression( DataSet ds, int numHours,
  edu.ucar.rap.fido.data.Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//
    /** If it doesn't exist, add it, if it does do nothing (not an error) */
    if( ds.findVariable( VAR_DEWPOINTD ) == null )
    {

      String tempUnits = DEWPOINTD_UNITS;
      double [][][][] allData;
      double[][][][] temperature = (double[][][][])(( edu.ucar.rap.fido.data.Variable )ds.findVariable( VAR_TEMPERATURE )).getData();
      double[][][][] dewpoint    = (double[][][][])(( edu.ucar.rap.fido.data.Variable )ds.findVariable( VAR_DEWPOINT )).getData();

      allData = new double[ temperature.length ][][][];
      for( int t = 0; t < temperature.length; t++ )
      {
        allData[t] = new double[ temperature[ t ].length][][];
        for( int i = 0; i < temperature[ t ].length; i++ )
        {
          allData[t][i] = new double[ temperature[t][i].length][];
          for( int j = 0; j < temperature[t][i].length; j++ )
          {
            allData[t][i][j] = new double[ temperature[t][i][j].length];
            for( int k = 0; k < temperature[t][i][j].length; k++ )
            {
              allData[t][i][j][k] = temperature[t][i][j][k] - dewpoint[t][i][j][k];
            }
          }
        }
      }

      edu.ucar.rap.fido.data.Variable tempVar = new edu.ucar.rap.fido.data.Variable( VAR_DEWPOINTD, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field Geopotential Height by retrieving temperature
   * pstar, sigma and terrain and calculating it.
   * @param ds  The data set to load the new field into.
   * @param numHours The number of time_steps to create.
   * @param threeDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldGeopotentialHeight( DataSet ds, int numHours, edu.ucar.rap.fido.data.Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//
    /** If it doesn't exist, add it, if it does do nothing (not an error) */
    if( ds.findVariable( VAR_GEOP ) == null )
    {
      String tempUnits = ATTRIBUTE_UNITS_METERS;

      double [][][][] allData      = new double[ numHours ][][][];
      double [] sigmaData        = (double[])((Variable)ds.findVariable( VAR_LEVEL_SIGMA )).getData();
      double [][] pstarData        = (double[][])((Variable)ds.findVariable( VAR_PSTAR )).getData();
      double [][] terrainData      = (double[][])((Variable)ds.findVariable( VAR_ELEVATION )).getData();

      for( int j = 0; j < numHours; j++ )
      {
        double [][][] tempHourData = (double [][][])temperatureArrayList.get( j );
        allData[ j ] = DerivedFields.calcNonHydroGeoPotential( pstarData, sigmaData, tempHourData.length  );
//        allData[ j ] = DerivedFields.calcHydroGeoPotential( pstarData, terrainData, tempHourData, sigmaData );
      }

      edu.ucar.rap.fido.data.Variable tempVar = new edu.ucar.rap.fido.data.Variable( VAR_GEOP, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }

  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Check the field list and check to make sure derived fields have
   * the required input fields to work.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void checkFields( Fields fields )
  {
    if( fields.contains( "RH" ) )
    {
      if( !fields.contains( "T" ) )
      {
        fields.addField( 0,"T" );
      }
      if( !fields.contains( "P" ) )
      {
        fields.addField( 0,"P" );
      }
      if( !fields.contains( "Q" ) )
      {
        fields.addField( 0,"Q" );
      }
    }
    if( fields.contains( VAR_GEOP ) && !fields.contains( VAR_TEMPERATURE ) )
    {
      fields.addField( 0, VAR_TEMPERATURE );
    }
    if( fields.contains( VAR_DEWPOINT ) && !fields.contains( VAR_RH ) )
    {
        fields.addField( 0, VAR_RH );
        checkFields( fields );
    }
    if( fields.contains( VAR_DEWPOINTD ) && !fields.contains( VAR_DEWPOINT ) )
    {
        fields.addField( 0, VAR_DEWPOINT );
        checkFields( fields );
    }

  }
  public static void main( String args[] )
  {
    try
    {
      EnvironmentVariables.init( args );
      Msg m, resp;
      String filename;
      String startModelHour = EnvironmentVariables.get( "RONG_MM5_RETRIEVER_START_MODEL_HOUR", "0" );
      String endModelHour = EnvironmentVariables.get( "RONG_MM5_RETRIEVER_END_MODEL_HOUR", "23" );
      String startModelMinute = EnvironmentVariables.get( "RONG_MM5_RETRIEVER_START_MODEL_MINUTE", "0" );
      String endModelMinute = EnvironmentVariables.get( "RONG_MM5_RETRIEVER_END_MODEL_MINUTE", "59" );
      int startModelHourInt = Integer.valueOf( startModelHour ).intValue();
      int endModelHourInt = Integer.valueOf( endModelHour).intValue();
      int startModelMinuteInt = Integer.valueOf( startModelMinute ).intValue();
      int endModelMinuteInt = Integer.valueOf( endModelMinute).intValue();
      System.out.println( "Start hour "+startModelHour+ " end hour "+endModelHour+ " start minute "+startModelMinute+" end minute "+endModelMinute );
      try
      {
        startModelHourInt = Integer.parseInt( startModelHour );
        endModelHourInt = Integer.parseInt( endModelHour );
      }
      catch( Throwable ignore )
      {
      }
      CalendarWrapper minTime = new CalendarWrapper( 2005, 2, 8, startModelHourInt ,startModelMinuteInt ,0 );
      CalendarWrapper maxTime = new CalendarWrapper( 2005, 2, 8, endModelHourInt, endModelMinuteInt, 0 );
      Constraints constraints = new Constraints();
      MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
      constraints.addConstraint( mm );
      ValueConstraint domainConstraint = new ValueConstraint( ConstraintType.DOMAIN, "d4" );
//      ValueConstraint fddatypeConstraint = new ValueConstraint( ConstraintType.FDDATYPE, "fcst" );
      Fields fields = new Fields();
//      fields.addField( "P" );
//      fields.addField( "T" );
//      fields.addField( "Q" );
//      fields.addField( "RH" );
//      fields.addField( "DEWPOINT" );
//      fields.addField( "DEWPOINTD" );
//      fields.addField( "U" );
//      fields.addField( "V" );
//      fields.addField( VAR_GEOP );
      fields.addField( "T2" );
      fields.addField( "U10" );
      fields.addField( "V10" );
      constraints.addConstraint( domainConstraint );
//      constraints.addConstraint( fddatypeConstraint );

      DataSetDecorators decorators = new DataSetDecorators();
//      decorators.addHeightInterpolate( 300 );
      decorators.addPressureInterpolate( 25 );
      decorators.finalizeDecorator();

      RongMM5Retriever myRetriever = new RongMM5Retriever();

      DataSet ds;
      edu.ucar.rap.fido.output.NetCDFWriter ncdfwriter;
      String directory = EnvironmentVariables.get( "HANK_HACK_RONGDATA_DIR", "/d3/mm5_vmet/" );
      for( int i = 0; i < 1; i++ )
      {
        m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );

        m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_RONG_MM5 );
        m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
        m.put( FIDOMsgConst.KEY_DATA_FIELDS, fields );
        m.put( FIDOMsgConst.KEY_DECORATOR, decorators );
        m.put( FIDOMsgConst.KEY_FDDA_RUN_TYPE, "final" );
//        m.put( FIDOMsgConst.KEY_DIR_NAME, "/raid/mm5/vpg-test/" );
        m.put( FIDOMsgConst.KEY_DIR_NAME, directory );

        resp = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
        myRetriever.retrieve( m,resp );

        if( resp.hasa( Msg.KEY_ERROR ) )
        {
          System.gc();
          ArrayList errorList = (ArrayList)resp.get( Msg.KEY_ERROR );
          for( int j = 0; j < errorList.size(); j++ )
          {
            ErrorContainer ec = (ErrorContainer)errorList.get( i );
            String errors = ec.getEnglishString();
            Log.error( "ERROR From FIDO : " + errors, null );
          }
        }

        ds = (DataSet)resp.get(FIDOMsgConst.KEY_DATA);
        DataSetDecorator.decorateDataSet( ds, decorators.getDecorators(), resp );

        filename = minTime.toString()+".grb";
//        ncdfwriter = new edu.ucar.rap.fido.output.NetCDFWriter();
//        ncdfwriter.writeFile( filename, ds );
        TwoDSlabWriter writer = new edu.ucar.rap.fido.output.TwoDSlabWriter();
        writer.writeFile( filename, ds );

        minTime.add( Calendar.DAY_OF_MONTH, 1);
        maxTime.add( Calendar.DAY_OF_MONTH, 1);
        constraints = new Constraints();
        mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
        constraints.addConstraint( mm );
        ds = null;
        System.gc();
      }

    }
    catch( Throwable t )
    {
      System.out.println( t.getMessage() );
      //Log.error("Error: in main"+t, t );
    }
  }

}


