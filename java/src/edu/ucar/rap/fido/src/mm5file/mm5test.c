/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:16 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5test.c
 *
 *
 *  $Id: mm5test.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <stdio.h>

#include <mm5file.h>

/*
 *  Field names must be padded to 9 characters long.
 */
const char *MM5Fields[] = {
  "U        ",
  "V        ",
  "W        ",
  "Q        ",
  "T        ",
  "PP       ",
  "TKE      ",
  "LATITCRS ",
  "LONGICRS ",
  "TERRAIN  ",
  "PSTARCRS ",
};
const int NumFields = 11;


int main(int argc, char *argv[])
{
  MM5BigHeader *bigheader;
  MM5DataFile *mm5file;
  char *filename;
  int i;

  if (argc < 2) {
    fprintf(stderr, "Usage: mm5test [-d] filename\n");
    exit(1);
  }

  if (argc > 2)
    mm5debug = 1;

  filename = argv[argc-1];

  if (!(mm5file = MM5OpenFile(filename))) {
    fprintf(stderr, "%s: %s\n", argv[0], mm5errstr[mm5error]);
    exit(1);
  }

/*   while (MM5ReadNextTimePeriodFields(mm5file, MM5Fields, NumFields)) */
/*     ; */

  //  Read first big header
  MM5ReadNextTimePeriod(mm5file);

  bigheader = MM5GetBigHeader(mm5file);

  MM5PrintBigHeader(mm5file);

   for (i = 0; i < MM5GetNumFields(mm5file); i++) {
     MM5Field *field = &(mm5file->fields[i]);

     //MM5PrintSubHeader(mm5file);
     //fprintf(stdout, "%d | %s | %s | %s\n", field->ndim, field->name,
      //       field->unit, field->description);
   }

/*
  {
    int i, j;
    int idim, jdim;

    MM5Field *field = MM5GetField(mm5file, "LONGICRS ");

    fprintf(stdout, "Name: %*s\n", MM5_SH_NAME_SIZE, field->name);
    idim = MM5GetIDim(bigheader);
    jdim = MM5GetJDim(bigheader);

    for (j = 0; j < jdim-1; j++) {
      for (i = 0; i < idim-1; i++) {
        if (i == 0 || i == (idim-2)) {
          float val = *(field->fdata + j*idim + i);
          fprintf(stdout, "%f ", val);
        } else
          fprintf(stdout, ". ");
      }
      fprintf(stdout, "\n");
    }
  }
*/

  //fprintf(stdout, "I Dim: %d\n", MM5GetIDim(bigheader));
  //fprintf(stdout, "J Dim: %d\n", MM5GetJDim(bigheader));
  //fprintf(stdout, "Num Sigma: %d\n", MM5GetNumSigma(bigheader));
  //fprintf(stdout, "Domain: %d\n", MM5GetDomain(bigheader));
  //fprintf(stdout, "PTop: %f\n", MM5GetPTop(bigheader));

  MM5CloseFile(mm5file);
  return 0;
}




