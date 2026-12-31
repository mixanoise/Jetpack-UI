#!/usr/bin/env python3
"""Validate a resolved token JSON and generate a standalone Material-free theme file."""
import argparse
import json
import sys
import math
import re
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json
from check_material_free import FORBIDDEN

COLOR_ROLES = '''primary onPrimary primaryContainer onPrimaryContainer secondary onSecondary secondaryContainer onSecondaryContainer tertiary onTertiary tertiaryContainer onTertiaryContainer error onError errorContainer onErrorContainer background onBackground surface onSurface surfaceVariant onSurfaceVariant outline outlineVariant inverseSurface inverseOnSurface inversePrimary surfaceTint scrim surfaceDim surfaceBright surfaceContainerLowest surfaceContainerLow surfaceContainer surfaceContainerHigh surfaceContainerHighest'''.split()
EXT_ROLES = 'success onSuccess successContainer onSuccessContainer warning onWarning warningContainer onWarningContainer'.split()
TYPE_ROLES = [a+b for a in ('display','headline','title','body','label') for b in ('Large','Medium','Small')]
SHAPES = 'extraSmall small medium large extraLarge'.split()
SPACING = 'none xs sm md lg xl xxl screenGap touchTarget'.split()
ELEVATION = 'none low medium high'.split()
MOTION = 'instant fast normal slow'.split()
PAIRS = [(r, 'on'+r[0].upper()+r[1:]) for r in ('primary','primaryContainer','secondary','secondaryContainer','tertiary','tertiaryContainer','error','errorContainer','background','surface','surfaceVariant','success','successContainer','warning','warningContainer')] + [('inverseSurface','inverseOnSurface'),('inverseSurface','inversePrimary')] + [(r,'onSurface') for r in COLOR_ROLES if r.startswith('surfaceContainer') or r in ('surfaceDim','surfaceBright')]

def token_roles():
    result = set()
    for category, roles in (("colors", COLOR_ROLES), ("status", EXT_ROLES),
                            ("typography", TYPE_ROLES), ("spacing", SPACING),
                            ("shapes", SHAPES), ("elevation", ELEVATION),
                            ("motion", MOTION)):
        result.update(category + "." + role for role in roles)
    return result
KEYWORDS = set('as break class continue do else false for fun if in interface is null object package return super this throw true try typealias typeof val var when while by catch constructor delegate dynamic field file finally get import init param property receiver set setparam where actual abstract annotation companion const crossinline data enum expect external final infix inline inner internal lateinit noinline open operator out override private protected public reified sealed suspend tailrec vararg value context'.split())

def exact(obj, keys, where):
    if not isinstance(obj, dict) or set(obj) != set(keys):
        raise ValueError(f'{where}: expected exactly {", ".join(keys)}')

def num(v, lo, hi, where, integer=False):
    if isinstance(v, bool) or not isinstance(v, (int,float)) or not lo <= v <= hi or not math.isfinite(v) or (integer and not isinstance(v,int)):
        raise ValueError(f'{where}: invalid numeric value ({lo}..{hi})')

def lum(hexcolor):
    rgb = [int(hexcolor[i:i+2],16)/255 for i in (1,3,5)]
    r,g,b = [x/12.92 if x<=0.04045 else ((x+0.055)/1.055)**2.4 for x in rgb]
    return .2126*r+.7152*g+.0722*b

def contrast(a,b):
    x,y=sorted((lum(a),lum(b)))
    return (y+.05)/(x+.05)

def validate(d):
    exact(d, ['schemaVersion','package','colors','typography','spacing','shapes','elevation','motion'], 'root')
    if d['schemaVersion'] != '1.0': raise ValueError('Unsupported token schema version')
    pkg=d['package']
    if not isinstance(pkg,str) or not re.fullmatch(r'[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+',pkg) or FORBIDDEN.match(pkg) or any(x in KEYWORDS for x in pkg.split('.')): raise ValueError('Invalid Kotlin package')
    exact(d['colors'], ['light','dark'], 'colors')
    results={}
    for mode, colors in d['colors'].items():
        exact(colors, COLOR_ROLES+EXT_ROLES, mode)
        for key,v in colors.items():
            if not isinstance(v,str) or not re.fullmatch(r'#[0-9a-fA-F]{6}',v): raise ValueError(f'{mode}.{key}: expected opaque #RRGGBB')
        for bg,fg in PAIRS:
            score=contrast(colors[bg],colors[fg]); results[f'{mode}.{fg}/{bg}']=score
            if score<4.5: raise ValueError(f'{mode}: {fg} on {bg} contrast {score:.2f} < 4.5')
        # Components use these directly on their host, outside filled color pairs.
        for surface in ('surface','surfaceContainer'):
            for role,minimum in (('primary',3),('outline',3),('error',4.5),('onSurfaceVariant',4.5)):
                ratio=contrast(colors[role],colors[surface])
                if ratio < minimum:
                    raise ValueError(f'{mode}: {role} on {surface} contrast {ratio:.2f} < {minimum}')
    exact(d['typography'],TYPE_ROLES,'typography')
    for key,t in d['typography'].items():
        exact(t,['sizeSp','lineHeightSp','letterSpacingSp','weight'],'typography.'+key)
        num(t['sizeSp'],10,120,key+'.sizeSp'); num(t['lineHeightSp'],t['sizeSp'],200,key+'.lineHeightSp'); num(t['letterSpacingSp'],-3,5,key+'.letterSpacingSp'); num(t['weight'],100,900,key+'.weight',True)
        if t['weight']%100: raise ValueError(key+': weight must be a multiple of 100')
    for key,roles,hi,integer in [('spacing',SPACING,128,False),('shapes',SHAPES,64,False),('elevation',ELEVATION,32,False),('motion',MOTION,2000,True)]:
        exact(d[key],roles,key)
        for r in roles: num(d[key][r],0,hi,key+'.'+r,integer)
    for key,roles in [('spacing',SPACING[:7]),('shapes',SHAPES),('elevation',ELEVATION),('motion',MOTION)]:
        vals=[d[key][r] for r in roles]
        if vals!=sorted(vals): raise ValueError(key+': scale must be nondecreasing')
    if any(d[k][r]!=0 for k,r in [('spacing','none'),('elevation','none'),('motion','instant')]): raise ValueError('Zero roles must equal zero')
    if d['spacing']['touchTarget']<48: raise ValueError('touchTarget must be >= 48 dp')
    return results

