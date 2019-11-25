// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.data;

import junit.framework.TestCase;
import edu.ucar.rap.fido.data.Dimension;

public class DimensionTest extends TestCase
{
  private static final String DIM_NAME = "DimensionName";
  private static final int DIM_LENGTH = 25;

  private Dimension dim;

  public DimensionTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    dim = new Dimension( DIM_NAME, DIM_LENGTH );
  }

  public void testName()
  {
    assertTrue( dim.getName().equals( DIM_NAME ) );
    dim.setName( "DIM2" );
    assertTrue( dim.getName().equals( "DIM2" ) );
  }

  public void testLength()
  {
    assertTrue( dim.getLength() == DIM_LENGTH );
    dim.setLength( 1000 );
    assertTrue( dim.getLength() == 1000 );
  }
}


