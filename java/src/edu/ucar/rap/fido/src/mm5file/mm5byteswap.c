/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:39:0 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5byteswap.c
 *
 * 
 *
 *  $Id: mm5byteswap.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <sys/types.h>
#include <stdio.h>
#include <assert.h>

/*
 *  Change a 32bit type from big-endian to little-endian, or from
 *  little-endian to big-endian.
 */
void MM5ByteSwap32(void *vp)
{
  unsigned int *uip = (unsigned int *)vp;
  assert(vp != NULL);
  
  *uip = (((*uip & 0xff000000) >> 24) |
	  ((*uip & 0x00ff0000) >> 8) |
	  ((*uip & 0x0000ff00) << 8) |
	  ((*uip & 0x000000ff) << 24));
}


/*
 *  Change an array of 32bit types from big-endian to little-endian, or from
 *  little-endian to big-endian.  size should be the length of array in
 *  bytes. array will be modified in place.
 */
void MM5ByteSwapArray32(void *array, size_t size)
{
  int i;
  int num = size / 4;
  unsigned int *uip = (unsigned int *) array;
  assert(!(array == NULL && size > 0));

  for (i = 0; i < num; i++) {
    *uip = (((*uip & 0xff000000) >> 24) |
	    ((*uip & 0x00ff0000) >> 8) |
	    ((*uip & 0x0000ff00) << 8) |
	    ((*uip & 0x000000ff) << 24));
    uip++;
  }
}


