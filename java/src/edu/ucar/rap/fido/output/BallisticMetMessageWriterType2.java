// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.output;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: BallisticMetMessageWriterType2.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

public class BallisticMetMessageWriterType2 extends BallisticMetMessageWriter
{
  /**
   * Get the ballistic met message type
   *
   * @return 2 is surface to air, 3 is air to surface
   */
  public String getMessageType()
  {
    return BALLISTIC_MET_MESSAGE_TYPE2;
  }


  /**
   * Get the wind weights for the correct message type
   *
   * @return the wind weights for the correct message type
   */
  public double[][] getWindWeights()
  {
    return BALLISTIC_MET_MESSAGE_WEIGHTS_WIND_TYPE2;
  }


  /**
   * Get the temperature weights for the correct message type
   *
   * @return the temperature weights for the correct message type
   */
  public double[][] getTemperatureWeights()
  {
    return BALLISTIC_MET_MESSAGE_WEIGHTS_TEMPERATURE_TYPE2;
  }


  /**
   * Get the density weights for the correct message type
   *
   * @return the density weights for the correct message type
   */
  public double[][] getDensityWeights()
  {
    return BALLISTIC_MET_MESSAGE_WEIGHTS_DENSITY_TYPE2;
  }
}


