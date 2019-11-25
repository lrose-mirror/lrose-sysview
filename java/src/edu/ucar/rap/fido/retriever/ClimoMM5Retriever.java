// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.data.constraint.IConstraintTypeConst;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.decorator.*;
import edu.ucar.rap.fido.retriever.IClimoMM5Const;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.util.io.LittleEndianDataInputStream;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.msg.*;

import java.lang.reflect.*;
import java.io.*;
import java.util.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

public class ClimoMM5Retriever extends FileRetriever implements IDataConst, IClimoMM5Const
{
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_CLIMO_MM5;
  private static final String DEFAULT_DOMAIN = "d3";
  private static final String UNITS          = "units";

  public Hashtable fileNameHash = new Hashtable();
  public Hashtable fieldNameHash = new Hashtable();
  /** Sigma level data */
  public double sigmadata[];
  /** Pstar data saved seperately for derived fields */
  public double pstardata[][];
  /** Domain specifier d1-4 */
  private String domainString;
  /** Type of run data either monthly or daily */
  private String climotypeString;
  /** Flag for the existence of a 3D field */
  private boolean threeDFieldExists = false;
  /** Path separator */
  private String slash;
  DataSet ds = new DataSet();

  Dimension dimHalfLevel;
  Dimension dimFullLevel;
  Variable  latVar;
  Variable  lonVar;
  Variable  latVar2;
  Variable  lonVar2;
  Variable  halfLevelVar;
  Variable  fullLevelVar;
  Variable  sigmaVar;
  Variable  pstarVar;
  Variable  terrainVar;

  Vector temperatureVector = new Vector();
  Vector pressureVector    = new Vector();
  Vector mixingratioVector = new Vector();

  int numHours;

  //**** Internal class for storing Field information ****//
  class FieldInfo
  {
    public String units;
    public edu.ucar.rap.fido.data.Dimension[] dimArray;
    public FieldInfo(edu.ucar.rap.fido.data.Dimension[] dim, String units )
    {
      this.units = units;
      dimArray = dim;
    }
  }

  private boolean swapFlag = true;
  private boolean levelsAll = true;
  private String[] fileNameArray = {"P","T","U10","V10" };

  public ClimoMM5Retriever()
  {
    super( FIDO_DATATYPE );
    slash = System.getProperty( "file.separator" );
  }

