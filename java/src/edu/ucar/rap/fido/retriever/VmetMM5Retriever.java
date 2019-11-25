// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:24 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.data.constraint.IConstraintTypeConst;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.decorator.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.msg.*;

import java.lang.reflect.*;
import java.io.*;
import java.util.*;


/**
 * Title:
 * Description:  Reads MM5 output in Rong Shang Sheu's format and
 *               loads it into a DataSet.
 * Company:
 * @author       Hank Fisher + Troy Sandblom
 * @version 1.0
 */

public class VmetMM5Retriever extends FileRetriever implements IDataConst
{
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_VMET_MM5;
  private static final String DEFAULT_DOMAIN = "d3";
  private static final String DEFAULT_RUN_TYPE = "final";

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
  private String fddatypeString;
  private String domainString;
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

  ArrayList temperatureArrayList = new ArrayList();
  ArrayList pressureArrayList    = new ArrayList();
  ArrayList mixingratioArrayList = new ArrayList();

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
  //**** Default if nothing is given ****//
  private String[] fileNameArray = {"P","T","U10","V10" };

  public VmetMM5Retriever()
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
    Class constClass    = VmetMM5Retriever.class;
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
      String dirString = getDirectory( constraints );

      if( dirString == null )
      {
        dirString = (String)response.get( FIDOMsgConst.KEY_DIR_NAME );
      }
      if( dirString == null )
      {
        response.error( "No directory parameter found ", null );
        return;
      }
      DataConstraint domainConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_DOMAIN );
      if (domainConstraint != null)
      {
        domainString = (String)((ValueConstraint)domainConstraint).getValue();
      }
      else
      {
        domainString = DEFAULT_DOMAIN;
      }
      DataConstraint fddatypeConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_FDDATYPE );
      if( fddatypeConstraint != null )
      {
        fddatypeString = (String)((ValueConstraint)fddatypeConstraint).getValue();
      }
      else
      {
        fddatypeString = DEFAULT_RUN_TYPE;
      }

      //**** load values into the lat and lon variables ****//
      readConfigFile( dirString, dimY, dimX, ds, response );

      if( minTimestamp == null || maxTimestamp == null )
      {
        response.warning( "VmetMM5Retriever.retrieve() - Message has no timestamp constraint.", null );
      }

      long minTime = minTimestamp.getTime();
      long maxTime = maxTimestamp.getTime();

      //**** Add all of our known dimensions to the DataSet ****//
      ds.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_VMET_MM5 );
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
        calendarIndex = new CalendarWrapper( minTimestamp );

        //**** If multiple days are requested, loop through them ****//
        while( calendarIndex.getTime() <= maxTimestamp.getTime() )
        {
          String dirName = createDirName( dirString, calendarIndex.getYear(), calendarIndex.getMonth(), calendarIndex.getDay() );
          File file = createFileName( dirName, fileNameArray[i]);

          if( nonDerivedFields.contains( fileNameArray[i] ) )
          {
            readData( file, data, hours, i, minTimestamp, maxTimestamp, calendarIndex, fileNameArray[i], response );
          }
          calendarIndex.add( Calendar.DAY_OF_MONTH, 1);
          calendarIndex.set( Calendar.HOUR_OF_DAY, 0);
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
          edu.ucar.rap.fido.data.Variable timeVar =
              new edu.ucar.rap.fido.data.Variable( FILE_TIMESTAMP, dimTime, time);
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
        }

        //**** Create and add our 3 and 4 dimensional data ****//
        tempInfo = (FieldInfo)fileNameHash.get( fileNameArray[i] );
        boolean logFlag = false;

        //**** Save some of the data for the derived fields ****//
        if( fileNameArray[i].equals( "T" ) )
        {
          logFlag = true;
          temperatureArrayList = (ArrayList)data.clone();
        }
        if( fileNameArray[i].equals( "P" ) ) pressureArrayList    = (ArrayList)data.clone();
        if( fileNameArray[i].equals( "Q" ) ) mixingratioArrayList = (ArrayList)data.clone();

        //**** RH is the only derived field so far ****//
        if( fileNameArray[i].equals( "RH" ) )
        {
          addDerivedFieldRH( ds, numHours, fourDim );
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
      response.error( "Out of Memory " , ome );
      response.put( FIDOMsgConst.KEY_DATA, new DataSet() );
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

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   *  Takes a file which specifies an MM5 output file in Vmet format and
   *  reads the data.
   *  The data is returned via a ArrayList with other global parameters being set
   *  after the data is read.
   *  @param dataArrayList holds "hours" number of elements which are arrays of doubles.
   *  @param hours is the number of hours requested and available in the file.
   *  @param Calendars min, max and index specifiy the times requested and being read.
   *  @param field is used for setting the number of levels.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void readData(File file, ArrayList dataArrayList, ArrayList hours, int varIndex, CalendarWrapper min,
                       CalendarWrapper max, CalendarWrapper index, String field,
                       Msg response )
  {
    int numLevels = 0;
    try
    {
      FileInputStream fis = new FileInputStream( file );
      //**** 4k block size used ****//
      BufferedInputStream bis = new BufferedInputStream(fis, 4096);
      DataInputStream dis = new DataInputStream( bis );

      //------  Read the header and get information   ---------//
      int rows;
      int cols;
      int levels;
      int scaleFactor;
      double scale;
      int interval = 1;  //will grab every "interval" hours i.e. every hour or every 6 hours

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
      if (index.getDay() == min.getDay() )
      {
        startHour = index.getHour();
      }
      else
      {
        startHour = 0;
      }
      if( index.getDay() == max.getDay() )
      {
        stopHour = max.getHour();
      }
      else
      {
        stopHour = 24;
      }
      double[][][] data = null;
      int hour = 0;
      int i = 0,j = 0,k = 0;
      int dataHour;

      //**** Right now the file reading is fixed at 24 hours ****//
      while( hour < 24 )
      {
        readPadding(dis);
        dataHour = swap(dis.readShort() );
        if( varIndex == 0 && dataHour >= 0 && dataHour < 24 && hour >= startHour && hour <= stopHour )
        {
          CalendarWrapper cw = new CalendarWrapper( index.getTime() );
          //**** set a temporary Calender with the hour of the data ****//
          //**** and the minutes and seconds set to 0               ****//
          cw.set(Calendar.HOUR_OF_DAY, dataHour );
          cw.set(Calendar.MINUTE, 0 );
          cw.set(Calendar.SECOND, 0 );
          Long l = new Long( cw.getTime() );
          if( hour%interval == 0 )
            hours.add( l );
        }

        data = new double[numLevels][rows][cols];
        for( i = 0; i < numLevels; i++ )
        {
          for( j = 0; j < cols; j++ )
          {
            for( k = 0; k < rows; k++ )
            {
              double blah = swap(dis.readShort() ) * scale;
              data[i][k][j] = blah;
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

        if( hour >= startHour && hour <= stopHour && hour%interval == 0)
        {
          dataArrayList.add( data );
        }
        readPadding(dis);
        hour++;
      }
    }
    catch( EOFException eof )
    {
      // Less than 24 hours is not an error
      Log.debug( "Either less than 24 hours in file or error "+file.toString()+" levels "+numLevels );
      return;
    }
    catch( FileNotFoundException e )
    {
      Log.debug( "File missing "+file.toString() );
      return;
    }
    catch( IOException ioe )
    {
      response.error( "Can't read from file "+file.toString()+" number of levels expect "+numLevels+" num levels in config file "+sigmadata.length, ioe );
      Log.error( "Can't read from file ", ioe);
      return;
    }
    catch( Throwable t )
    {
      response.error( "Something else broken ", t );
      return;
    }
    return;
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

    return dirString+"/"+fddatypeString+"/"+domainString+"/"+year+"/"+monthString+""+dayString;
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
                              Msg response  )
  {
    try
    {
      File latFile = new File( dirString+"/config/"+domainString+"/LATCRS" );
      File lonFile = new File( dirString+"/config/"+domainString+"/LONCRS" );
      File sigmaFile = new File( dirString+"/config/"+domainString+"/SIGMAH" );
      File pstarFile = new File( dirString+"/config/"+domainString+"/PSTAR" );
      File terrainFile = new File( dirString+"/config/"+domainString+"/TERRAIN" );
      File mapfacFile = new File( dirString+"/config/"+domainString+"/MAPFACCR" );
      File landuseFile = new File( dirString+"/config/"+domainString+"/LANDUSE" );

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
      sigmadata  = new double[ levels ];
      for( j = 0; j < cols; j++ )
      {
        for( k = 0; k < rows; k++ )
        {
          latdata[k][j] = fswap( latdis.readInt() );
          londata[k][j] = fswap( londis.readInt() );
          pstardata[k][j] = fswap( pstardis.readInt() );
          terraindata[k][j] = fswap( terraindis.readInt() );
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


      latfis.close();
      lonfis.close();
      sigmafis.close();
      pstarfis.close();
      terrainfis.close();

    }
    catch( Throwable t )
    {
      response.error( "Error reading config files ", t );
      return;
    }

  }

  public void addDerivedFieldRH( DataSet ds, int numHours, edu.ucar.rap.fido.data.Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//

    String tempUnits = RH_UNITS;
    double [][][][] allData      = new double[ numHours ][][][];
    for( int j = 0; j < numHours; j++ )
    {
      double [][][] tempHourData = (double [][][])temperatureArrayList.get( j );
      double [][][] pressHourData = (double [][][])pressureArrayList.get( j );
      double [][][] mixingHourData = (double [][][])mixingratioArrayList.get( j );

      allData[ j ] = (double[][][])edu.ucar.rap.util.unit.DerivedFields.calcRelativeHumidity(  pressHourData,
                                                                           tempHourData, mixingHourData );
    }

    edu.ucar.rap.fido.data.Variable tempVar = new edu.ucar.rap.fido.data.Variable( "RH", fourDim, allData );

    tempVar.setUnits( tempUnits );
    ds.addVariable( tempVar );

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
      Msg m, resp;
      String filename;
      CalendarWrapper minTime = new CalendarWrapper( 2003, 03, 12, 0 ,10 ,0 );
      CalendarWrapper maxTime = new CalendarWrapper( 2003, 03, 12, 2, 10, 0 );
      Constraints constraints = new Constraints();
      MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
      constraints.addConstraint( mm );
      ValueConstraint domainConstraint = new ValueConstraint( ConstraintType.DOMAIN, "d4" );
      ValueConstraint fddatypeConstraint = new ValueConstraint( ConstraintType.FDDATYPE, "final" );
      Fields fields = new Fields();
      fields.addField( "P" );
      fields.addField( "T" );
//      fields.addField( "Q" );
//      fields.addField( "RH" );
//      fields.addField( "DEWPOINT" );
//      fields.addField( "DEWPOINTD" );
//      fields.addField( "U" );
//      fields.addField( "V" );
//      fields.addField( VAR_GEOP );
//      fields.addField( "T2" );
//      fields.addField( "U10" );
//      fields.addField( "V10" );
      constraints.addConstraint( domainConstraint );
      constraints.addConstraint( fddatypeConstraint );

      DataSetDecorators decorators = new DataSetDecorators();
      //decorators.addHeightInterpolate( 300 );
      decorators.addPressureInterpolate( 25 );
      decorators.finalizeDecorator();

      RongMM5Retriever myRetriever = new RongMM5Retriever();

      DataSet ds;
      for( int i = 0; i < 1; i++ )
      {
        m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );

        m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_RONG_MM5 );
        m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
        m.put( FIDOMsgConst.KEY_DATA_FIELDS, fields );
        m.put( FIDOMsgConst.KEY_DECORATOR, decorators );
        m.put( FIDOMsgConst.KEY_DIR_NAME, "/raid/mm5/rtfdda/" );

        resp = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
        myRetriever.retrieve( m,resp );
        ds = (DataSet)resp.get(FIDOMsgConst.KEY_DATA);
        DataSetDecorator.decorateDataSet( ds, decorators.getDecorators(), resp );

        filename = minTime.toString()+".nc";
        edu.ucar.rap.fido.output.NetCDFWriter writer = new edu.ucar.rap.fido.output.NetCDFWriter();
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
      Log.error("Error: in main"+t, t );
    }
  }

}


