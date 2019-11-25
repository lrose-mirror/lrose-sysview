// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.data;


import junit.framework.TestCase;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;

public class DataSetTest extends TestCase
{
  DataSet ds;

  public DataSetTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    ds = new DataSet( FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
  }

  public void testDataType()
  {
    assertTrue( ds.getDataType().equals( FIDOMsgConst.VALUE_DATA_TYPE_SURFACE ) );
  }

  public void testAttribute()
  {
    Attribute att1 = new Attribute( "Att1", "Val1" );
    Attribute att2 = new Attribute( "Att2", "Val2" );
    Attribute att3 = new Attribute( "Att3", "Val3" );
    Attribute att4 = new Attribute( "Att4", "Val4" );

    ds.addAttribute( att1 );
    ds.addAttribute( att2 );
    ds.addAttribute( att3 );
    ds.addAttribute( att4 );

    assertTrue( ds.getAttribute( 1 ) == att2 );
    assertTrue( ds.findAttribute( "Att3" ) == att3 );
    assertTrue( ds.findAttribute( "Att5" ) == null );
    assertTrue( ds.getNumAttributes() == 4 );
  }

  public void testDimension()
  {
    Dimension dim1 = new Dimension( "Dim1", 1 );
    Dimension dim2 = new Dimension( "Dim2", 2 );
    Dimension dim3 = new Dimension( "Dim3", 3 );
    Dimension dim4 = new Dimension( "Dim4", 4 );

    ds.addDimension( dim1 );
    ds.addDimension( dim2 );
    ds.addDimension( dim3 );
    ds.addDimension( dim4 );

    assertTrue( ds.getDimension( 1 ) == dim2 );
    assertTrue( ds.findDimension( "Dim3" ) == dim3 );
    assertTrue( ds.findDimension( "Dim5" ) == null );
    assertTrue( ds.getNumDimensions() == 4 );
  }

  public void testVariable()
  {
    Dimension [] dims = { new Dimension( "Dim1", 1 ) };
    Variable var1 = new Variable( "Var1", dims );
    Variable var2 = new Variable( "Var2", dims );
    Variable var3 = new Variable( "Var3", dims );
    Variable var4 = new Variable( "Var4", dims );

    ds.addVariable( var1 );
    ds.addVariable( var2 );
    ds.addVariable( var3 );
    ds.addVariable( var4 );

    assertTrue( ds.getVariable( 1 ) == var2 );
    assertTrue( ds.findVariable( "Var3" ) == var3 );
    assertTrue( ds.findVariable( "Var5" ) == null );
    assertTrue( ds.getNumVariables() == 4 );
  }

}


