// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.retriever;

import edu.ucar.rap.fido.data.DataType;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.constraint.DataConstraint;


import edu.ucar.rap.fido.msg.FIDORequest;
import edu.ucar.rap.fido.msg.FIDORequestFactory;
import edu.ucar.rap.fido.msg.FIDOResponse;

import edu.ucar.rap.fido.db.IDBDataConst;

import edu.ucar.rap.fido.client.FIDOConnection;

import edu.ucar.rap.msg.Msg;
import java.util.ArrayList;
import java.util.Iterator;
import edu.ucar.rap.util.log.ErrorContainer;

import junit.framework.TestCase;

public class DeltaStatsRetrieverTest extends TestCase
{

  public DeltaStatsRetrieverTest( String name )
  {
    super( name );
  }

  public void setUp()
  {

  }

  public void test01_RetrieveDeltaStats()
  {
    FIDORequest  request  = FIDORequestFactory.createGetDataRequest( DataType.SAMS_STATISTICS );
    request.setSiteCode( "ypg_s12" );

    DataConstraint fieldConstraint =  new ValueConstraint(IDBDataConst.DB_FIELD_ID, 18 + "");
    request.addConstraint(fieldConstraint);

    DataConstraint minute_intervalConstraint =  new ValueConstraint(IDBDataConst.DB_MINUTE_INTERVAL, 15 + "");
    request.addConstraint(minute_intervalConstraint);

    DataConstraint hourConstraint =  new ValueConstraint(IDBDataConst.DB_HOUR_OF_DAY, 23 + "");
    request.addConstraint(hourConstraint);

    FIDOConnection fido = new FIDOConnection();

    assertTrue( fido.connect() );

    FIDOResponse response = fido.sendRequest( request);

    if ( response.isError())
    {
      ArrayList al = (ArrayList)response.get(Msg.KEY_ERROR);
      Iterator it = al.iterator();
      while (it.hasNext())
      {
  ErrorContainer ec = (ErrorContainer)it.next();
  System.out.println("Error: " + ec.getEnglishString());
      }
    }

    assertTrue( ! response.isError() );

    assertTrue( response != null);

    DataSet ds = response.getDataSet();

    assertTrue( ds != null);

    Variable vSiteCode          = ds.findVariable(IDBDataConst.DB_SITE_CODE);
    Variable vFieldId           = ds.findVariable(IDBDataConst.DB_FIELD_ID);
    Variable vMinuteInterval    = ds.findVariable(IDBDataConst.DB_MINUTE_INTERVAL);
    Variable vHour              = ds.findVariable(IDBDataConst.DB_HOUR_OF_DAY);
    Variable vStdDev            = ds.findVariable(IDBDataConst.DB_STANDARD_DEVIATION);
    Variable vMean              = ds.findVariable(IDBDataConst.DB_MEAN);
    Variable vSampleSize        = ds.findVariable(IDBDataConst.DB_SAMPLE_SIZE);

    assertTrue( vSiteCode       != null);
    assertTrue( vFieldId        != null);
    assertTrue( vMinuteInterval != null);
    assertTrue( vHour           != null);
    assertTrue( vStdDev         != null);
    assertTrue( vMean           != null);
    assertTrue( vSampleSize     != null);

    String[]  site_code = (String[])vSiteCode.getData();

    System.out.println("Returned " + site_code.length + " observations.");

    for (int i = 0; i < site_code.length; i++)
    {
      System.out.println("Site code: " + site_code[i]);
    }
  }
}


