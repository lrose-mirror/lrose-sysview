// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.data;

import junit.framework.TestCase;
import edu.ucar.rap.fido.data.*;

public class AttributeTest extends TestCase
{
  private static final String ATT_NAME = "AttributeName";
  private static final String ATT_VALUE = "Value1";
  private Attribute att;

  public AttributeTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    att = new Attribute( ATT_NAME, ATT_VALUE );
  }

  public void testName()
  {
    assertTrue( att.getName().equals( ATT_NAME ) );
    att.setName( "Name2" );
    assertTrue( att.getName().equals( "Name2" ) );
  }

  public void testValue()
  {
    assertTrue( att.getValue().equals( ATT_VALUE ) );
    att.setValue( "Value2" );
    assertTrue( att.getValue().equals( "Value2" ) );
  }


}


