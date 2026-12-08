from docx import Document
import re
p=r'C:\Users\Laixihong\Desktop\作业\web后端\学号-姓名-实验1-实现用户功能_原始格式.docx'
d=Document(p)
# document body paragraphs
for i,par in enumerate(d.paragraphs):
    x=par._p.xml
    if 'v:imagedata' in x:
        print('PAR',i,'text',repr(par.text),'images',re.findall(r'r:id=\"[^\"]+\"',x))
        print(x[:1000])
# table rows/cells
t=d.tables[0]
for ri,row in enumerate(t.rows):
    for ci,cell in enumerate(row.cells):
        for pi,par in enumerate(cell.paragraphs):
            x=par._p.xml
            if 'v:imagedata' in x:
                print('TABLE CELL',ri,ci,pi,'text',repr(par.text),'images',re.findall(r'r:id=\"[^\"]+\"',x))
                print(x[:500])
