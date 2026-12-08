from docx import Document
import zipfile,re
p=r'C:\Users\Laixihong\Desktop\作业\web后端\学号-姓名-实验1-实现用户功能_原始格式.docx'
d=Document(p)
z=zipfile.ZipFile(p)
for n in z.namelist():
    if n.endswith('.xml') and ('header' in n or 'footer' in n):
        x=z.read(n).decode('utf-8',errors='ignore')
        hits=re.findall(r'r:embed="[^"]+"',x)
        if hits: print(n,hits)
for i,s in enumerate(d.sections):
    print('SEC',i)
    for prop in ['different_first_page_header_footer','header_distance','footer_distance']:
        print(prop,getattr(s,prop))
    for hdr,typ in [(s.header,'header'),(s.first_page_header,'first_page_header'),(s.even_page_header,'even_page_header'),(s.footer,'footer'),(s.first_page_footer,'first_page_footer'),(s.even_page_footer,'even_page_footer')]:
        print(typ, len(hdr.paragraphs), [(j,p.text,[run.element.xml.count('r:embed') for run in p.runs]) for j,p in enumerate(hdr.paragraphs)])
