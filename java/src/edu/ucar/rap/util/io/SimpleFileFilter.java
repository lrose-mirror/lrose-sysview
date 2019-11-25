// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import javax.swing.filechooser.*;
import java.io.File;

/**
 * From Java Swing book, ISBN 1-56592-455-X
 */
public class SimpleFileFilter extends FileFilter
{
  String[] extensions;
  String description;

  public SimpleFileFilter( String ext )
  {
    this( new String[] { ext }, null );
  }

  public SimpleFileFilter( String[] exts, String descr )
  {
    // clone and lowercase the extensions
    extensions = new String[exts.length];
    for( int i = exts.length - 1; i >= 0; i-- )
    {
      extensions[i] = exts[i].toLowerCase();
    }
    // make sure we have a valid description
    description = (descr == null ? exts[0] + " files" : descr);
  }

  public boolean accept( File f )
  {
    // we always allow directories, regardless of their extension
    if( f.isDirectory() )
      return true;

    // ok, it's a regular file so check the extension
    String name = f.getName().toLowerCase();
    String dot = ".";
    for( int i = extensions.length - 1; i >= 0; i-- )
    {
      if( name.endsWith( dot + extensions[i] ) )
        return true;
    }
    return false;
  }

  public String getDescription()
  {
    return description;
  }
}


