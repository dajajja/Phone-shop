import fitz
from pathlib import Path
p=Path(r'C:\Users\Laixihong\Desktop\作业\web后端\实验1-完成版-预览.pdf')
doc=fitz.open(str(p))
print('pages',len(doc))
out=Path(r'C:\Users\Laixihong\Desktop\作业\web后端\_preview')
out.mkdir(exist_ok=True)
for i in range(len(doc)):
    pix=doc[i].get_pixmap(dpi=150)
    pix.save(str(out/f'page_{i+1:02d}.png'))
print('done')
