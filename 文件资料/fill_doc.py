from pathlib import Path
from docx import Document
from docx.shared import Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.text.paragraph import Paragraph

BASE = Path(r'C:\Users\Laixihong\Desktop\作业\web后端')
SRC = BASE / '学号-姓名-实验1-实现用户功能_原始格式.docx'
OUT = BASE / '学号-姓名-实验1-实现用户功能_完成版.docx'
CODE = BASE / '实验1截图' / 'code'
UI = BASE / '实验1截图' / 'ui'

doc = Document(str(SRC))
cell = doc.tables[0].cell(3, 0)
paragraphs = cell.paragraphs
image_paragraphs = [p for p in paragraphs if 'v:imagedata' in p._p.xml]
print('found result images', len(image_paragraphs))

def insert_paragraph_after(paragraph, text=''):
    new_p = OxmlElement('w:p')
    paragraph._p.addnext(new_p)
    para = Paragraph(new_p, paragraph._parent)
    if text:
        run = para.add_run(text)
        run.bold = True
    return para

def add_image_after(paragraph, image_path, width=Inches(5.6)):
    para = insert_paragraph_after(paragraph)
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = para.add_run()
    run.add_picture(str(image_path), width=width)
    return para

def insert_section_after(anchor, front_code, back_code, ui_result):
    p = insert_paragraph_after(anchor, '前端实现代码：')
    p = add_image_after(p, front_code)
    p = insert_paragraph_after(p, '后端实现代码：')
    p = add_image_after(p, back_code)
    p = insert_paragraph_after(p, '前端运行结果：')
    add_image_after(p, ui_result, width=Inches(2.8))

sections = [
    (image_paragraphs[0], '1_注册_前端.png', '1_注册_后端.png', '01_注册表单填写.png'),
    (image_paragraphs[1], '2_登录_前端.png', '2_登录_后端.png', '03_登录成功提示.png'),
    (image_paragraphs[2], '3_用户信息_前端.png', '3_用户信息_后端.png', '04_获取用户信息.png'),
    (image_paragraphs[3], '4_退出登录_前端.png', '4_退出登录_后端.png', '06_退出登录成功.png'),
]

for anchor, fe, be, ui in sections:
    insert_section_after(anchor, CODE / fe, CODE / be, UI / ui)

# Fill the final evaluation area.
evaluation_cell = doc.tables[0].cell(4, 0)
evaluation_cell.add_paragraph('本次实验完成了用户注册、登录、获取用户信息和退出登录。后端通过 Spring Boot 提供 REST 接口，密码采用 BCrypt 加密，登录成功后返回 JWT；前端通过 axios 调用接口，登录后把 token 保存到 localStorage，并在后续请求中携带 Authorization 头。')
evaluation_cell.add_paragraph('疑惑：JWT 黑名单目前保存在内存中，服务重启后会丢失，后续可以改为 Redis 持久化保存。')

doc.save(str(OUT))
print('saved', OUT)