  public void retrieve( Msg request, Msg response )
  {

    /* setup default dimensions and hashtable to hold them */
    dimHalfLevel            = new Dimension( DIM_HALFLEVEL );
    dimFullLevel            = new Dimension( DIM_FULLLEVEL );
    Dimension   dimTime     = new Dimension( DIM_TIME );
    Dimension   dimY        = new Dimension( DIM_LAT );
    Dimension   dimX        = new edu.ucar.rap.fido.data.Dimension( DIM_LON );
    Dimension[] threeDim    = new Dimension[] { dimTime, dimY, dimX };
    Dimension[] halfFourDim = new Dimension[] { dimTime, dimHalfLevel, dimY, dimX };
    Dimension[] fullFourDim = new Dimension[] { dimTime, dimFullLevel, dimY, dimX };

    String      fieldName;
    FieldInfo   tempInfo;
    Field       dimensionField;
    Field       unitsField;
    Field       realNameField;
    String      dimensionTypeFieldName;
    String      unitsFieldName;
    String      realNameFieldName;
    int         dimensionValue;
    String      units;
    String      name;
    String      realName;
    Dimension[] currentDimension = null;

    /* Use reflection to load all attributes from declared fields into */
    /* the hashtable to be used later to create DataSet Variables */


    /* Grab the modifier fields from IClimoMM5Const */
    Field[] climoMM5ConstFields = IClimoMM5Const.class.getDeclaredFields();
    Vector  modifierVector      = new Vector();
    for( int i = 0; i < climoMM5ConstFields.length; i++ )
    {
      fieldName = climoMM5ConstFields[i].getName();
      if( fieldName.indexOf( "MODIFIER" ) != -1 )
      {
        try
        {
          String modifierString = (String) climoMM5ConstFields[i].get( IClimoMM5Const.class );
          modifierVector.add( modifierString );
        }
        catch( Throwable t )
        {
          response.error( "Couldn't grab modifier fields from IClimoMM5Const", t );
        }
      }
    }

    /* Grab the data descriptor fields from IDataConst */
    Class   dataConstClass  = IDataConst.class;
    Field[] dataConstFields = dataConstClass.getDeclaredFields();
    for( int i = 0; i < dataConstFields.length; i++)
    {
      fieldName = dataConstFields[ i ].getName();
      if( fieldName.indexOf( "FILENAME" ) != -1 )
      {
        try
        {
          name                   = (String) dataConstFields[ i ].get( dataConstClass );
          realNameFieldName      = "LONG_NAME_" + fieldName.substring( 0, fieldName.indexOf( "FILENAME" ) - 1 );
          realNameField          = dataConstClass.getDeclaredField( realNameFieldName );
          realName               = (String) realNameField.get( dataConstClass );

          fieldNameHash.put( realName, name );

          dimensionTypeFieldName = fieldName.substring( 0, fieldName.indexOf( "FILENAME" ) ) + "TYPE";
          dimensionField         = IClimoMM5Const.class.getDeclaredField( dimensionTypeFieldName );
          dimensionValue         = (int)dimensionField.getInt( IClimoMM5Const.class );
          switch (dimensionValue)
          {
            case 3: currentDimension = threeDim; break;
            case 4: currentDimension = halfFourDim; break;
            case 5: currentDimension = fullFourDim; break;
          }

          unitsFieldName = fieldName.substring( 0,fieldName.indexOf( "FILENAME" ) ) + "UNITS";
          unitsField     = IClimoMM5Const.class.getDeclaredField( unitsFieldName );
          units          = (String) unitsField.get( IClimoMM5Const.class );
          for( int j = 0; j < modifierVector.size(); j++ )
          {
            String tempName = name + (String) modifierVector.get( j );
            tempInfo = new FieldInfo( currentDimension, units );
            fileNameHash.put( tempName, tempInfo );
          }
        }
        catch( Throwable t )
        {
          response.warning("Couldn't reflect well ", t);
        }
      }
    }
    /* End hashtable and default dimension creation */


    /* Read in the constraints and message information */
    Constraints       constraints = Constraints.getMsgConstraints( request );
    Fields            fields      = (Fields) request.get( FIDOMsgConst.KEY_DATA_FIELDS );
    DataSetDecorators decorators  = (DataSetDecorators) request.get( FIDOMsgConst.KEY_DECORATOR );


   //**** This realy, really doesn't work, we are unable to interpolate climo ****//
   //**** data onto pressure levels at this time because we have not made the ****//
   //**** decision as to which pressure we should be using for the interpolation ****//
// THIS DOES NOT WORK.  IF IT *REALLY* NEEDS TO HAVE PRESSURE IN THIS CASE
// IT NEEDS TO ADD "P_modifier" INSTEAD OF "P"  IT ALSO NEEDS TO CHECK FIELDS
// FOR "P_modifier" INSTEAD OF "P"
//    if( decorators.hasA( DataSetDecorator.DECORATOR_PRESSURE_INTERPOLATE ) && !fields.contains( VAR_PRESSURE ) )
//    {
//      fields.addField( 0, VAR_PRESSURE );
//    }
    if( fields != null )
    {
      checkFields( fields );
      fileNameArray = fields.getFieldArray();
    }
    else
    {
      ArrayList errorList = new ArrayList();
      errorList.add( new ErrorContainer( Severity.WARNING, (Throwable) null, "ClimoMM5Retriever: No fields were requested" ) );
      response.warning( "ClimoMM5Retriever: No fields were requested", null );
      response.put( FIDOMsgConst.KEY_ERROR, errorList );
      return;
    }

    CalendarWrapper minTimestamp = getMinTime( constraints );
    CalendarWrapper maxTimestamp = getMaxTime( constraints );
    String dirString = null;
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
      response.error( "ClimoMM5Retriever: No directory found ", null );
      //This is kind of a kludge, but basically, we have encountered a pretty severe
      //error, so we do not want any decoration that going to give misleading errors.
      //In the future, maybe we want to write a request.severeError that would remove the
      //the decorator from the request. - JCC 2003-08-11
      request.remove(FIDOMsgConst.KEY_DECORATOR);
      return;
    }

    if( ! new File(dirString).exists() )
    {
      response.error( "ClimoMM5Retriever: Directory not found: " + dirString , null );
      //This is kind of a kludge, but basically, we have encountered a pretty severe
      //error, so we do not want any decoration that going to give misleading errors.
      //In the future, maybe we want to write a request.severeError that would remove the
      //the decorator from the request. - JCC 2003-08-11
      request.remove(FIDOMsgConst.KEY_DECORATOR);
      return;
    }

