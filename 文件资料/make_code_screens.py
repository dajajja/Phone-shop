from pathlib import Path
from pygments import highlight
from pygments.lexers import JavaLexer, VueLexer
from pygments.formatters import HtmlFormatter
from playwright.sync_api import sync_playwright

BASE = Path(r'C:\Users\Laixihong\Desktop\作业\web后端')
CODE = BASE / '实验1截图' / 'code'
HTML = BASE / '_html'

REG_BE = r'''// 文件：web java/src/main/java/com/vueshop/controller/UserController.java
@PostMapping("/register")
public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
    User user = userService.register(dto);
    return Result.success(UserVO.builder()
            .userId(user.getUserId())
            .username(user.getUsername())
            .phone(user.getPhone())
            .email(user.getEmail())
            .avatar(user.getAvatar())
            .build());
}

// 文件：web java/src/main/java/com/vueshop/service/impl/UserServiceImpl.java
@Override
@Transactional(rollbackFor = Exception.class)
public User register(RegisterDTO dto) {
    checkIfExists("username", dto.getUsername(), "用户名已被注册");
    checkIfExists("phone", dto.getPhone(), "手机号已被注册");
    checkIfExists("email", dto.getEmail(), "邮箱已被注册");

    User user = new User();
    user.setUsername(dto.getUsername());
    user.setPassword(passwordEncoder.encode(dto.getPassword()));
    user.setPhone(dto.getPhone());
    user.setEmail(dto.getEmail());
    user.setAvatar("default.avatar.png");
    user.setCreateTime(LocalDateTime.now());
    baseMapper.insert(user);
    return user;
}'''

REG_FE = r'''<!-- 文件：web vue/src/components/user/UserRegister.vue -->
<van-form @submit="handleRegister">
  <van-field v-model="form.username" label="用户名" placeholder="4-20字符(字母数字下划线)"
             :rules="[{ required: true, message: '请填写用户名' }]" />
  <van-field v-model="form.password" type="password" label="密码" placeholder="6-20位字母数字组合"
             :rules="[{ required: true, message: '请设置密码' }]" />
  <van-field v-model="form.phone" label="手机号" placeholder="请输入11位手机号"
             :rules="[{ required: true, message: '请填写手机号' }]" />
  <van-field v-model="form.email" label="邮箱" placeholder="请输入常用邮箱"
             :rules="[{ required: true, message: '请填写邮箱' }]" />
  <van-button round block type="primary" native-type="submit" :loading="loading">注册</van-button>
</van-form>

<script setup>
const handleRegister = async () => {
  if (!agreed.value) {
    showToast('请阅读并同意用户协议和隐私政策')
    return
  }
  if (form.password !== form.confirmPassword) {
    showToast('两次输入密码不一致')
    return
  }
  try {
    loading.value = true
    const res = await register({
      username: form.username,
      password: form.password,
      phone: form.phone,
      email: form.email
    })
    if (res.code === 200) {
      alert('注册成功，请登录')
      router.push('/login')
    } else {
      alert(`注册失败：${res.msg}`)
    }
  } catch (error) {
    const errorMessage = error.response?.data?.msg || error.msg || '注册失败'
    showToast({ message: errorMessage, icon: 'fail' })
  } finally {
    loading.value = false
  }
}
</script>

// 文件：web vue/src/api/user.js
export function register(data) {
  return request.post('/user/register', data);
}'''

LOGIN_BE = r'''// 文件：web java/src/main/java/com/vueshop/controller/UserController.java
@PostMapping("/login")
public Result<String> login(@Valid @RequestBody LoginDTO dto) {
    return Result.success(userService.login(dto));
}

// 文件：web java/src/main/java/com/vueshop/service/impl/UserServiceImpl.java
@Override
public String login(LoginDTO loginDTO) {
    QueryWrapper<User> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq("username", loginDTO.getUsername());
    User user = userMapper.selectOne(queryWrapper);
    if (user == null) {
        throw new RuntimeException("用户名或密码错误");
    }
    if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
        throw new RuntimeException("用户名或密码错误");
    }
    return jwtUtil.generateToken(user.getUsername());
}

// 文件：web java/src/main/java/com/vueshop/dto/LoginDTO.java
@NotBlank(message = "用户名不能为空")
private String username;
@NotBlank(message = "密码不能为空")
private String password;'''

