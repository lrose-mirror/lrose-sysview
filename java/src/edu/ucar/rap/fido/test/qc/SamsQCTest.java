// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.qc;

import java.util.ArrayList;
import java.util.Iterator;

import junit.framework.TestCase;
import edu.ucar.rap.fido.msg.FIDORequest;
import edu.ucar.rap.fido.msg.FIDORequestFactory;
import edu.ucar.rap.fido.data.DataType;
import edu.ucar.rap.fido.data.constraint.MinMaxConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.client.FIDOConnection;
import edu.ucar.rap.fido.msg.FIDOResponse;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.data.Variable;

import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.log.ErrorContainer;

public class SamsQCTest extends TestCase
{

  public SamsQCTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
  }

  public void test01_SAMSQCedData()
  {
    FIDORequest  request  = FIDORequestFactory.createGetDataRequest( DataType.RANGESURFACE );
    request.setSiteCode( "dpg_s6" );

    CalendarWrapper minTime = CalendarWrapper.valueOf( "2003-01-24 20:55:00" );
    CalendarWrapper maxTime = CalendarWrapper.valueOf( "2003-01-27 20:55:00" );
    MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
    request.addConstraint( mm );
    request.addQcAlgorithm(FIDOMsgConst.VALUE_DECORATOR_SAMS_QC);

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

    Variable vSiteCode   = ds.findVariable(IDBDataConst.DB_SITE_CODE);
    Variable vTmpc       = ds.findVariable(IDBDataConst.DB_TMPC);
    Variable vTmpcQc     = ds.findVariable(IDBDataConst.TMPC_QC);

    assertTrue( vSiteCode   != null);
    assertTrue( vTmpc       != null);
    assertTrue( vTmpcQc     != null);

    String[] site_code = (String[])vSiteCode.getData();
    double[] tmpc      = (double[])vTmpc.getData();
    Object[] tmpc_qc   = (Object[])vTmpcQc.getData();

    System.out.println("Returned " + site_code.length + " observations.");

    for (int i = 0; i < site_code.length; i++)
    {
      boolean[] qc_data = (boolean[])(((Object[])tmpc_qc[i])[0]);

      String s = "";
      for (int j = 0; j < qc_data.length; j++)
      {
  s += qc_data[j] + " ";
      }

      System.out.println("Site code: " + site_code[i] + " tmpc " + tmpc[i] + " tmpc_qc " + s);
    }


    /*
    qcNameTable.put(IDBDataConst.DB_PRES,IDataConst.PRES_QC);
    qcNameTable.put(IDBDataConst.DB_TMPC,IDataConst.TMPC_QC);
    qcNameTable.put(IDBDataConst.DB_DWPC,IDataConst.DWPC_QC);
    qcNameTable.put(IDBDataConst.DB_DRCT,IDataConst.DRCT_QC);
    qcNameTable.put(IDBDataConst.DB_SPED,IDataConst.SPED_QC);
    qcNameTable.put(IDBDataConst.DB_GUMS,IDataConst.GUMS_QC);
    qcNameTable.put(IDBDataConst.DB_WSTD,IDataConst.WSTD_QC);
    qcNameTable.put(IDBDataConst.DB_SRAD,IDataConst.SRAD_QC);
    qcNameTable.put(IDBDataConst.DB_P15M,IDataConst.P15M_QC);
    qcNameTable.put(IDBDataConst.DB_P24M,IDataConst.P24M_QC);
    */

  }
}


