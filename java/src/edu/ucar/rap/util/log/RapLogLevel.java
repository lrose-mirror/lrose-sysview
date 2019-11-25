// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.log;

import java.util.logging.Level;

/**
 * This class allows developers to over-ride the FINE, FINER, and FINEST java.util.logging.Level instances
 * with more development-appropriate labels, as follows:
 * <p>
 * DVLPR_WARNING maps to FINE: to be used to flag errors
 * METHOD_BOUNDARY maps to FINER: to be used to flag method entry and exit points
 * METHOD_DETAIL maps to FINEST: to be used to flag details about events and values within methods
 * <p>
 * These logging levels can be accessed as follows:
 * <br>
 * private static final Logger _log = Logger.getLogger( TheClass.class.getName() ); <br>
 * _log.log( RapLevel.DVLPR_WARNING, "TheClass:theMethodName: some error occurred." );
 */
public class RapLogLevel extends Level
{
    /**
     * Renamed equivalent of Level.FINE; use to flag errors
     */
    public static final Level DVLPR_WARNING = new RapLogLevel("DEVELOPER WARNING", Level.FINE.intValue(), Level.FINE.getResourceBundleName());

    /**
     * Renamed equivalent of Level.FINER; use to flag method entry and exit points
     */
    public static final Level METHOD_BOUNDARY = new RapLogLevel("METHOD BOUNDARY", Level.FINER.intValue(), Level.FINER.getResourceBundleName());

    /**
     * Renamed equivalent of Level.FINEST; use to flag details about events and values within methods
     */
    public static final Level METHOD_DETAIL = new RapLogLevel("METHOD DETAIL", Level.FINEST.intValue(), Level.FINEST.getResourceBundleName());

    protected RapLogLevel(String name, int value)
    {
        super(name, value, null);
    }

    protected RapLogLevel(String name, int value, String resourceBundleName)
    {
       super( name, value, resourceBundleName );
    }

    public boolean equals(Object ox)
    {
      if(! (ox instanceof RapLogLevel) )
      {
        return false;
      }

      return super.equals(ox);
    }
}


