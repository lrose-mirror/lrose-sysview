// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FileLocationsTest
//
//  $Id: FileLocationsTest.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.test.file;

import edu.ucar.rap.fido.file.FileLocations;
import junit.framework.TestCase;

public class FileLocationsTest extends TestCase
{

  public FileLocationsTest( String name )
  {
    super( name );
  }

  public void testFileLocations()
  {
    FileLocations locations = FileLocations.getInstance();

    locations.setLocation( "Satellite", "IR", "/raid/sat/goesir" );
    locations.setLocation( "Satellite", "VIS", "/raid/sat/goesvis" );
    locations.setLocation( "Satellite", "WV", "/raid/sat/goeswv" );
    locations.setLocation( "Satellite", "BIG", "/raid/sat/goesbig" );
    locations.setLocation( "RongMM5", null, "/raid/mm5/rtfdda" );

    String directory = locations.getLocation( "Satellite", "IR" );
    assertTrue( directory.equals( "/raid/sat/goesir" ) );
    directory = locations.getLocation( "Satellite", "VIS" );
    assertTrue( directory.equals( "/raid/sat/goesvis" ) );
    directory = locations.getLocation( "Satellite", "WV" );
    assertTrue( directory.equals( "/raid/sat/goeswv" ) );
    directory = locations.getLocation( "Satellite", "BIG" );
    assertTrue( directory.equals( "/raid/sat/goesbig" ) );
    directory = locations.getLocation( "RongMM5", null );
    assertTrue( directory.equals( "/raid/mm5/rtfdda" ) );
  }
}


