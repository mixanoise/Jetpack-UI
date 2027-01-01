"""One UTF-8 JSON reader for the bundled command line tools."""
import json
import math
from pathlib import Path


def unique(pairs):
    data={}
    for key,value in pairs:
        if key in data:
            raise ValueError("Duplicate key: "+key)
        data[key]=value
    return data


def finite(token):
    value=float(token)
    if not math.isfinite(value):
        raise ValueError("Expected a finite JSON number")
    return value


def load(path):
    return loads(Path(path).read_text(encoding="utf-8-sig"))


def loads(text):
    try:
        return json.loads(text,object_pairs_hook=unique,
                          parse_float=finite,parse_constant=finite)
    except RecursionError as exc:
        raise ValueError("JSON nesting is too deep") from exc
