#!/usr/bin/env python3
"""Diagnostic pixel comparison. Optional Pillow; no resize, crop or writes."""
import argparse
import json
import sys

MAX_PIXELS=20_000_000

def compare(reference,candidate,tolerance=8):
    if type(tolerance) is not int or not 0<=tolerance<=255: raise ValueError('Tolerance must be integer 0..255')
    from PIL import Image
    with Image.open(reference) as a, Image.open(candidate) as b:
        if a.size!=b.size: raise ValueError('Image dimensions differ; no automatic scaling')
        w,h=a.size
        if not 0<w*h<=MAX_PIXELS: raise ValueError('Image pixel count exceeds limit')
        for im in (a,b):
            if im.mode not in ('RGB','RGBA'): raise ValueError('Use normalized opaque RGB or RGBA images')
            if im.info.get('icc_profile') or im.info.get('transparency') is not None: raise ValueError('Normalize profile or transparency explicitly')
            if getattr(im,'n_frames',1)!=1 or im.getexif().get(274,1)!=1: raise ValueError('Use single-frame images with normal orientation')
            if im.mode=='RGBA' and im.getchannel('A').getextrema()!=(255,255): raise ValueError('Nonopaque pixels; agree common background first')
        x=a.convert('RGB'); y=b.convert('RGB')
        changed=total=maximum=0
        pixels_x = x.get_flattened_data() if hasattr(x, "get_flattened_data") else x.getdata()
        pixels_y = y.get_flattened_data() if hasattr(y, "get_flattened_data") else y.getdata()
        for p,q in zip(pixels_x,pixels_y):
            diff=[abs(i-j) for i,j in zip(p,q)]; m=max(diff)
            changed+=m>tolerance; total+=sum(diff); maximum=max(maximum,m)
        n=w*h
        return {'widthPx':w,'heightPx':h,'tolerance':tolerance,'changedPixels':changed,'changedPixelFraction':changed/n,'meanAbsoluteChannelError':total/(3*n),'maxChannelError':maximum,'interpretation':'diagnostic only; not a perceptual similarity or usability score'}

def main():
    p=argparse.ArgumentParser(description=__doc__); p.add_argument('reference'); p.add_argument('candidate'); p.add_argument('--tolerance',type=int,default=8); a=p.parse_args()
    try: print(json.dumps(compare(a.reference,a.candidate,a.tolerance),indent=2))
    except ImportError: print('Optional Pillow is unavailable; compare manually or install it with permission.',file=sys.stderr); return 1
    except (OSError,ValueError,RuntimeError) as exc: print('FAIL:',exc,file=sys.stderr); return 1
    return 0

if __name__=='__main__': sys.exit(main())
