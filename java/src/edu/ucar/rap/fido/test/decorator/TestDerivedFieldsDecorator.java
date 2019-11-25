// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.decorator;

import junit.framework.*;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.decorator.*;
import java.util.*;


public class TestDerivedFieldsDecorator extends TestCase
{
  public TestDerivedFieldsDecorator(String name)
  {
    super(name);
  }

  public void test01_TestDerivedFieldsDecorator()
  {
    double [] speed = {10,10,10,10,10,10,10,10};
    double [] dir   = {45,90,135,180,225,270,315,360};

    DataSet ds = new DataSet("TestData");
    Variable vSpeed = new Variable(IDBDataConst.DB_SPED,new Dimension("index",speed.length),speed);
    Variable vDir   = new Variable(IDBDataConst.DB_DRCT,new Dimension("index",dir.length),dir);

    ds.addVariable(vSpeed);
    ds.addVariable(vDir);

    Fields fields = new Fields();
    fields.addField(IDBDataConst.DB_UWND);
    fields.addField(IDBDataConst.DB_VWND);

    HashMap params = new HashMap();

    params.put(DataSetDecorator.PARAM_DERIVED_FIELDS,fields);

    DataSetDecorator decorator = new DerivedFieldsDecorator(ds,params);

    Msg response = new Msg("","");

    decorator.decorate(response);

    Variable vUWind = ds.findVariable(IDBDataConst.DB_UWND);
    Variable vVWind = ds.findVariable(IDBDataConst.DB_VWND);

    assertTrue(vUWind != null);
    assertTrue(vVWind != null);

    double[] uwind = (double[])vUWind.getData();
    double[] vwind = (double[])vVWind.getData();

    for (int i = 0; i < uwind.length; i++)
    {
      System.out.print(uwind[i] + " ");
    }

    System.out.println("");

    for (int i = 0; i < vwind.length; i++)
    {
      System.out.print(vwind[i] + " ");
    }

    System.out.println("");
  }
}


