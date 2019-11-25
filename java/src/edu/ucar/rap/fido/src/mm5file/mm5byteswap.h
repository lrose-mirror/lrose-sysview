/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:56 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5byteswap.h
 *
 *
 *  $Id: mm5byteswap.h,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#ifndef _H_MM5ByteSwap_
#define _H_MM5ByteSwap_

/*
 *  Function prototypes
 */
#ifdef __cplusplus
extern "C" {
#endif // __cplusplus
  
extern void MM5ByteSwapArray32(void *array, size_t size);
extern void MM5ByteSwap32(void *vp);
  
#ifdef __cplusplus
}
#endif // __cplusplus

#endif // _H_MM5ByteSwap_


