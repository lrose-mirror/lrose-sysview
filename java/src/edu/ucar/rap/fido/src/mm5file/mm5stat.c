/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:57 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5stat.c
 *
 *
 *
 *  $Id: mm5stat.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>

#include <mm5file.h>


/*
 *
 */
void MM5ClearVarStats(MM5DataFile *mm5file)
{
  assert(mm5file != NULL);

  mm5file->mm5_numvars0d = 0;
  mm5file->mm5_numvars1d = 0;
  mm5file->mm5_numvars2d = 0;
  mm5file->mm5_numvars3d = 0;
}

/*
 *
 */
void MM5AddVarStats(MM5DataFile *mm5file)
{
  MM5SubHeader *subheader;

  assert(mm5file != NULL);

  subheader = MM5GetSubHeader(mm5file);

  switch (subheader->ndim) {
  case 0:
    mm5file->mm5_numvars0d++;
    break;
  case 1:
    mm5file->mm5_numvars1d++;
    break;
  case 2:
    mm5file->mm5_numvars2d++;
    break;
  case 3:
    mm5file->mm5_numvars3d++;
    break;
  }

}