    DataConstraint domainConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_DOMAIN );
    if (domainConstraint != null)
    {
      domainString = (String)((ValueConstraint)domainConstraint).getValue();
    }
    else
    {
      domainString = (String)request.get( FIDOMsgConst.KEY_DOMAIN );
    }
    if( domainString == null )
    {
      domainString = DEFAULT_DOMAIN;
    }

    DataConstraint fddatypeConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_FDDATYPE );
    if( fddatypeConstraint != null )
    {
      climotypeString = (String)((ValueConstraint)fddatypeConstraint).getValue();
    }
    else
    {
      climotypeString = (String)request.get( KEY_CLIMO_TYPE );
    }
    //**** If climotypeString still does not have a value then return a warning ****//
    if( climotypeString == null )
    {
      response.warning( "Please request monthly or daily climatology data", null );
      return;
    }
    /* End constraint reading */

    /* load values into the lat and lon variables */
    readConfigFile( dirString, dimY, dimX, ds, response );

    if( minTimestamp == null || maxTimestamp == null )
    {
      response.warning( "RongMM5Retriever.retrieve() - Message has no timestamp constraint.", null );
      return;
    }

    long minTime = minTimestamp.getTime();
    long maxTime = maxTimestamp.getTime();

    //**** Add all of our known dimensions to the DataSet ****//
    ds.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_CLIMO_MM5 );
    ds.addDimension( dimTime );
    ds.addDimension( dimHalfLevel );
    ds.addDimension( dimFullLevel );
    ds.addDimension( dimY );
    ds.addDimension( dimX );

    CalendarWrapper calendarIndex;
    Vector hours = new Vector();
    Vector data = null;

    //**** Loop through all of the desired fields and read the data ****//
    for( int i = 0; i < fileNameArray.length; i++ )
    {
      data = new Vector();
      calendarIndex = new CalendarWrapper( minTimestamp );

      //**** If multiple days are requested, loop through them ****//
      while( calendarIndex.getTime() <= maxTimestamp.getTime() )
      {
        String dirName = createDirName( dirString, calendarIndex.getMonth(), calendarIndex.getDay() );
        File file = createFileName( dirName, fileNameArray[i]);
        System.out.println( "File name is "+file.getAbsolutePath()+""+file.getName() );

        //**** Read the data from the file and between the times ****//
        readData( file, data, hours, i, minTimestamp, maxTimestamp, calendarIndex, fileNameArray[i], response );
        calendarIndex.add( Calendar.DAY_OF_MONTH, 1);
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
          time[j] = l.longValue()/60;
        }
        edu.ucar.rap.fido.data.Variable timeVar =
            new edu.ucar.rap.fido.data.Variable( VAR_TIME, dimTime, time);
        timeVar.setAttribute( new Attribute( UNITS,"minutes since 1970-1-1 00:00:0.0 " ) );
        ds.addVariable( timeVar );
        ds.addVariable( latVar );
        ds.addVariable( lonVar );
        ds.addVariable( latVar2 );
        ds.addVariable( lonVar2 );
        ds.addVariable( sigmaVar );
        ds.addVariable( pstarVar );
        ds.addVariable( terrainVar );
      }

      //**** Create and add our 3 and 4 dimensional data ****//
      tempInfo = (FieldInfo)fileNameHash.get( fileNameArray[i] );
      boolean logFlag = false;

      //**** Save some of the data for the derived fields ****//
      if( fileNameArray[i].equals( VAR_TEMPERATURE ) )
      {
        logFlag = true;
        temperatureVector = (Vector)data.clone();
      }
      if( fileNameArray[i].equals( VAR_PRESSURE ) ) pressureVector    = (Vector)data.clone();
      if( fileNameArray[i].equals( VAR_Q ) )        mixingratioVector = (Vector)data.clone();

      //**** RH is the only derived field so far ****//
      if( fileNameArray[i].equals( VAR_RH ) )
      {
        addDerivedFieldRH( ds, numHours, halfFourDim );
      }
      else
      {
        String tempUnits = tempInfo.units;
        edu.ucar.rap.fido.data.Dimension[] tempDimension = tempInfo.dimArray;

        //**** 3 and 4 dimensional arrays to hold the data ****//
        double [][][][] allData      = new double[ numHours ][][][];
        double [][][]   allDataThree = new double[ numHours ][][];
        boolean threeDimFlag = false;

        for( int j = 0; j < numHours; j++ )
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
        Double missingValue = new Double( IDataConst.MISSING_DOUBLE );
        tempVar.setAttribute( new Attribute( "missing_value", missingValue ) );
        ds.addVariable( tempVar );
      }
    }

    //**** If there is only 2D data then remove all level/3D information ****//
    if( !threeDFieldExists )
    {
      ds.deleteDimension( dimHalfLevel.getName() );
      ds.deleteDimension( dimFullLevel.getName() );
      ds.deleteVariable( sigmaVar.getName() );
    }
    response.put( FIDOMsgConst.KEY_DATA, ds );
    response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   *  Takes a file which specifies an MM5 output file in Rong format and
   *  reads the data.
   *  The data is returned via a Vector with other global parameters being set
   *  after the data is read.
   *  @param dataVector holds "hours" number of elements which are arrays of doubles.
   *  @param hours is the number of hours requested and available in the file.
   *  @param Calendars min, max and index specifiy the times requested and being read.
   *  @param field is used for setting the number of levels.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void readData(File file, Vector dataVector, Vector hours, int varIndex, CalendarWrapper min,
                       CalendarWrapper max, CalendarWrapper index, String field,
                       Msg response )
  {

    try
    {
      FileInputStream fis = new FileInputStream( file );
      LittleEndianDataInputStream dis = new LittleEndianDataInputStream( fis );

      //------  Read the header and get information   ---------//
      int rows;
      int cols;
      int levels;
      int numLevels;
      double scale;
      int interval = 1;  //will grab every "interval" hours i.e. every hour or every 6 hours

      //**** Fortran pads each write statement with 4 bytes on either end ****//
      readPadding( dis );
      rows = dis.readInt();
      cols = dis.readInt();
      numLevels = dis.readInt();
      readPadding( dis );
      scale = 1.0;
      if( numLevels > 1 )
      {
        setNumLevelVariable( numLevels, field );
        threeDFieldExists = true;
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
      //**** If it is a daily request, don't read past 23Z ****//
      if( climotypeString.equals("daily") )
      {
        hour = 23;
        stopHour = 23;
        startHour = 23;
      }

      //**** Right now the file reading is fixed at 24 hours ****//
      while( hour < 24 )
      {
        if( varIndex == 0 && hour >= 0 && hour < 24 && hour >= startHour && hour <= stopHour )
        {
          CalendarWrapper cw = new CalendarWrapper( index.getTime() );
          cw.set(Calendar.HOUR_OF_DAY, hour );
          Long l = new Long( cw.getTime() );
          if( hour%interval == 0 )
            hours.add( l );
        }

        data = new double[numLevels][rows][cols];

        readPadding(dis);
        for( i = 0; i < numLevels; i++ )
        {
          for( j = 0; j < cols; j++ )
          {
            for( k = 0; k < rows; k++ )
            {
              //**** Dates and counts are stored as ints, everything else as floats ****//
              if( file.toString().indexOf( "count" ) != -1 || file.toString().indexOf( "date" ) != -1 )
              {
                double tempDouble = dis.readFloat() * scale;
                data[i][k][j] = tempDouble;
              }
              else
              {
                double tempDouble = dis.readFloat() * scale;
                data[i][k][j] = tempDouble;
              }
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
          dataVector.add( data );
        }
        readPadding(dis);
        hour++;
      }
    }
    catch( FileNotFoundException e )
    {
      response.warning( "ClimoMM5Retriever:Couldn't find file "+file.toString(), e );
      return;
    }
    catch( Throwable t )
    {
      /* Log The Error here...*/
      response.error( "ClimoMM5Retriever:Something wrong with file "+file.toString(), t );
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
    dis.readInt();
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Strips off Fortran size descriptor bytes from a data input stream.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void readPadding( LittleEndianDataInputStream dis ) throws IOException
  {
    dis.readInt();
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
  public String createDirName( String dirString, int month, int day )
  {
    String dateString = null;
    if( climotypeString.equals( DAILY_TYPE ) )
    {
      String dayString = null;
      String monthString = null;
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
      dateString = monthString+dayString;
    }
    //**** Default to monthly if something else is given ****//
    else
    {
      climotypeString = MONTHLY_TYPE;
      if( month < 9 )
      {
        dateString = "0"+(month+1);
      }
      else
      {
        dateString = ""+(month+1);
      }
    }

    String baseDir = EnvironmentVariables.get( "ClimoMM5_BASE_DIRECTORY", "climatology" );
    return dirString+ slash + baseDir + slash +climotypeString+ slash +dateString;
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
      //**** Vertical Winds(W) are on different vertical levels ****//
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
      //**** Everything else are on half sigma levels ****//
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
      halfLevelVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_HALF_SIGMA ) );
      fullLevelVar = new edu.ucar.rap.fido.data.Variable( VAR_FULLLEVEL, dimFullLevel, fulldata );
      fullLevelVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_FULL_SIGMA ) );
      ds.addVariable( halfLevelVar );
      ds.addVariable( fullLevelVar );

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
      //**** List of all the config files we need info from ****//
      File latFile = new File( dirString+"/config/LATCRS" );
      File lonFile = new File( dirString+"/config/LONCRS" );
      File sigmaFile = new File( dirString+"/config/SIGMAH" );
      File pstarFile = new File( dirString+"/config/PSTAR" );
      File terrainFile = new File( dirString+"/config/TERRAIN" );
      File mapfacFile = new File( dirString+"/config/MAPFACCR" );
      File landuseFile = new File( dirString+"/config/LANDUSE" );

      FileInputStream latfis = new FileInputStream( latFile );
      LittleEndianDataInputStream latdis = new LittleEndianDataInputStream( latfis );
      FileInputStream lonfis = new FileInputStream( lonFile );
      LittleEndianDataInputStream londis = new LittleEndianDataInputStream( lonfis );
      FileInputStream sigmafis = new FileInputStream( sigmaFile );
      LittleEndianDataInputStream sigmadis = new LittleEndianDataInputStream( sigmafis );
      FileInputStream pstarfis = new FileInputStream( pstarFile );
      LittleEndianDataInputStream pstardis = new LittleEndianDataInputStream( pstarfis );
      FileInputStream terrainfis = new FileInputStream( terrainFile );
      LittleEndianDataInputStream terraindis = new LittleEndianDataInputStream( terrainfis );
      FileInputStream mapfacfis = new FileInputStream( mapfacFile );
      LittleEndianDataInputStream mapfacdis = new LittleEndianDataInputStream( mapfacfis );
      FileInputStream landusefis = new FileInputStream( landuseFile );
      LittleEndianDataInputStream landusedis = new LittleEndianDataInputStream( landusefis );

      //------  Read the header and get information   ---------//
      int rows;
      int cols;
      int levels;
      int i,j,k;
      int toss;  //dummy throw away variable
      //**** Fortran pads each write statement with 4 bytes on either end ****//
      //**** parameters should be the same for all so we keep one and toss****//
      //**** all the others.                                              ****//
      readPadding( terraindis );
      rows         = terraindis.readInt();
      cols         =  terraindis.readInt();
      levels       = terraindis.readInt();
      readPadding( terraindis );
      readPadding( sigmadis );
      levels       =   sigmadis.readInt();
      int rowstemp = sigmadis.readInt();
      int colstemp =  sigmadis.readInt();
      readPadding( sigmadis );
      System.out.println("rows "+rowstemp+" cols "+colstemp+" levels "+levels );
      for( int l=0; l < 5; l++ )
      {
        readPadding( pstardis );
        readPadding( latdis );
        readPadding( londis );
      }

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
          latdata[k][j] =  latdis.readFloat();
          londata[k][j] =  londis.readFloat();
          pstardata[k][j] =  pstardis.readFloat();
          terraindata[k][j] =  terraindis.readFloat() ;
          if( j == 0 )
          {
            latdata2[k] = latdata[k][0];
          }
        }
      }
      for( j = 0; j < levels; j++ )
      {
        sigmadata[j] = sigmadis.readFloat();
      }

      londata2 = londata[1];
      latdata2[0] = latdata2[1] - (latdata2[2] - latdata2[1]);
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
      latVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_NORTH ) );
      lonVar = new edu.ucar.rap.fido.data.Variable( VAR_LONGITUDE, twoDim, londata);
      lonVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_EAST ) );
      latVar2 = new edu.ucar.rap.fido.data.Variable( VAR_LAT, dimY, latdata2 );
      latVar2.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_NORTH ) );
      lonVar2 = new edu.ucar.rap.fido.data.Variable( VAR_LON, dimX, londata2);
      lonVar2.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_DEGREES_EAST ) );
      sigmaVar = new edu.ucar.rap.fido.data.Variable( VAR_LEVEL_SIGMA, dimHalfLevel, sigmadata );
      sigmaVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_HALF_SIGMA ) );
      pstarVar = new edu.ucar.rap.fido.data.Variable( VAR_PSTAR, twoDim, pstardata );
      pstarVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_PSTAR ) );
      terrainVar = new edu.ucar.rap.fido.data.Variable( VAR_ELEVATION, twoDim, terraindata );
      terrainVar.setAttribute( new Attribute( UNITS, ATTRIBUTE_UNITS_METERS ) );


      latfis.close();
      lonfis.close();
      sigmafis.close();
      pstarfis.close();
      terrainfis.close();

    }
    catch( Throwable t )
    {
      /* Log The Error here...*/
      response.error( "ClimoMM5Retriever:Error reading one of the config files: " + getFIDODataType(), t );
      return;
    }

  }
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * Create the derived field Relative Humidity
   * @param ds  The data set to load the new field into.
   * @param numHours The number of hours to create.
   * @param fourDim The dimension DIM to use.
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void addDerivedFieldRH( DataSet ds, int numHours, Dimension[] fourDim )
  {
    //**** Create and add our 3 and 4 dimensional data ****//

    String tempUnits = RH_UNITS;
    double [][][][] allData      = new double[ numHours ][][][];
    for( int j = 0; j < numHours; j++ )
    {
      double [][][] tempHourData = (double [][][])temperatureVector.get( j );
      double [][][] pressHourData = (double [][][])pressureVector.get( j );
      double [][][] mixingHourData = (double [][][])mixingratioVector.get( j );

      allData[ j ] = edu.ucar.rap.util.unit.DerivedFields.calcRelativeHumidity(  pressHourData, tempHourData, mixingHourData );

    }

    edu.ucar.rap.fido.data.Variable tempVar = new edu.ucar.rap.fido.data.Variable( VAR_RH, fourDim, allData );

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
    if( fields.contains( VAR_RH ) )
    {
      if( !fields.contains( VAR_TEMPERATURE ) )
      {
        fields.addField( 0, VAR_TEMPERATURE );
      }
      if( !fields.contains( VAR_PRESSURE ) )
      {
        fields.addField( 0, VAR_PRESSURE);
      }
      if( !fields.contains( VAR_Q ) )
      {
        fields.addField( 0, VAR_Q );
      }
    }
  }
  public static void main( String args[] )
  {
    try
    {
      Msg m, resp;
      String filename;
      CalendarWrapper minTime = new CalendarWrapper( 2004, 06, 01, 0 ,0 ,0 );
      CalendarWrapper maxTime = new CalendarWrapper( 2004, 06, 01, 23, 0, 0 );
      Constraints constraints = new Constraints();
      MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
      constraints.addConstraint( mm );
      Fields fields = new Fields();
      fields.addField( "T2_mean" );
      fields.addField( "U10_mean" );
      fields.addField( "V10_mean" );
      fields.addField( "T_mean" );
      fields.addField( "P_mean" );
      fields.addField( "Q_mean" );
      fields.addField( "U_mean" );
      fields.addField( "V_mean" );
      fields.addField( "PBL_mean" );

      DataSetDecorators decorators = new DataSetDecorators();
//      decorators.addHeightInterpolate( 300 );
      //decorators.finalizeDecorator();

      ClimoMM5Retriever myRetriever = new ClimoMM5Retriever();

      DataSet ds;
      edu.ucar.rap.fido.output.NetCDFWriter ncdfwriter;
      for( int i = 0; i < 1; i++ )
      {
        m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );

        m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_CLIMO_MM5 );
        m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
        m.put( FIDOMsgConst.KEY_DATA_FIELDS, fields );
        m.put( FIDOMsgConst.KEY_DECORATOR, decorators );
        m.put( FIDOMsgConst.KEY_DIR_NAME, "/atec-raid/climo" );
        m.put( KEY_CLIMO_TYPE, "monthly" );
        m.put( FIDOMsgConst.KEY_DOMAIN, "d3" );

        resp = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
        myRetriever.retrieve( m,resp );
        ds = (DataSet)resp.get(FIDOMsgConst.KEY_DATA);
//        DataSetDecorator.decorateDataSet( ds, decorators );


        ncdfwriter = new edu.ucar.rap.fido.output.NetCDFWriter();
        filename = minTime.toString()+".nc";
        ncdfwriter.writeFile( filename, ds );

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