def kotlin_num(v):
    return str(int(v)) if v==int(v) else "("+repr(float(v))+")"

def color(v): return 'Color(0xFF'+v[1:].upper()+')'

def generate(d):
    validate(d)
    out=['// Generated by generate_theme.py. Edit the token JSON, not this file.',f'package {d["package"]}', '', """import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp""",'']
    def cls(name, roles, typ):
        out.extend(['@Immutable',f'data class {name}(']+[f'    val {r}: {typ},' for r in roles]+[')',''])
    cls('AppColors', COLOR_ROLES, 'Color')
    for mode in ('light','dark'):
        out += [f'private val {mode}Colors = AppColors(']+[f'    {r} = {color(d["colors"][mode][r])},' for r in COLOR_ROLES]+[')','']
    cls('AppTypography', TYPE_ROLES, 'TextStyle')
    out += ['private val appTypography = AppTypography(']
    for r in TYPE_ROLES:
        t=d['typography'][r]
        out += [f'    {r} = TextStyle(fontSize = {kotlin_num(t["sizeSp"])}.sp, lineHeight = {kotlin_num(t["lineHeightSp"])}.sp, letterSpacing = {kotlin_num(t["letterSpacingSp"])}.sp, fontWeight = FontWeight({t["weight"]})),']
    out+=[')','']
    cls('AppShapes', SHAPES, 'RoundedCornerShape')
    out += ['private val appShapes = AppShapes(']+[f'    {r} = RoundedCornerShape({kotlin_num(d["shapes"][r])}.dp),' for r in SHAPES]+[')','']
    for name,key,roles,typ in [('AppSpacing','spacing',SPACING,'Dp'),('AppElevation','elevation',ELEVATION,'Dp'),('AppMotion','motion',MOTION,'Int'),('AppStatusColors',None,EXT_ROLES,'Color')]:
        cls(name,roles,typ)
        if key:
            out += [f'private val default{name} = {name}(']+[f'    {r} = {kotlin_num(d[key][r])}{".dp" if typ=="Dp" else ""},' for r in roles]+[')','']
        else:
            for mode in ('light','dark'):
                out += [f'private val {mode}StatusColors = {name}(']+[f'    {r} = {color(d["colors"][mode][r])},' for r in roles]+[')','']
    bindings=[('colors','AppColors','if (darkTheme) darkColors else lightColors'),('typography','AppTypography','appTypography'),('shapes','AppShapes','appShapes'),('spacing','AppSpacing','defaultAppSpacing'),('elevation','AppElevation','defaultAppElevation'),('motion','AppMotion','defaultAppMotion'),('status','AppStatusColors','if (darkTheme) darkStatusColors else lightStatusColors')]
    for prop,name,value in bindings:
        out += [f'private val Local{name} = staticCompositionLocalOf<{name}> {{ error("AppTheme must wrap {prop} consumers") }}']
    out += ['', 'object AppTokens {']
    for prop,name,value in bindings:
        out += [f'    val {prop}: {name}', f'        @Composable get() = Local{name}.current']
    out += ['}', '', '@Composable','fun AppTheme(','    darkTheme: Boolean = isSystemInDarkTheme(),','    content: @Composable () -> Unit,',') {','    CompositionLocalProvider(']
    out += [f'        Local{name} provides ({value}),' for prop,name,value in bindings]
    out += ['        content = content,','    )','}','']
    return '\n'.join(out)

def no_duplicates(items):
    result={}
    for k,v in items:
        if k in result: raise ValueError('Duplicate key: '+k)
        result[k]=v
    return result

load = read_json

def main():
    p=argparse.ArgumentParser(description=__doc__); p.add_argument('tokens',type=Path); p.add_argument('--out',type=Path); p.add_argument('--check',action='store_true'); p.add_argument('--force',action='store_true'); a=p.parse_args()
    if not a.check and a.out is None: p.error('provide --check or --out')
    if a.check and a.out is not None: p.error('--check and --out are mutually exclusive')
    try:
        d=load(a.tokens); scores=validate(d)
        if a.out is not None:
            if a.out.suffix!='.kt' or a.out.resolve()==a.tokens.resolve(): raise ValueError('Output must be a separate .kt file')
            a.out.parent.mkdir(parents=True,exist_ok=True)
            with a.out.open('w' if a.force else 'x',encoding='utf-8',newline='\n') as f: f.write(generate(d))
        print(f'PASS: {len(scores)} base color pairs, minimum {min(scores.values()):.2f}:1 plus 16 component checks. '+('Generated '+str(a.out) if a.out else 'No files changed.'))
    except (ValueError,OSError,TypeError) as e: p.exit(1,f'ERROR: {e}\n')

if __name__=='__main__': main()
