// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

/**
 * Represents an "empty", prototype CSGroup
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
  public class SimpleCSGroup extends CSGroup
  {
    public static final String SIMPLE_CSG_ID = "csg_simple";

    public SimpleCSGroup()
    throws ConfigException
    {
      super();

      // Over-ride automatically-generated random id
      setName( SIMPLE_CSG_ID );
      setLabel( getName() );

      cacheState();
    }

    public SimpleCSGroup( SimpleCSGroup other )
    throws ConfigException
    {
      super(other);
    }

    /**
     * Return a copy of this CSGroup
     *
     * @return a copy of this CSGroup
     */
    public Object clone()
    {
      SimpleCSGroup clonedGroup = null;

      try
      {
        clonedGroup = new SimpleCSGroup(this);
      }
      catch (ConfigException ce)
      {
        ce.printStackTrace();
      }

      return clonedGroup;
    }
  }


