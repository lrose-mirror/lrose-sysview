// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;
import java.util.*;

public class GetSiteInfo
{
  public GetSiteInfo()
  {
  }

  public String getInfo( double nlat, double slat, double elon, double wlon )
  {
    StringBuffer buf = new StringBuffer();

    FIDOConnection connection = new FIDOConnection( "4dwx-fido-atec.rap.ucar.edu", 4556 );
    if( connection.connect() )
    {
      FIDORequest request = FIDORequestFactory.createGetMetaDataRequest( DataType.SURFACE );
      request.setBoundingBox( new LatLonBoundingBox( slat, nlat, wlon, elon ) );
      FIDOResponse response = connection.sendRequest( request );

      DataSet ds = response.getDataSet();

      if( ds != null )
      {
        Dimension d = ds.findDimension( "site" );
        Variable siteCodeVar = ds.findVariable( "site_code" );
        String [] siteCode = (String[])siteCodeVar.getData();
        Variable latitudeVar = ds.findVariable( "latitude" );
        double [] latitude = (double[])latitudeVar.getData();
        Variable longitudeVar = ds.findVariable( "longitude" );
        double [] longitude = (double[])longitudeVar.getData();
        Variable elevationVar = ds.findVariable( "elevation" );
        int [] elevation = (int[])elevationVar.getData();
        Variable siteTypeVar = ds.findVariable( "site_type" );
        String [] siteType = (String[])siteTypeVar.getData();
        Variable siteDescVar = ds.findVariable( "site_desc" );
        String [] siteDesc = (String[])siteDescVar.getData();
        Variable siteCntryVar = ds.findVariable( "site_cntry" );
        String [] siteCntry = (String[])siteCntryVar.getData();
        Variable siteStateVar = ds.findVariable( "site_state" );
        String [] siteState = (String[])siteStateVar.getData();
        Variable productsVar = ds.findVariable( "products" );
        String [] products = (String[])productsVar.getData();
        int numSites = d.getLength();
        for( int i = 0; i < numSites; i++ )
        {
          buf.append( siteCode[ i ] + ":" + latitude[ i ] + ":" + longitude[ i ] + ":" + elevation[ i ] + ":" + siteDesc[ i ] + ":" + siteState[ i ] + "\n" );
        }
      }

      connection.disconnect();
    }
    else
    {
      System.err.println( "Couldn't connect to server." );
    }
    return buf.toString();
  }

  public static void main( String[] args )
  {
    GetSiteInfo getSiteInfo = new GetSiteInfo();
    String info = getSiteInfo.getInfo( 45, 35, -104, -105 );
    System.out.println( info );
  }
}


