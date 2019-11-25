// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.io.LittleEndianDataInputStream;
import java.io.*;
import java.util.*;

public class ScipuffDosageRetriever extends FileRetriever implements ILatestAvailableDataRetriever
{

    private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_SCIPUFF_DOSAGE;

    private static final String FILE_TEXT = "dmean";//ADD: make configurable

    /**
     * Create a new ScipuffDosageRetriever instance.
     */
    public ScipuffDosageRetriever() {
        super( FIDO_DATATYPE );
        setFilenameFilter( new FidoFilenameFilter( FILE_TEXT ) );
    }

//protected String [] getFileList( String dir ) {
// //override to avoid message handler proxy
//    List list = edu.ucar.rap.vmet.data.FileData.getDirList( dir );
//    String[] ss = new String[ list.size() ];
//    ss = (String[]) list.toArray( ss );
//    return ss;
//}

    /**
     *  Get the requested SCIPUFF data from a file, and
     *  put it in the response.
     */
    public void retrieve( Msg request, Msg response )
    {
        Constraints constraints = Constraints.getMsgConstraints( request );

        try {
            DataSet ds = makeDataSet( constraints );
            response.put( FIDOMsgConst.KEY_DATA, ds );
            response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
        }
        catch( Throwable t ) {
            response.error( "ScipuffDosageRetriever.retrieve()", t );
        }
    }

    public DataSet makeDataSet( Constraints constraints ) throws Throwable {

        List files = getFileList( constraints );
        int numFiles = files.size();

        //populate array of times from file names
        //ADD: refactor to FileRetriever method?
        int ntim = numFiles; //assume one file per time sample
        long [] tims = new long[ ntim ];
        for ( int i=0; i<ntim; i++ ) {
            File file = (File) files.get(i);
            String s = file.getName();
            CalendarWrapper cw = parseTimestamp( s );
            if ( cw == null ) {
                tims[i] = 0;
                Log.warning( "File Name has invalid timestamp: "+s, null );
            }
            else {
                tims[i] = cw.getTime();
            }
        }


        //get lat/lon coords from files
        //assume same for each file
        FileInputStream fis = new FileInputStream( (File) files.get(0) );
        BufferedInputStream bis = new BufferedInputStream( fis );
        LittleEndianDataInputStream dis = new LittleEndianDataInputStream( bis );

        int ndim = dis.readInt();
        int nlon = dis.readInt();
        float[] lons = new float[nlon];
        for ( int i=0; i<nlon; i++ ) lons[i] = dis.readFloat();
        int nlat = dis.readInt();
        float[] lats = new float[nlat];
        for ( int i=0; i<nlat; i++ ) lats[i] = dis.readFloat();

        // read data values
        float[][][] data = new float[ntim][nlat][nlon];
        for ( int itim=0; itim<ntim; itim++ ) {
            if ( itim != 0 ) {
                //open file, skip header, already done for first file
                fis = new FileInputStream( (File) files.get(itim) );
                bis = new BufferedInputStream( fis );
                dis = new LittleEndianDataInputStream( bis );
                int skip = ( nlon + nlat + 3 ) * 4;
                dis.skipBytes( skip );
            }
            for ( int ilat=0; ilat<nlat; ilat++ ) {
                for ( int ilon=0; ilon<nlon; ilon++ ) {
                    data[itim][ilat][ilon] = dis.readFloat();
                }
            }
        }


        //  Set up the data set.
        DataSet ds = new DataSet();
        ds.setDataType( FIDO_DATATYPE );
        Dimension dimTime = new Dimension( DIM_TIME, ntim );
        Dimension dimLat = new Dimension( DIM_LAT, nlat );
        Dimension dimLon = new Dimension( DIM_LON, nlon );
        edu.ucar.rap.fido.data.Dimension [] d1 = { dimTime };
        edu.ucar.rap.fido.data.Dimension [] d2 = { dimLat };
        edu.ucar.rap.fido.data.Dimension [] d3 = { dimLon };
        edu.ucar.rap.fido.data.Dimension [] d4 = { dimTime, dimLat, dimLon };

        ds.addDimension( dimTime );
        ds.addDimension( dimLat );
        ds.addDimension( dimLon );

        // create variables
        Variable timeVar = new Variable( VAR_TIMESTAMP, d1, tims );
        ds.addVariable( timeVar );
        Variable latVar = new edu.ucar.rap.fido.data.Variable( VAR_LATITUDE, d2, lats );
        ds.addVariable( latVar );
        Variable lonVar = new edu.ucar.rap.fido.data.Variable( VAR_LONGITUDE, d3, lons );
        ds.addVariable( lonVar );
        Variable var = new Variable( FIDO_DATATYPE, d4, data );
        ds.addVariable( var );

        return ds;
    }


    /**
     *  Get the range of available data for the request and put it in
     *  the response.
     */
    public void queryAvailable( Msg request, Msg response )
    {
      Constraints constraints = getConstraints( request, response );
      DataSet ds = getAvailableData( constraints, response );
      if( ds != null )
      {
        response.put( FIDOMsgConst.KEY_VALIDTIMES, ds );
      }
    }

    /**
     *  Get a list of the valid times for data matching the constraints.
     *
     * @param constraints
     * @param response
     * @return
     */
    protected DataSet getAvailableData( Constraints constraints, Msg response ) {

        DataSet ds = null;

        try {

            List files = getFileList( constraints );
            int numFiles = files.size();

            //populate array of times from file names
            //ADD: refactor to FileRetriever method?
            int ntim = numFiles; //assume one file per time sample
            long [] tims = new long[ ntim ];
            for ( int i=0; i<ntim; i++ ) {
                File file = (File) files.get(i);
                String s = file.getName();
                CalendarWrapper cw = parseTimestamp( s );
                if ( cw == null ) {
                    tims[i] = 0;
                    Log.warning( "File Name has invalid timestamp: "+s, null );
                }
                else {
                    tims[i] = cw.getTime();
                }
            }

            ds = new DataSet( getFIDODataType() );
            Dimension index = new Dimension( IDataConst.DIM_INDEX, ntim );//ADD: use DIM_TIME?
            Dimension[] dims = { index };
            ds.addDimension( index );
            Variable var = new Variable( VAR_TIMESTAMP, dims, tims );
            ds.addVariable( var );

            response.put( FIDOMsgConst.KEY_DATA, ds );
            response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
        }
        catch( Throwable t ) {
            response.warning( "Couldn't query available date range.", t );
            ds = null;
        }

        return ds;
    }


    public void getLatestAvailableData( Msg request, Msg response )
    {
      DataSet ds = null;

      try {

          Constraints constraints = Constraints.getMsgConstraints( request );
          CalendarWrapper cw = getLatestTimestamp( constraints );

          //
          //  Now that we have the desired time, just replace the datetime constraint
          //  with a value constraint, and call the existing retrieve method.
          //
          DataConstraint constraint = constraints.getConstraint( MinMaxConstraint.class, ConstraintType.DATETIME );
          if( constraint == null )
          {
              constraint = constraints.getConstraint( AgeConstraint.class, ConstraintType.DATETIME );
          }
          if( constraint != null )
          {
              constraints.removeConstraint( constraint );
          }

          ValueConstraint newConstraint = new ValueConstraint( ConstraintType.DATETIME, cw );
          constraints.addConstraint( newConstraint );
          retrieve( request, response );
      }
      catch( Throwable t )
      {
          response.error( "Could not retrieve latest available data.", t );
      }

  }
}


