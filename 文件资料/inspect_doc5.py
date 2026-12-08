from docx import Document
p=r'C:\Users\Laixihong\Desktop\作业\web后端\学号-姓名-实验1-实现用户功能_原始格式.docx'
d=Document(p); t=d.tables[0]
for r in range(len(t.rows)):
    cells=[t.cell(r,c) for c in range(2)]
    print('row',r,'same_tc',cells[0]._tc is cells[1]._tc,'tc0',cells[0]._tc.__hash__(),'tc1',cells[1]._tc.__hash__())
    if r==3:
        print('paras',len(cells[0].paragraphs),len(cells[1].paragraphs))
        print('same paras', [x._p is y._p for x,y in zip(cells[0].paragraphs,cells[1].paragraphs)])
