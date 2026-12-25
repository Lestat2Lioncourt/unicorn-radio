# Les textes des logos (docs/fetes/textes-*.md) vers les ressources de l'application.
# Depuis la racine du dépôt : python docs/fetes/vers-strings.py
import re, sys
CLEFS = ['app','nouvel_an','epiphanie','chandeleur','nouvel_an_chinois','mardi_gras','radio','saint_valentin','printemps',
         'poisson','paques','meres','philippines','peres','musique','ete','usa','france','paix','automne',
         'anniversaire','halloween','hiver','hanoukka','noel','aid']
def lire(f):
    s = open(f, encoding='utf-8').read()
    sections = re.split(r'^## .*$', s, flags=re.M)[1:]
    textes = []
    for sec in sections:
        corps = sec.split('\n---')[0].strip()
        paras = [' '.join(l.strip() for l in p.splitlines() if l.strip()) for p in re.split(r'\n\s*\n', corps)]
        textes.append('\n\n'.join(p for p in paras if p))
    assert len(textes) == len(CLEFS), (f, len(textes))
    return textes
def echapper(t):
    t = t.replace('\\', '\\\\').replace('&', '&amp;').replace('<', '&lt;').replace("'", "\\'").replace('"', '\\"').replace('\n', '\\n')
    return t
def ecrire(res, textes, entete):
    s = open(res, encoding='utf-8').read()
    s = re.sub(r'    <!-- (Les textes des logos|The logo texts).*?<!-- fin -->\n', '', s, flags=re.S)
    bloc = '    <!-- ' + entete + ', tirés de docs/fetes/textes-*.md par docs/fetes/vers-strings.py -->\n'
    for k, t in zip(CLEFS, textes):
        bloc += f'    <string name="texte_{k}">{echapper(t)}</string>\n'
    bloc += '    <!-- fin -->\n'
    i = s.rindex('</resources>')
    open(res, 'w', encoding='utf-8').write(s[:i] + bloc + s[i:])
ecrire('app/src/main/res/values-fr/strings.xml', lire('docs/fetes/textes-fr.md'), 'Les textes des logos')
ecrire('app/src/main/res/values/strings.xml', lire('docs/fetes/textes-en.md'), 'The logo texts')
print('ok')