LOGIN_FE = r'''<!-- 文件：web vue/src/components/user/UserLogin.vue -->
<van-form @submit="handleLogin">
  <van-field v-model="form.username" name="username" label="用户名" placeholder="请输入用户名"
             :rules="[{ required: true, message: '请填写用户名' }]" />
  <van-field v-model="form.password" type="password" name="password" label="密码" placeholder="请输入密码"
             :rules="[{ required: true, message: '请填写密码' }]" />
  <van-button round block type="primary" native-type="submit" :loading="loading">登录</van-button>
</van-form>

<script setup>
const handleLogin = async () => {
  try {
    loading.value = true
    const response = await axios.post('/user/login', {
      username: form.username,
      password: form.password
    })
    if (response.data && response.data.code === 200) {
      const token = response.data.data
      localStorage.setItem('token', token)
      userStore.setUser({ username: form.username, token: token })
      showToast({ message: '登录成功', icon: 'success', duration: 1500 })
      setTimeout(() => {
        const redirect = router.currentRoute.value.query.redirect || '/'
        router.push(redirect)
      }, 1500)
    } else {
      showToast({ message: response.data?.msg || '登录失败，请重试', icon: 'fail' })
    }
  } catch (error) {
    let errorMessage = error.response?.data?.msg || error.response?.data?.message || '登录失败，请重试'
    showToast({ message: errorMessage, icon: 'fail' })
  } finally {
    loading.value = false
  }
}
</script>'''

INFO_BE = r'''// 文件：web java/src/main/java/com/vueshop/controller/UserController.java
@GetMapping("/info")
public Result<User> getCurrentUserInfo(@RequestHeader("Authorization") String authHeader) {
    String token = authHeader.substring(7);
    String username = jwtUtil.getUsernameFromToken(token);
    User user = userService.getCurrentUserInfo(username);
    return Result.success(user);
}

// 文件：web java/src/main/java/com/vueshop/service/impl/UserServiceImpl.java
@Override
public User getCurrentUserInfo(String username) {
    QueryWrapper<User> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq("username", username);
    User user = userMapper.selectOne(queryWrapper);
    if (user == null) {
        throw new BusinessException("用户不存在");
    }
    user.setPassword(null);
    return user;
}

// 文件：web java/src/main/java/com/vueshop/config/JwtAuthenticationFilter.java
if (authHeader != null && authHeader.startsWith("Bearer ")) {
    String token = authHeader.substring("Bearer ".length());
    if (jwtUtil.validateToken(token)) {
        String username = jwtUtil.getUsernameFromToken(token);
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }
}'''

INFO_FE = r'''// 文件：web vue/src/api/user.js
export function getUserInfo() {
  return request.get('/user/info');
}

// 文件：web vue/src/store/user.js
async function fetchUserInfo() {
  try {
    const response = await axios.get('/user/info')
    if (response.data.code === 200) {
      setUserInfo(response.data.data)
    }
    return response.data.data
  } catch (error) {
    console.error('获取用户信息失败', error)
    throw error
  }
}

// 文件：web vue/src/components/my/components/RtInfo.vue
<template>
  <div class="my-info">
    <img :src="defheader">
    <span>{{ userInfo?.username || '未登录用户' }}</span>
    <p>{{ userInfo?.email || '请登录查看详细信息' }}</p>
  </div>
</template>

<script>
computed: {
  ...mapState(useUserStore, ['userInfo', 'isAuthenticated']),
},
mounted() {
  if (this.isAuthenticated) {
    const userStore = useUserStore()
    userStore.fetchUserInfo().catch(err => {
      console.error('获取用户信息失败', err)
    })
  }
}
</script>'''

