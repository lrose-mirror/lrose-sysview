/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2012
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by dumont on 11/7/13 
 */
package edu.ucar.rap.util.browser;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Utility class for launching browser, opening files, or editing files on the various platforms
 * from within a Java WebStart application. This API is preferable to java.awt.Desktop.getDesktop(),
 * which is poorly implemented on LINUX and marginally well implemented on other platforms. This API
 * first tries a platform-specific method of launching/opening/editing, and, if that fails, then
 * falls back to the Desktop() API.
 *
 * This code was provided by "MightyPork" (http://stackoverflow.com/users/2180189/mightypork) at:
 * http://stackoverflow.com/questions/18004150/desktop-api-is-not-supported-on-the-current-platform
 * with the only stated restriction: "If you use it, please give me credit"
 */
public class DesktopApi {

  public static final Logger _log = Logger.getLogger( DesktopApi.class.getName() ); 
  
  /**
   * Opens a browser at the given URI.
   *
   * @param uri a URI of the web or local resource to display in the browser
   * @return true if successful, false otherwise
   */
  public static boolean browse( URI uri ) {

    if( openSystemSpecific( uri.toString() ) ) return true;

    if( browseDESKTOP( uri ) ) return true;

    return false;
  }


  /**
   * Opens the given File.
   *
   * @param file a File to open
   * @return true if successful, false otherwise
   */
  public static boolean open( File file ) {

    if( openSystemSpecific( file.getPath() ) ) return true;

    if( openDESKTOP( file ) ) return true;

    return false;
  }

  /**
   * Opens the given File for editing.
   *
   * @param file a File to edit
   * @return true if successful, false otherwise
   */
  public static boolean edit( File file ) {

    // you can try something like
    // runCommand("gimp", "%s", file.getPath())
    // based on user preferences.

    if( openSystemSpecific( file.getPath() ) ) return true;

    if( editDESKTOP( file ) ) return true;

    return false;
  }

  /**
   * Opens the given application using the native launch hooks for the current OS.
   *
   * @param what a String indicating the application to launch
   * @return true if successful, false otherwise
   */
  private static boolean openSystemSpecific( String what ) {

    EnumOS os = getOs();

    if( os.isLinux() ) {
      if( runCommand( "kde-open", "%s", what ) ) return true;
      if( runCommand( "gnome-open", "%s", what ) ) return true;
      if( runCommand( "xdg-open", "%s", what ) ) return true;
    }

    if( os.isMac() ) {
      if( runCommand( "open", "%s", what ) ) return true;
    }

    if( os.isWindows() ) {
      if( runCommand( "explorer", "%s", what ) ) return true;
    }

    return false;
  }


  private static boolean browseDESKTOP( URI uri ) {

    _log.finer( "Trying to use Desktop.getDesktop().browse() with " + uri.toString() );
    try {
      if( !Desktop.isDesktopSupported() ) {
        _log.warning( "Platform is not supported." );
        return false;
      }

      if( !Desktop.getDesktop().isSupported( Desktop.Action.BROWSE ) ) {
        _log.warning( "BORWSE is not supported." );
        return false;
      }

      Desktop.getDesktop().browse( uri );

      return true;
    } catch( Throwable t ) {
      _log.warning( "Error using desktop browse." );
      t.printStackTrace();
      return false;
    }
  }


  private static boolean openDESKTOP( File file ) {

    _log.finer( "Trying to use Desktop.getDesktop().open() with " + file.toString() );
    try {
      if( !Desktop.isDesktopSupported() ) {
        _log.warning( "Platform is not supported." );
        return false;
      }

      if( !Desktop.getDesktop().isSupported( Desktop.Action.OPEN ) ) {
        _log.warning( "OPEN is not supported." );
        return false;
      }

      Desktop.getDesktop().open( file );

      return true;
    } catch( Throwable t ) {
      _log.warning( "Error using desktop open." );
      t.printStackTrace();
      return false;
    }
  }


  private static boolean editDESKTOP( File file ) {

    _log.finer( "Trying to use Desktop.getDesktop().edit() with " + file );
    try {
      if( !Desktop.isDesktopSupported() ) {
        _log.warning( "Platform is not supported." );
        return false;
      }

      if( !Desktop.getDesktop().isSupported( Desktop.Action.EDIT ) ) {
        _log.warning( "EDIT is not supported." );
        return false;
      }

      Desktop.getDesktop().edit( file );

      return true;
    } catch( Throwable t ) {
      _log.warning( "Error using desktop edit." );
      t.printStackTrace();
      return false;
    }
  }


  private static boolean runCommand( String command, String args, String file ) {

    _log.finer( "Trying to exec:\n   cmd = " + command + "\n   args = " + args + "\n   %s = " + file );

    String[] parts = prepareCommand( command, args, file );

    try {
      Process p = Runtime.getRuntime().exec( parts );
      if( p == null ) return false;

      try {
        int retval = p.exitValue();
        if( retval == 0 ) {
          _log.warning( "Process ended immediately." );
          return false;
        } else {
          _log.warning( "Process crashed." );
          return false;
        }
      } catch( IllegalThreadStateException itse ) {
        _log.warning( "Process is running." );
        return true;
      }
    } catch( IOException e ) {
      _log.warning( "Error running command." );
      e.printStackTrace();
      return false;
    }
  }


  private static String[] prepareCommand( String command, String args, String file ) {

    List<String> parts = new ArrayList<String>();
    parts.add( command );

    if( args != null ) {
      for( String s : args.split( " " ) ) {
        s = String.format( s, file ); // put in the filename thing

        parts.add( s.trim() );
      }
    }

    return parts.toArray( new String[parts.size()] );
  }

  public static enum EnumOS {
    linux, macos, solaris, unknown, windows;

    public boolean isLinux() {

      return this == linux || this == solaris;
    }


    public boolean isMac() {

      return this == macos;
    }


    public boolean isWindows() {

      return this == windows;
    }
  }


  public static EnumOS getOs() {

    String s = System.getProperty( "os.name" ).toLowerCase();

    if( s.contains( "win" ) ) {
      return EnumOS.windows;
    }

    if( s.contains( "mac" ) ) {
      return EnumOS.macos;
    }

    if( s.contains( "solaris" ) ) {
      return EnumOS.solaris;
    }

    if( s.contains( "sunos" ) ) {
      return EnumOS.solaris;
    }

    if( s.contains( "linux" ) ) {
      return EnumOS.linux;
    }

    if( s.contains( "unix" ) ) {
      return EnumOS.linux;
    } else {
      return EnumOS.unknown;
    }
  }
}
