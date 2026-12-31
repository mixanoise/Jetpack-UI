#!/usr/bin/env python3
"""Diagnostic pixel comparison. Optional Pillow; no resize, crop or writes."""
import argparse
import json
import sys

MAX_PIXELS=20_000_000

def compare(reference,candidate,tolerance=8):
    if type(tolerance) is not int or not 0<=tolerance<=255: raise ValueError('Tolerance must be integer 0..255')
    from PIL import Image, ImageChops
    from image_input import check_image
    with Image.open(reference) as a, Image.open(candidate) as b:
        if a.size!=b.size: raise ValueError('Image dimensions differ; no automatic scaling')
        w,h=a.size
        for im in (a,b):
            check_image(im, MAX_PIXELS)
        changed=total=maximum=0
        # Process bounded strips. Counting per-channel histograms alone loses pixel identity.
        rows=max(1, 262144//w)
        for top in range(0,h,rows):
            region=(0,top,w,min(h,top+rows))
            diff=ImageChops.difference(a.crop(region).convert("RGB"),b.crop(region).convert("RGB"))
            total+=sum((i%256)*v for i,v in enumerate(diff.histogram()))
            red,green,blue=diff.split()
            peak=ImageChops.lighter(ImageChops.lighter(red,green),blue)
            changed+=sum(peak.histogram()[tolerance+1:])
            maximum=max(maximum,peak.getextrema()[1])
        n=w*h
        return {'widthPx':w,'heightPx':h,'tolerance':tolerance,'changedPixels':changed,'changedPixelFraction':changed/n,'meanAbsoluteChannelError':total/(3*n),'maxChannelError':maximum,'interpretation':'diagnostic only; not a perceptual similarity or usability score'}

def main():
    p=argparse.ArgumentParser(description=__doc__); p.add_argument('reference'); p.add_argument('candidate'); p.add_argument('--tolerance',type=int,default=8); a=p.parse_args()
    try: print(json.dumps(compare(a.reference,a.candidate,a.tolerance),indent=2))
    except ImportError: print('Optional Pillow is unavailable; compare manually or install it with permission.',file=sys.stderr); return 1
    except (OSError,ValueError,RuntimeError) as exc: print('FAIL:',exc,file=sys.stderr); return 1
    return 0

if __name__=='__main__': sys.exit(main())
