// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;

import java.util.*;


/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public class SoundingInterpolaterDecorator extends DataSetDecorator implements IDataConst
{
  private String heightCoordinates = INTERPOLATE_HEIGHT;
  private static final int DEFAULT_HEIGHT_INTERVAL = 300;
  private int    interval          = DEFAULT_HEIGHT_INTERVAL;


  public SoundingInterpolaterDecorator( IDataSet ids, HashMap params )
  {
    super(ids, params );

    //The default interpolation is height with a 300 meter interval
    //If the user specifies differently below we will use that.
    Integer inter = (Integer)params.get( PARAM_HEIGHT_INTERPOLATE_INTERVAL );
    if( inter != null  )
    {
      interval = inter.intValue();
    }

    String coord = (String)params.get( PARAM_SOUNDING_INTERPOLATE_COORDINATES );
    if( coord != null  )
    {
      heightCoordinates = coord;
    }
  }

  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  /**
   * The decorate method does something to the data, in this case it
   * interpolates to new coordinates.
   * @param response
   */
  //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
  public void decorate( Msg response )
  {
    try
    {
      SoundingInterpolate interpolater = new SoundingInterpolate();
      DataSet ds = getDataSet();

      if( params.size() > 0 )
      {
        if( heightCoordinates.equals( INTERPOLATE_HEIGHT ) )
        {
          interpolater.heightInterpolate( ds, interval );
        }
        else if( heightCoordinates.equals( INTERPOLATE_PRESSURE ) )
        {
          interpolater.pressureInterpolate( ds, interval );
        }
      }
    }
    catch( Throwable t)
    {
      response.error( "SoundingInterpolateDecorator "+heightCoordinates+" "+interval, t );
      Log.error( "SoundingInterpolateDecorator "+heightCoordinates+" "+interval, t);
    }
  }
}


