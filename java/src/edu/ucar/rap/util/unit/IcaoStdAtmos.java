// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

///////////////////////////////////////////////////////////////
// IcaoStdAtmos.cc
//
// Computations related to the ICAO standard atmosphere
//
// Mike Dixon, RAP, NCAR, P.O.Box 3000, Boulder, CO, 80307-3000, USA
//
// March 2002
//
///////////////////////////////////////////////////////////////


/** Verbatim copy of libs/physics/src/physics/IcaoStdAtmos.cc
 *
 */

public class IcaoStdAtmos
{
  public static final double GMR = 9.80655 / 287.053;

  public static final double[] _limits = { 0, 11000, 20000, 32000,
                                           47000, 51000, 71000, 84852 };

  // lapse rate in K/km (0.009 represents 0)
  public static final double[] _lrs = { -0.0065, 0.009, 0.001, 0.0028,
                                        0.009, -0.0028, -0.002 };


  // is lapse rate zero
  public static final double[] _isZero = { 0, 1, 0, 0, 1, 0, 0 };

  private double[] _pb = new double[8];
  private double[] _tb = new double[8];

  public IcaoStdAtmos()

  {
    // initialize

    _pb[0] = 1013.25;
    _tb[0] = 288.15;

    // loop over layers and get pressures and temperatures at level bases

    for (int i = 0; i < 6; i++) {
      _tb[i+1] = _tb[i] +
        (1 - _isZero[i]) * _lrs[i] * (_limits[i+1] - _limits[i]);
      _pb[i+1] = (1 - _isZero[i]) * _pb[i] *
        Math.exp( Math.log(_tb[i] / _tb[i+1]) * GMR / _lrs[i])  +
        _isZero[i] * _pb[i] * Math.exp(-GMR * (_limits[i+1] - _limits[i]) / _tb[i]);
    }

  }

  /**
   * convert pressure(Pa) to ht(m)
   * @return
   */
  public double pascals2ht( double pres )
  {
    return pres2ht( pres/100 );
  }

  /**
   * convert pressure(mb) to ht(m)
   * @return
   */
  public double pres2ht( double pres )
  {
    int ii = 6;
    if (pres > _pb[1]) {
      ii = 0;
    } else {
      for (int i = 1; i < 8; i++) {
        if (pres > _pb[i]) {
          ii = i - 1;
          break;
        }
      }
    }

    double ht = 0;
    try
    {
      ht =
      _isZero[ii] * (-Math.log(pres / _pb[ii]) * _tb[ii] / GMR + _limits[ii]) +
      (1- _isZero[ii]) *
      ((_tb[ii] / Math.pow((pres/_pb[ii]),(_lrs[ii] / GMR)) -
      _tb[ii]) / _lrs[ii] + _limits[ii]);
    }
    catch( ArrayIndexOutOfBoundsException exc ) {}

    return ht;

  }

  /**
   * convert pressure(mb) to flight level (hft)
   */
  public double pres2flevel( double pres )

  {
    return pres2ht(pres) / 30.48;
  }

  /**
   * convert ht(m) to pressure(Pa)
   */
  public double ht2pascals( double ht )
  {
    return ht2pres(ht) * 100;
  }

  /**
   * convert ht(m) to pressure(mb)
   */
  public double ht2pres( double ht )
  {

    int ii = 6;
    if (ht < _limits[1]) {
      ii = 0;
    } else {
      for (int i = 1; i < 8; i++) {
        if (ht < _limits[i]) {
          ii = i - 1;
          break;
        }
      }
    }

    double pres =
      _isZero[ii] * _pb[ii] *Math.exp(-GMR* (ht- _limits[ii]) / _tb[ii]) +
      (1.0 - _isZero[ii]) * _pb[ii] *
      Math.pow((_tb[ii] / (_tb[ii] + _lrs[ii] * (ht - _limits[ii]))),
      (GMR / _lrs[ii]));

    return pres;

  }

  /**
   * convert flight level (hft) to pressure(mb)
   */
  public double flevel2pres(double flevel)

  {
    return ht2pres(flevel * 30.48);
  }

  /**
   * convert ht(m) to tmp (K)
   */
  public double ht2temp(double ht)

  {

    int ii = 6;
    if (ht < _limits[1]) {
      ii = 0;
    } else {
      for (int i = 1; i < 8; i++) {
        if (ht < _limits[i]) {
          ii = i - 1;
          break;
        }
      }
    }

    double htdiff = ht - _limits[ii];
    double temp = _tb[ii] + (1.0 - _isZero[ii]) * _lrs[ii] * htdiff;

    return temp;

  }
}


