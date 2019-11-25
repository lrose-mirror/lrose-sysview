// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.retriever;

import java.io.*;
import java.lang.reflect.Field;
import java.util.*;


import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.MinMaxConstraint;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.decorator.DataSetDecorator;
import edu.ucar.rap.fido.decorator.DataSetDecorators;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.output.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.unit.DerivedFields;
import edu.ucar.rap.util.io.LittleEndianDataInputStream;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.msg.Msg;


/**
 * Title:
 * Description:  Reads MM5 output in Rong Shang Sheu's format and
 *               loads it into a DataSet.
 * Company:
 * @author       Hank Fisher + Troy Sandblom
 * @version 1.0
 */

public class CQTMM5Retriever extends FileRetriever implements IDataConst
{
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_CQT_MM5;
  private static final String DEFAULT_DOMAIN = "d3";
  private static final String DEFAULT_RUN_TYPE = "final";

  private static final int ONEDIMCONST       = 1;
  private static final int TWODIMCONST       = 2;
  private static final int THREEDIMCONST     = 3;
  private static final int HALFSIGMADIMCONST = 4;
  private static final int FULLSIGMADIMCONST = 5;

  protected static final int UNKNOWN_TYPE  = 0;
  protected static final int CLW_TYPE      = HALFSIGMADIMCONST;
  protected static final int PRESSURE_TYPE = HALFSIGMADIMCONST;
  protected static final int Q_TYPE        = HALFSIGMADIMCONST;
  protected static final int RNW_TYPE      = HALFSIGMADIMCONST;
  protected static final int TEMPERATURE_TYPE = HALFSIGMADIMCONST;
  protected static final int UWIND_TYPE    = HALFSIGMADIMCONST;
  protected static final int VWIND_TYPE    = HALFSIGMADIMCONST;
  protected static final int WWIND_TYPE    = FULLSIGMADIMCONST;
  protected static final int GROUNDT_TYPE  = THREEDIMCONST;
  protected static final int LHFX_TYPE     = THREEDIMCONST;
  protected static final int LWDOWN_TYPE   = THREEDIMCONST;
  protected static final int PBL_TYPE      = THREEDIMCONST;
  protected static final int PREC_TYPE     = THREEDIMCONST;
  protected static final int SHFX_TYPE     = THREEDIMCONST;
  protected static final int SNOWCOVR_TYPE = THREEDIMCONST;
  protected static final int SOILT1_TYPE   = THREEDIMCONST;
  protected static final int SOILT2_TYPE   = THREEDIMCONST;
  protected static final int SOILT3_TYPE   = THREEDIMCONST;
  protected static final int SOILT4_TYPE   = THREEDIMCONST;
  protected static final int SOILT5_TYPE   = THREEDIMCONST;
  protected static final int SOILT6_TYPE   = THREEDIMCONST;
  protected static final int SWDOWN_TYPE   = THREEDIMCONST;
  protected static final int T2_TYPE       = THREEDIMCONST;
  protected static final int TSEASFC_TYPE  = THREEDIMCONST;
  protected static final int U10_TYPE      = THREEDIMCONST;
  protected static final int V10_TYPE      = THREEDIMCONST;

  protected static final String UNITS      = "units";
  private String slash;


  //**************** DERIVED FIELDS **********************//
  protected static final String RH_UNITS       = "percent";
  protected static final int    RH_TYPE        = THREEDIMCONST;

  protected static ArrayList nonDerivedFields = new ArrayList();

  private String fddatypeString;
  private String domainString;
  public Hashtable fileNameHash = new Hashtable();
  public Hashtable fieldNameHash = new Hashtable();
  public double sigmadata[];
  public double pstardata[][];

  Dimension dimHalfLevel;
  Dimension dimFullLevel;
  Variable latVar;
  Variable lonVar;
  Variable latVar2;
  Variable lonVar2;
  Variable halfLevelVar;
  Variable fullLevelVar;
  Variable sigmaVar;
  Variable pstarVar;
  Variable terrainVar;

  ArrayList temperatureArrayList = new ArrayList();
  ArrayList pressureArrayList    = new ArrayList();
  ArrayList mixingratioArrayList = new ArrayList();
  ArrayList rhArrayList          = new ArrayList();

