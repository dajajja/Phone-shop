from docx import Document
from docx.shared import Emu
import zipfile, re
p=r'C:\Users\Laixihong\Desktop\作业\web后端\学号-姓名-实验1-实现用户功能_原始格式.docx'
d=Document(p)
t=d.tables[0]
print('rows',len(t.rows),'cols',len(t.columns))
for ri,row in enumerate(t.rows):
    for ci,cell in enumerate(row.cells):
        print('CELL',ri,ci, 'paras',len(cell.paragraphs))
        for pi,par in enumerate(cell.paragraphs):
            x=par._p.xml
            embeds=re.findall(r'r:embed="[^"]+"',x)
            print(pi,repr(par.text),'style',par.style.name,'embeds',embeds)
            if embeds:
                print(x[:1000])
print('sections',len(d.sections))
z=zipfile.ZipFile(p)
rels=z.read('word/_rels/document.xml.rels').decode('utf-8')
print(rels)
