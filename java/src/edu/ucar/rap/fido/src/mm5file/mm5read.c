/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:54 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5read.c
 *
 *
 *  $Id: mm5read.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>
#include <unistd.h>

#include <mm5file.h>
#include <mm5byteswap.h>

/*
 *  Reads a 32-bit integer from the output file.
 *
 *  Returns 1 if successful, 0 otherwise.
 */
int MM5ReadInteger(MM5DataFile *mm5file, int *i)
{
  int s;
  
  assert(mm5file != NULL);

  s = read(mm5file->mm5_fd, i, 4);
  if (s == 4) {
    if (mm5file->byteswap) {
      MM5ByteSwap32(i);
    }
    return 1;
  } else if (s == 0) {
      mm5error = MM5_EOF;
      return 0;
  }
  //  Error reading file
  mm5error = MM5_ERROR_READ;
  return 0;
}

/*
 *  Skips the specified number of bytes in the file.
 *
 *  Returns 1 if successful, 0 otherwise.
 */
int MM5SkipBytes(MM5DataFile *mm5file, int numBytes)
{
  int s;
  static char b[1024];
  assert(mm5file != NULL && numBytes >= 0);

  while (numBytes > 0) {
    s = read(mm5file->mm5_fd, b, (numBytes > 1024 ? 1024 : numBytes));
    if (s == 0) {
	mm5error = MM5_EOF;
	return 0;
    }
    numBytes -= s;
  }
  return 1;
}


