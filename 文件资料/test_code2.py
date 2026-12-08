from pygments import highlight
from pygments.lexers import JavaLexer
from pygments.formatters import ImageFormatter
code='''// 文件：Demo.java\n@PostMapping("/register")\npublic Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {\n    // 校验用户名、密码、手机号、邮箱\n    User user = userService.register(dto);\n    return Result.success(UserVO.builder().build()); // 成功\n}\n'''
for font in ['Consolas','Courier New','Segoe UI','Microsoft YaHei Mono']:
    try:
        formatter=ImageFormatter(style='monokai',font_name=font,font_size=24,line_numbers=True,line_number_bg='#111111',line_number_fg='#8f908a',line_number_pad=8,image_pad=18,line_pad=4)
        open('test_code.png','wb').write(highlight(code,JavaLexer(),formatter))
        print('OK',font)
        break
    except Exception as e:
        print('ERR',font,type(e).__name__)
