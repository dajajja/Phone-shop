import zipfile,re
p=r'C:\Users\Laixihong\Desktop\作业\web后端\学号-姓名-实验1-实现用户功能_原始格式.docx'
z=zipfile.ZipFile(p)
x=z.read('word/document.xml').decode('utf-8')
for pat in [r'r:embed="[^"]+"',r'a:blip[^>]*',r'v:imagedata[^>]*']:
    print('\nPAT',pat,len(re.findall(pat,x)),re.findall(pat,x)[:10])
print('document.xml size',len(x))