LOGOUT_BE = r'''// 文件：web java/src/main/java/com/vueshop/controller/UserController.java
@PostMapping("/logout")
public Result<Void> logout(@RequestHeader("Authorization") String authHeader) {
    String token = authHeader.substring(7);
    userService.logout(token);
    return Result.success();
}

// 文件：web java/src/main/java/com/vueshop/service/impl/UserServiceImpl.java
@Override
public void logout(String token) {
    jwtUtil.invalidateToken(token);
}

// 文件：web java/src/main/java/com/vueshop/common/JwtUtil.java
public void invalidateToken(String token) {
    tokenBlacklist.add(token);
}

public boolean validateToken(String token) {
    try {
        if (tokenBlacklist.contains(token)) {
            return false;
        }
        SecretKey key = getSecretKey();
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        return true;
    } catch (JwtException | IllegalArgumentException e) {
        return false;
    }
}'''

LOGOUT_FE = r'''// 文件：web vue/src/store/user.js
async function logout() {
  try {
    await axios.post('/user/logout')
  } catch (error) {
    console.error('退出请求错误', error)
  } finally {
    username.value = ''
    token.value = ''
    isAuthenticated.value = false
    userInfo.value = {}
    localStorage.removeItem('token')
  }
}

// 文件：web vue/src/components/my/components/RtInfo.vue
<template>
  <van-button v-if="isAuthenticated" size="small" type="default" @click="handleLogout">
    退出登录
  </van-button>
</template>

<script>
methods: {
  async handleLogout() {
    try {
      await showConfirmDialog({
        title: '确认退出',
        message: '您确定要退出登录吗？',
      })
      await this.logout()
      showToast({ message: '退出成功', icon: 'success', duration: 1500 })
      setTimeout(() => {
        window.location.reload()
      }, 1500)
    } catch (error) {
      if (error === 'cancel') return
      showToast('退出失败，请重试')
    }
  }
}
</script>'''

SNIPPETS = [
    ('1_注册_后端', 'Java', REG_BE),
    ('1_注册_前端', 'Vue', REG_FE),
    ('2_登录_后端', 'Java', LOGIN_BE),
    ('2_登录_前端', 'Vue', LOGIN_FE),
    ('3_用户信息_后端', 'Java', INFO_BE),
    ('3_用户信息_前端', 'Vue', INFO_FE),
    ('4_退出登录_后端', 'Java', LOGOUT_BE),
    ('4_退出登录_前端', 'Vue', LOGOUT_FE),
]

css = '''
body { margin: 0; background: #000; font-family: Consolas, "Microsoft YaHei", "Noto Sans Mono CJK SC", monospace; }
.panel { width: 1280px; background: #000; border: 1px solid #303030; border-radius: 8px; overflow: hidden; }
.title { padding: 10px 16px; color: #d0d0d0; font-size: 16px; background: #111; border-bottom: 1px solid #303030; }
pre { margin: 0; padding: 16px 18px; background: #000 !important; color: #d6d6d6 !important;
      font-family: inherit !important; font-size: 16px; line-height: 1.55; white-space: pre-wrap !important;
      word-break: break-word; tab-size: 4; }
.lineno { color: #7f7f7f !important; margin-right: 10px; user-select: none; }
code { background: #000 !important; }
'''

html_template = '''<!doctype html><html><head><meta charset="utf-8"><style>{css}</style></head><body><div class="panel"><div class="title">{title}</div>{code}</div></body></html>'''

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True, executable_path=r'C:\Program Files\Google\Chrome\Application\chrome.exe')
    page = browser.new_page(viewport={'width':1320,'height':900}, device_scale_factor=2)
    for name, lang, code in SNIPPETS:
        lexer = JavaLexer() if lang == 'Java' else VueLexer()
        formatter = HtmlFormatter(style='monokai', line_numbers=True, wrapcode=True)
        pygments_css = formatter.get_style_defs('.highlight')
        code_html = highlight(code, lexer, formatter)
        title = f'{name}  ·  {lang}  ·  black terminal style'
        html = html_template.format(css=css + pygments_css, title=title, code=code_html)
        hp = HTML / f'{name}.html'
        hp.write_text(html, encoding='utf-8')
        page.goto(hp.as_uri())
        page.wait_for_timeout(200)
        page.locator('.panel').screenshot(path=str(CODE / f'{name}.png'))
        print('saved', name)
    browser.close()


