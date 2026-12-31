from pathlib import Path
import re, json, csv, hashlib, sys, xml.etree.ElementTree as ET
from PIL import Image
d=Path(__file__).resolve().parent
shots=d/'android/app/shots'
cases=json.loads((d/'cases.json').read_text(encoding='utf8'))
states=['Home0','Detail0','Detail1','Home1']
def summary(f):
    parts=re.findall(r" Text = '\[(.*?)\]'",f.read_text(encoding='utf8'))
    return ' '.join(' '.join(parts).split())
def compact(raw):return ''.join(raw.lower().split()).replace('из','/').replace('ё','е')
def check(key,arm,state,raw):
    expected={
    'mobile':[['840₽','2,4ГБ','186','74','590₽'],['1ГБ','5ГБ','10ГБ','Подключить за 150₽','7,4ГБ','690₽'],['Пакет подключён','7,4ГБ','690₽','5ГБ','150₽'],['690₽','7,4ГБ','5ГБ','186','74']],
    'home':[['гостиная','1/4','35%','Над столом'],['70%','3000К','Включить'],['70%','3000К','Включено'],['2/4','70%','35%']],
    'stock':[['58/64','5/6','18/24','UP-048'],['18/24','24/24','Принять 6 шт.','B-04-12','4601234567893'],['Принято','24/24','отменить','6шт.'],['64/64','6/6','24/24','Завершена']],
    'run':[['18,0','25км','72%','Парк','Стадион','Набережная'],['5:24','5:12','5:04','4:58','4:52','Отметить как темповую'],['5:24','5:12','5:04','4:58','4:52','Темповая','Отменить'],['18,0','25км','72%','Набережная','Темповая']],
    'cafe':[['капучино','210₽','латте'],['капучино','300мл','добавить за 260₽'],['В корзине','260₽'],['Капучино','260₽']]
    }[key][states.index(state)]
    if key=='run':expected+=['25:30','5:06','5,00']
    missing=[item for item in expected if compact(item) not in compact(raw)]
    return missing,expected
def verify(keys,full=False):
    fingerprints=set()
    rows=[]
    fails=[]
    for c in cases:
        key=c['key']
        if key not in keys:continue
        for arm in 'ab':
            for state in states:
                f=shots/(key+arm+state+'.png')
                with Image.open(f) as image:
                    assert image.format=='PNG' and image.size==(1166,2393)
                    image.load()
                    assert max(b-a for a,b in image.getextrema())>120
                h=hashlib.sha256(f.read_bytes()).hexdigest()
                assert h not in fingerprints,f
                fingerprints.add(h)
                raw=summary(f.with_suffix('.txt'))
                missing,expected=check(key,arm,state,raw)
                rows.append([f.name,arm.upper(),state,h,' · '.join(expected),' · '.join(missing),raw])
                if missing:
                    fails.append(f.stem)
                    print(f.stem,missing,raw)
    with (d/'checks.csv').open('w',encoding='utf-8-sig',newline='') as out:
        w=csv.writer(out)
        w.writerow(['Файл','Вариант','Шаг','SHA-256','Проверка текста','Нет в дереве','Текст Compose'])
        w.writerows(rows)
    print('PNGs',len(fingerprints),'checks',sum(len(r[4].split(' · ')) for r in rows),'to review',fails)
    if full:assert len(rows)==40 and not fails
if __name__=='__main__':verify(sys.argv[1:] or [c['key'] for c in cases],len(sys.argv)==1)
