// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.data;

import junit.framework.TestCase;
import edu.ucar.rap.fido.data.*;

public class VariableTest extends TestCase
{
  private static final String VAR_NAME = "VariableName";
  private static final String VAR_UNITS = "knots";

  private double [] data1 = { 1.0, 2.0, 3.0, 4.0, 5.0 };
  private double [] data2 = { 2.0, 4.0, 6.0, 8.0, 10.0 };
  private Variable var;

  public VariableTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    Dimension [] dims = { new Dimension( "Dim1", 5 ) };
    var = new Variable( VAR_NAME, dims, data1 );
    //var.setUnits( new Attribute( "units", "knots" ) );
  }

  public void testName()
  {
    assertTrue( var.getName().equals( VAR_NAME ) );
    var.setName( "Var2" );
    assertTrue( var.getName().equals( "Var2" ) );
  }

  public void testData()
  {
    assertTrue( var.getData() == data1 );
    var.setData( data2 );
    assertTrue( var.getData() == data2 );
  }

  public void testUnits()
  {
    assertTrue( var.getUnits().getName().equals( "units" ) );
    assertTrue( var.getUnits().getValue().equals( VAR_UNITS ) );
  }

}


