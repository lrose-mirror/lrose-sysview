// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.data.constraint.IConstraintTypeConst;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.file.IFileDataConst;
import edu.ucar.rap.fido.data.IDataConst;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

public interface IClimoMM5Const
{
  static final String DAILY_TYPE           = "daily";
  static final String MONTHLY_TYPE         = "monthly";
  static final String KEY_CLIMO_TYPE       = "climo_type";

  static final String ACOUNT_MODIFIER      = "_acount";
  static final String AMAX_MODIFIER        = "_amax";
  static final String AMIN_MODIFIER        = "_amin";
  static final String COUNT_MODIFIER       = "_count";
  static final String EMAX_MODIFIER        = "_emax";
  static final String EMAXDATE_MODIFIER    = "_emaxdate";
  static final String EMIN_MODIFIER        = "_emin";
  static final String EMINDATE_MODIFIER    = "_emindate";
  static final String MEAN_MODIFIER        = "_mean";
  static final String STD_MODIFIER         = "_std";
  static final String EMAXYR_MODIFIER      = "_emaxyr";
  static final String EMINYR_MODIFIER      = "_eminyr";

//  static final String ACOUNT_UNITS       = "percent";
//  static final String AMAX_UNITS         = "percent";
//  static final String AMIN_UNITS         = "percent";
//  static final String COUNT_UNITS        = "percent";
//  static final String EMAX_UNITS         = "percent";
//  static final String EMAXDATE_UNITS     = "percent";
//  static final String EMIN_UNITS         = "percent";
//  static final String EMINDATE_UNITS     = "percent";
//  static final String MEAN_UNITS         = "percent";
//  static final String STD_UNITS          = "percent";

  static final int oneDimConst       = 1;
  static final int twoDimConst       = 2;
  static final int threeDimConst     = 3;
  static final int halfSigmaDimConst = 4;
  static final int fullSigmaDimConst = 5;

  static final int UNKNOWN_TYPE  = 0;
  static final int CLW_TYPE      = halfSigmaDimConst;
  static final int PRESSURE_TYPE = halfSigmaDimConst;
  static final int Q_TYPE        = halfSigmaDimConst;
  static final int RNW_TYPE      = halfSigmaDimConst;
  static final int TEMPERATURE_TYPE = halfSigmaDimConst;
  static final int UWIND_TYPE    = halfSigmaDimConst;
  static final int VWIND_TYPE    = halfSigmaDimConst;
  static final int WWIND_TYPE    = fullSigmaDimConst;
  static final int GROUNDT_TYPE  = threeDimConst;
  static final int LHFX_TYPE     = threeDimConst;
  static final int LWDOWN_TYPE   = threeDimConst;
  static final int PBL_TYPE      = threeDimConst;
  static final int PREC_TYPE     = threeDimConst;
  static final int SHFX_TYPE     = threeDimConst;
  static final int SNOWCOVR_TYPE = threeDimConst;
  static final int SOILT1_TYPE   = threeDimConst;
  static final int SOILT2_TYPE   = threeDimConst;
  static final int SOILT3_TYPE   = threeDimConst;
  static final int SOILT4_TYPE   = threeDimConst;
  static final int SOILT5_TYPE   = threeDimConst;
  static final int SOILT6_TYPE   = threeDimConst;
  static final int SWDOWN_TYPE   = threeDimConst;
  static final int T2_TYPE       = threeDimConst;
  static final int TSEASFC_TYPE  = threeDimConst;
  static final int U10_TYPE      = threeDimConst;
  static final int V10_TYPE      = threeDimConst;

  static final String CLW_UNITS      = "kg/kg";
  static final String GROUNDT_UNITS  = "K";
  static final String LHFX_UNITS     = "W/m^2";
  static final String LWDOWN_UNITS   = "W/m^2";
  static final String PRESSURE_UNITS = edu.ucar.rap.fido.data.IDataConst.ATTRIBUTE_UNITS_PASCALS;
  static final String PBL_UNITS      = "m";
  static final String PREC_UNITS     = "cm";
  static final String Q_UNITS        = "kg/kg";
  static final String RNW_UNITS      = "kg/kg";
  static final String SHFX_UNITS     = "W/m^2";
  static final String SNOWCOVR_UNITS = " ";
  static final String SOILT1_UNITS   = "K";
  static final String SOILT2_UNITS   = "K";
  static final String SOILT3_UNITS   = "K";
  static final String SOILT4_UNITS   = "K";
  static final String SOILT5_UNITS   = "K";
  static final String SOILT6_UNITS   = "K";
  static final String SWDOWN_UNITS   = "W/m^2";
  static final String TEMPERATURE_UNITS = "K";
  static final String T2_UNITS       = "K";
  static final String TSEASFC_UNITS  = "K";
  static final String UWIND_UNITS    = "m/s";
  static final String U10_UNITS      = "m/s";
  static final String VWIND_UNITS    = "m/s";
  static final String V10_UNITS      = "m/s";
  static final String WWIND_UNITS    = "m/s";
  static final String RH_UNITS       = "percent";


}