  int numHours;

  //**** Internal class for storing Field information ****//
  class FieldInfo
  {
    public String units;
    public Dimension[] dimArray;
    public FieldInfo(String name, Dimension[] dim, String units )
    {
      this.units = units;
      dimArray = dim;
    }
  }

  private boolean swapFlag = true;
  private boolean levelsAll = true;
  //**** Default if nothing is given ****//
  private String[] fileNameArray;

  public CQTMM5Retriever()
  {
    super( FIDO_DATATYPE );
    slash = System.getProperty( "file.separator" );
  }

  public void retrieve(Msg request, Msg response)
  {
    DataSet ds = new DataSet();

    //**** setup default dimensions and hashtable to hold them ****//
    Dimension dimOne  = new Dimension( "one", 1 );
    Dimension dimTime = new Dimension( DIM_TIME );
    dimHalfLevel      = new Dimension( DIM_HALFLEVEL);
    dimFullLevel      = new Dimension( DIM_FULLLEVEL);
    Dimension dimY    = new Dimension( DIM_LAT );
    Dimension dimX    = new Dimension( DIM_LON );
    Dimension[] threeDim = { dimTime, dimY, dimX };
    Dimension[] fourDim  = { dimTime, dimHalfLevel, dimY, dimX };
    Dimension[] wDim     = { dimTime, dimFullLevel, dimY, dimX };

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
    Dimension[] currentDimension = null;
    boolean   dateListExists = false;



    //**** Use reflection to load all attributes from declared fields into ****//
    //**** the hashtable to be used later to create DataSet Variables ****//
    Field[] constFields = IDataConst.class.getDeclaredFields();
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
            name = (String) constFields[ i ].get( CQTMM5Retriever.class );
            nonDerivedFields.add( name );
            realNameFieldName      = "LONG_NAME_"+fieldName.substring( 0, fieldName.indexOf( "FILENAME" )-1 );
            realNameField          = IDataConst.class.getDeclaredField( realNameFieldName );
            realName               = (String)realNameField.get( IDataConst.class );
            fieldNameHash.put( realName, name );
            dimensionTypeFieldName = fieldName.substring( 0, fieldName.indexOf( "FILENAME" ) )+"TYPE";
            dimensionField         = CQTMM5Retriever.class.getDeclaredField( dimensionTypeFieldName );
            dimensionValue         = (int)dimensionField.getInt( CQTMM5Retriever.class );
            switch (dimensionValue)
            {
              case 3: currentDimension = threeDim; break;
              case 4: currentDimension = fourDim; break;
              case 5: currentDimension = wDim; break;
            }

            unitsFieldName = fieldName.substring( 0,fieldName.indexOf( "FILENAME" ) )+"UNITS";
            unitsField     = IDataConst.class.getDeclaredField( unitsFieldName );
            units          = (String) unitsField.get( CQTMM5Retriever.class );
            tempInfo = new FieldInfo( name, currentDimension, units );
            fileNameHash.put( name, tempInfo );
          }
          catch( Throwable t )
          {
            response.warning( "CQTMM5Retriever: reflection failed ", t );
          }
        }
      }
      //********************* End hashtable and default dimension creation ******//

      //**** Read in the constraints and message information ****//
      Constraints constraints = Constraints.getMsgConstraints( request );
      Fields fields = (Fields)request.get( FIDOMsgConst.KEY_DATA_FIELDS );
      DataSetDecorators decorators = (DataSetDecorators)request.get( FIDOMsgConst.KEY_DECORATOR );
      if( fields == null )
      {
        response.error( "CQTMM5Retriever.retrieve: Fields are missing ", null );
        return;
      }
      if( decorators != null )
      {
        if( decorators.hasA( DataSetDecorator.DECORATOR_PRESSURE_INTERPOLATE ) && !fields.contains( VAR_PRESSURE ) )
        {
          fields.addField( 0, VAR_PRESSURE );
        }
      }
      long[] dateList = (long[]) request.get( FIDOMsgConst.KEY_DATE_LIST );
      if( dateList == null )
      {
        CalendarWrapper minDate = getMinTime( constraints );
        CalendarWrapper maxDate = getMaxTime( constraints );

        if( minDate == null || maxDate == null )
        {
          response.error( "Missing constraint: Missing date/time constraint", null );
          return;
        }

        dateList = createDateList( minDate, maxDate );
      }
      dateListExists = ( dateList != null );

      checkFields( fields );
      fileNameArray = fields.getFieldArray();

      String dirString = null;
      //**** Need the following try catch because null is not really an error ****//
      //**** so we need to catch the null throwable and do nothing with it    ****//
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
        response.error( "Missing Parameter: The request did not contain a {0} parameter.", null );
        response.put( FIDOMsgConst.KEY_DATA, new DataSet() );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
        return;
      }
      //**** load values into the lat and lon variables ****//
      readConfigFile( dirString, dimY, dimX, ds, response );
      readExtraFile( dirString, dimOne, ds, response );

      //**** Add all of our known dimensions to the DataSet ****//
      ds.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_RONG_MM5 );
      ds.addDimension( dimTime );
      ds.addDimension( dimHalfLevel );
      ds.addDimension( dimFullLevel );
      ds.addDimension( dimY );
      ds.addDimension( dimX );

      CalendarWrapper calendarIndex;
      ArrayList hours = new ArrayList();
      ArrayList data = null;

      //**** Loop through all of the desired fields and read the data ****//
      for( int i = 0; i < fileNameArray.length; i++ )
      {
        data = new ArrayList();

        if( dateListExists )
        {
          for( int j = 0; j < dateList.length; j++ )
          {
            calendarIndex = new CalendarWrapper( dateList[j] );
            String dirName = createDirName( dirString, calendarIndex.getYear(), calendarIndex.getMonth(), calendarIndex.getDay() );
            File file = createFileName( dirName, fileNameArray[i] );

            if( nonDerivedFields.contains( fileNameArray[i] ) )
            {
              readData( file, dateList[j], data, hours, i, fileNameArray[i], response );
//              readData( file, data, hours, i, calendarIndex, fileNameArray[i], response );
            }
          }
        }
        numHours = hours.size();

        //**** Only add dimensions and 1D variables the first time through the loop ****//
        if( i == 0 )
        {
          dimTime.setLength( numHours );
          int j;
          long[] time = new long[ numHours ];
          for( j = 0; j < numHours; j++ )
          {
            Long l = (Long)hours.get(j);
            time[j] = l.longValue();
          }
          Variable timeVar = new Variable( VAR_TIME, dimTime, time);
          timeVar.setAttribute( new Attribute( UNITS,"seconds since 1970-1-1 00:00:0.0 " ) );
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
        }

        //**** Create and add our 3 and 4 dimensional data ****//
        tempInfo = (FieldInfo)fileNameHash.get( fileNameArray[i] );
        boolean logFlag = false;

        //**** Save some of the data for the derived fields ****//
        if( fileNameArray[i].equals( TEMPERATURE_FILENAME ) )
        {
          logFlag = true;
          temperatureArrayList = (ArrayList)data.clone();
        }
        if( fileNameArray[i].equals( PRESSURE_FILENAME ) ) pressureArrayList    = (ArrayList)data.clone();
        if( fileNameArray[i].equals( Q_FILENAME ) ) mixingratioArrayList = (ArrayList)data.clone();

        //**** Derived fields so far ****//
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
          Dimension[] tempDimension = tempInfo.dimArray;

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
          Variable tempVar = null;
          if( threeDimFlag )
          {
            tempVar = new Variable( fileNameArray[i], tempDimension, allDataThree );
          }
          else
          {
            tempVar = new Variable( fileNameArray[i], tempDimension, allData );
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
      response.error( "CQTMM5Retriever: Out of Memory", ome );
      response.put( FIDOMsgConst.KEY_DATA, null );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      return;
    }
    catch( Throwable t )
    {
      response.error( "Retrieve failed ", t );
    }
    response.put( FIDOMsgConst.KEY_DATA, ds );
    response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
  }

  private long[] createDateList( CalendarWrapper minDateCW, CalendarWrapper maxDateCW )
  {
    minDateCW.set( Calendar.MINUTE, 0 );
    minDateCW.set( Calendar.SECOND, 0 );
    maxDateCW.set( Calendar.MINUTE, 0 );
    maxDateCW.set( Calendar.SECOND, 0 );

    long   minDate      = minDateCW.getTime();
    long   maxDate      = maxDateCW.getTime();
    int    dateListSize = (int) ( ( maxDate - minDate ) / 3600 ) + 1;
    long[] dateList     = new long[ dateListSize ];
    long   date         = minDate;

    for( int i = 0; i < dateList.length; i++ )
    {
      dateList[i] = date;
      date += 3600;
    }

    return dateList;
  }


  /**
   *
   *
   * @param dataFile The data file to read
   * @param date The date we are looking for
   * @param data Used to pass back the data
   * @param hours Used to pass back the date/time for the data
   */
  private void readData( File dataFile, long date, ArrayList dataList, ArrayList hourList, int varIndex, String field, Msg response )
  {
    try
    {
      LittleEndianDataInputStream in          = new LittleEndianDataInputStream( new FileInputStream( dataFile ) );
      CalendarWrapper             datetime    = new CalendarWrapper( date );
      int                         hour        = datetime.getHour();
      int                         rowCount    = 0;
      int                         colCount    = 0;
      int                         levCount    = 0;
      int                         scaleFactor = 0;
      double[][][]                data        = null;
      double                      scale       = 0;

      /* read the header */
      in.skipBytes( 4 );
      rowCount    = in.readShort();
      colCount    = in.readShort();
      levCount    = in.readShort();
      scaleFactor = in.readShort();
      scale       = Math.pow( 10, -scaleFactor );
      in.skipBytes( 4 );

      /* move ahead in the data stream until we find the hour we want */
      while( in.available() > 0 )
      {
        in.skipBytes( 4 );
        int h = in.readShort();

        /* are we in the right place now? */
        if( h == hour )
        {
          /* we are now positioned where we want to be in the stream */
          break;
        }

        /* skip this chunk of data */
        in.skipBytes( rowCount * colCount * levCount * 2 );
        in.skipBytes( 4 );
      }

      /* are we at the end of the file or beginning of the data? */
      if( in.available() <= 0 )
      {
        /* this file does not contain the hour we want */
        Log.info( "This file does not contain the hour we want" );
        return;
      }

      /* initialize the data array */
      data = new double[ levCount ][ rowCount ][ colCount ];

      /* read this chunk of data */
      for( int k = 0; k < levCount; k++ )
      {
        for( int j = 0; j < colCount; j++ )
        {
          for( int i = 0; i < rowCount; i++ )
          {
            data[ k ][ i ][ j ] = ( (double) (in.readShort() ) ) * scale;
          }
        }
      }

      /* return the data and the date */
      dataList.add( data );
      if( varIndex == 0 ) hourList.add( new Long( date ) );
      if( levCount > 1 ) setNumLevelVariable( levCount, field );
    }
    catch( FileNotFoundException fnfx )
    {
      response.error( "File not found: " + dataFile.toString(), fnfx );
    }
    catch( Throwable t )
    {
      Log.error( "Could not read time: " + new CalendarWrapper( date ), t );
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

    String baseDir = EnvironmentVariables.get( "CQTMM5_BASE_DIRECTORY", "mm5_raw" );

    return dirString + slash + baseDir + slash + year + slash + monthString + "" + dayString;
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Creates the filename based on the directory already created and the field
   * name.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public File createFileName( String dirName, String field )
  {
    return new File(dirName+ slash +field);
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
      if( field.equals( WWIND_FILENAME ) )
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

      halfLevelVar = new Variable( VAR_HALFLEVEL, dimHalfLevel, halfdata );
      halfLevelVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_HALF_SIGMA ) );
      fullLevelVar = new Variable( VAR_FULLLEVEL, dimFullLevel, fulldata );
      fullLevelVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_FULL_SIGMA ) );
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
 public void readConfigFile( String dirString, Dimension dimY, Dimension dimX, DataSet ds,
                              Msg response  )
  {
    try
    {
      File latFile     = new File( dirString+"/config/LATCRS" );
      File lonFile     = new File( dirString+"/config/LONCRS" );
      File sigmaFile   = new File( dirString+"/config/SIGMAH" );
      File pstarFile   = new File( dirString+"/config/PSTAR" );
      File terrainFile = new File( dirString+"/config/TERRAIN" );
      File mapfacFile  = new File( dirString+"/config/MAPFACCR" );
      File landuseFile = new File( dirString+"/config/LANDUSE" );

      BufferedInputStream latfis     = new BufferedInputStream( new FileInputStream( latFile ), 4096 );
      LittleEndianDataInputStream latdis     = new LittleEndianDataInputStream( latfis );
      BufferedInputStream lonfis     = new BufferedInputStream( new FileInputStream( lonFile ), 4096 );
      LittleEndianDataInputStream londis     = new LittleEndianDataInputStream( lonfis );
      BufferedInputStream sigmafis   = new BufferedInputStream( new FileInputStream( sigmaFile ), 4096 );
      LittleEndianDataInputStream sigmadis   = new LittleEndianDataInputStream( sigmafis );
      BufferedInputStream pstarfis   = new BufferedInputStream( new FileInputStream( pstarFile ), 4096 );
      LittleEndianDataInputStream pstardis   = new LittleEndianDataInputStream( pstarfis );
      BufferedInputStream terrainfis = new BufferedInputStream( new FileInputStream( terrainFile ), 4096 );
      LittleEndianDataInputStream terraindis = new LittleEndianDataInputStream( terrainfis );
      BufferedInputStream mapfacfis  = new BufferedInputStream( new FileInputStream( mapfacFile ), 4096 );
      LittleEndianDataInputStream mapfacdis  = new LittleEndianDataInputStream( mapfacfis );
      BufferedInputStream landusefis = new BufferedInputStream( new FileInputStream( landuseFile ), 4096 );
      LittleEndianDataInputStream landusedis = new LittleEndianDataInputStream( landusefis );

      //------  Read the header and get information   ---------//
      int rows;
      int cols;
      int levels;
      int i,j,k;

      //**** Fortran pads each write statement with 4 bytes on either end ****//
      sigmadis.skipBytes( 4 );
      levels = sigmadis.readInt();
      sigmadis.skipBytes( 4 * 4 );
      pstardis.skipBytes( 4 );
      rows =  pstardis.readInt();
      cols =  pstardis.readInt();
      pstardis.skipBytes( 4 * 3 );
      latdis.skipBytes( 4 );
      rows =  latdis.readInt();
      cols =  latdis.readInt();
      latdis.skipBytes( 4 * 2 );
      londis.skipBytes( 4 );
      rows =  londis.readInt();
      cols =  londis.readInt();
      londis.skipBytes( 4 * 2 );
      terraindis.skipBytes( 4 );
      rows =  terraindis.readInt();
      cols =  terraindis.readInt();
      terraindis.skipBytes( 4 * 2 );


      //**** Set the number of rows and columns now that we know them ****//
      dimY.setLength( rows );
      dimX.setLength( cols );
      Dimension[] twoDim = { dimY, dimX };

      double latdata[][] = new double[rows][cols];
      double londata[][] = new double[rows][cols];
      pstardata = new double[rows][cols];
      double latdata2[]  = new double[ rows ];
      double londata2[]  = new double[ cols ];
      double terraindata[][] = new double[rows][cols];
      sigmadata  = new double[ levels ];
      for( j = 0; j < cols; j++ )
      {
        for( k = 0; k < rows; k++ )
        {
          if( j == 8 && k == 52 )
          {
            int breakPointInteger = 0;
          }
          latdata[k][j] =  latdis.readFloat();
          londata[k][j] =   londis.readFloat();
          pstardata[k][j] =  pstardis.readFloat();
          terraindata[k][j] =   terraindis.readFloat();
          if( londata[k][j] > -1 )
          {
            int breakPointInteger = 0;
          }
          if( j == 0 )
          {
            latdata2[k] = latdata[k][0];
          }
        }
      }
      for( j = 0; j < levels; j++ )
      {
        sigmadata[j] =   sigmadis.readFloat();
      }

      londata2 = londata[1];
      latdata2[0] = latdata2[1] - (latdata2[2] - latdata2[1]);
      //**** Stupid MM5 last row and col missing fix ****/;/
      for( i = 0; i < cols; i++ )
      {
        latdata[0][i] = latdata[1][i] - (latdata[2][i] - latdata[1][i]) ;
        londata[0][i] = londata[1][i] - (londata[2][i] - londata[1][i]);
        pstardata[0][i] = pstardata[1][i] - (pstardata[2][i] - pstardata[1][i] );
        terraindata[0][i] = terraindata[1][i] - (terraindata[2][i] - terraindata[1][i] );
      }
      for( i = 0; i < rows; i++ )
      {
        latdata[i][cols-1] = latdata[i][cols-2] - (latdata[i][cols-3] - latdata[i][cols-2] );
        londata[i][cols-1] = londata[i][cols-2] - (londata[i][cols-3] - londata[i][cols-2] );
        pstardata[i][cols-1] = pstardata[i][cols-2];
        terraindata[i][cols-1] = terraindata[i][cols-2];
      }

      londata2[ londata2.length - 1 ] = londata2[ londata2.length - 2 ] +
        ( londata2[ londata2.length - 2 ] - londata2[ londata2.length - 3 ] );

      //**** Create the latitude and longitude variables and add them to the DataSet ****//
      latVar = new Variable( VAR_LATITUDE, twoDim, latdata);
      latVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_NORTH ) );
      lonVar = new Variable( VAR_LONGITUDE, twoDim, londata);
      lonVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_EAST ) );
      latVar2 = new Variable( VAR_LAT, dimY, latdata2 );
      latVar2.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_NORTH ) );
      lonVar2 = new Variable( VAR_LON, dimX, londata2);
      lonVar2.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_EAST ) );
      sigmaVar = new Variable( VAR_LEVEL_SIGMA, dimHalfLevel, sigmadata );
      sigmaVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_HALF_SIGMA ) );
      pstarVar = new Variable( VAR_PSTAR, twoDim, pstardata );
      pstarVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_PSTAR ) );
      terrainVar = new Variable( VAR_ELEVATION, twoDim, terraindata );
      terrainVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_METERS ) );


      latfis.close();
      lonfis.close();
      sigmafis.close();
      pstarfis.close();
      terrainfis.close();

    }
    catch( OutOfMemoryError ome )
    {
      response.error( "FIDO Server.CQTMM5Retriever ran out of memory", ome );
      System.gc();
    }
    catch( Throwable t )
    {
      response.error( "CQTMM5Retriever:Error reading config files ", t );
      return;
    }

  }

  public void readExtraFile( String dirString, Dimension dim, DataSet ds, Msg response )
  {
    try
    {
      File            extraFile = new File( dirString + "/config/extra" );
      BufferedReader  in        = new BufferedReader( new InputStreamReader( new FileInputStream( extraFile ) ) );
      String          line      = in.readLine();
      StringTokenizer tokens    = new StringTokenizer( line );

      double coneFactor = Double.parseDouble( tokens.nextToken() );
      double centerLon  = Double.parseDouble( tokens.nextToken() );

      Variable coneFactorVar = new Variable( IDataConst.VAR_CONE_FACTOR, dim, new double[] { coneFactor } );
      Variable centerLonVar  = new Variable( IDataConst.VAR_CENTER_LON, dim, new double[] { centerLon } );

      ds.addVariable( coneFactorVar );
      ds.addVariable( centerLonVar );
    }
    catch( Throwable t )
    {
      response.error( "Could not read the \"extra\" file", t );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field RH/
   * @param ds  The data set to load the new field into.
   * @param numHours The number of hours to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldRH( DataSet ds, int numHours, Dimension[] fourDim )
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

      Variable tempVar = new Variable( VAR_RH, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field DewPoint
   * @param ds  The data set to load the new field into.
   * @param numHours The number of hours to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldDewPoint( DataSet ds, int numHours, Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//
    /** If it doesn't exist, add it, if it does do nothing (not an error) */
    if( ds.findVariable( VAR_DEWPOINT ) == null )
    {
      String tempUnits = DEWPOINT_UNITS;

      double [][][][] allData  = (double[][][][])edu.ucar.rap.util.unit.DerivedFields.calcDewPoint(  temperatureArrayList, rhArrayList );
      Variable tempVar = new Variable( VAR_DEWPOINT, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field Dewpoint depression by retrieving temperature
   * and dewpoint from the dataset and subtracting.
   * @param ds  The data set to load the new field into.
   * @param numHours The number of hours to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldDewPointDepression( DataSet ds, int numHours, Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//
    /** If it doesn't exist, add it, if it does do nothing (not an error) */
    if( ds.findVariable( VAR_DEWPOINTD ) == null )
    {

      String tempUnits = DEWPOINTD_UNITS;
      double [][][][] allData;
      double[][][][] temperature = (double[][][][])(( Variable )ds.findVariable( VAR_TEMPERATURE )).getData();
      double[][][][] dewpoint    = (double[][][][])(( Variable )ds.findVariable( VAR_DEWPOINT )).getData();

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

      Variable tempVar = new Variable( VAR_DEWPOINTD, fourDim, allData );

      tempVar.setUnits( tempUnits );
      ds.addVariable( tempVar );
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field Geopotential Height by retrieving temperature
   * pstar, sigma and terrain and calculating it.
   * @param ds  The data set to load the new field into.
   * @param numHours The number of hours to create.
   * @param threeDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldGeopotentialHeight( DataSet ds, int numHours, Dimension[] fourDim )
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
      Variable tempVar = new Variable( VAR_GEOP, fourDim, allData );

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
    if( fields.contains( VAR_RH ) )
    {
      if( !fields.contains( VAR_TEMPERATURE ) )
      {
        fields.addField( 0, VAR_TEMPERATURE);
      }
      if( !fields.contains( VAR_PRESSURE ) )
      {
        fields.addField( 0, VAR_PRESSURE );
      }
      if( !fields.contains( VAR_Q ) )
      {
        fields.addField( 0, VAR_Q );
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
      Msg m, resp;
      String filename;
      CalendarWrapper minTime = new CalendarWrapper( 2003, 8, 18, 0 ,0 ,0 );
      CalendarWrapper maxTime = new CalendarWrapper( 2003, 8, 18, 23, 0, 0 );
      Constraints constraints = new Constraints();
      MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
      constraints.addConstraint( mm );
      Fields fields = new Fields();
      fields.addField( "P" );
      fields.addField( "T" );
      fields.addField( "Q" );
      fields.addField( "RH" );
//      fields.addField( "DEWPOINT" );
//      fields.addField( "DEWPOINTD" );
      fields.addField( "U" );
      fields.addField( "V" );
//      fields.addField( VAR_GEOP );
//      fields.addField( "T2" );
//      fields.addField( "U10" );
//      fields.addField( "V10" );

      DataSetDecorators decorators = new DataSetDecorators();
      //decorators.addHeightInterpolate( 300 );
      decorators.addPressureInterpolate( 25 );
      decorators.finalizeDecorator();

      CQTMM5Retriever myRetriever = new CQTMM5Retriever();

      DataSet ds;
      for( int i = 0; i < 1; i++ )
      {
        m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );

        m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_CQT_MM5 );
        m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
        m.put( FIDOMsgConst.KEY_DATA_FIELDS, fields );
        m.put( FIDOMsgConst.KEY_DECORATOR, decorators );
        m.put( FIDOMsgConst.KEY_DIR_NAME, "/raid/climo/" );

        resp = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
        myRetriever.retrieve( m,resp );
        ds = (DataSet)resp.get(FIDOMsgConst.KEY_DATA);
        DataSetDecorator.decorateDataSet( ds, decorators.getDecorators(), resp );

        filename = minTime.toString()+".nc";
//        edu.ucar.rap.fido.output.NetCDFWriter writer = new edu.ucar.rap.fido.output.NetCDFWriter();
//        writer.writeFile( filename, ds );
        TwoDSlabWriter writer = new edu.ucar.rap.fido.output.TwoDSlabWriter();
        writer.writeFile( filename, ds );

        minTime.add( Calendar.DAY_OF_MONTH, 1 );
        maxTime.add( Calendar.DAY_OF_MONTH, 1 );
        constraints = new Constraints();
        mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
        constraints.addConstraint( mm );
        ds = null;
        System.gc();
      }

    }
    catch( Throwable t )
    {
      Log.error("Error: in main"+t, t );
    }
  }

}


