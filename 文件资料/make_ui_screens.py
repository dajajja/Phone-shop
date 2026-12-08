from pathlib import Path
from playwright.sync_api import sync_playwright

BASE = Path(r'C:\Users\Laixihong\Desktop\作业\web后端')
UI = BASE / '实验1截图' / 'ui'
FRONT = r'http://localhost:8080/#'

def fill_field(page, label, value):
    field = page.locator('.van-field', has_text=label).first
    field.locator('input').fill(value)

with sync_playwright() as p:
    browser = p.chromium.launch(headless=True, executable_path=r'C:\Program Files\Google\Chrome\Application\chrome.exe')
    context = browser.new_context(viewport={'width':420,'height':820}, device_scale_factor=2, locale='zh-CN')
    page = context.new_page()
    page.on('dialog', lambda dialog: dialog.accept())

    # Register
    page.goto(FRONT + '/register')
    page.wait_for_load_state('networkidle')
    fill_field(page, '用户名', 'ui_user_01')
    fill_field(page, '密码', '123456')
    fill_field(page, '确认密码', '123456')
    fill_field(page, '手机号', '13800138011')
    fill_field(page, '邮箱', 'ui_user_01@example.com')
    page.locator('.van-checkbox').first.click()
    page.wait_for_timeout(300)
    page.screenshot(path=str(UI / '01_注册表单填写.png'))
    page.get_by_role('button', name='注册').click()
    page.wait_for_url('**/#/login', timeout=10000)
    page.wait_for_timeout(500)
    page.screenshot(path=str(UI / '02_注册成功跳转登录.png'))

    # Login
    page.wait_for_load_state('networkidle')
    fill_field(page, '用户名', 'ui_user_01')
    fill_field(page, '密码', '123456')
    page.get_by_role('button', name='登录').click()
    page.wait_for_selector('.van-toast', timeout=10000)
    page.wait_for_timeout(300)
    page.screenshot(path=str(UI / '03_登录成功提示.png'))
    page.wait_for_url('**/#/', timeout=10000)

    # User info
    page.goto(FRONT + '/my')
    page.wait_for_selector('.my-info', timeout=10000)
    page.wait_for_load_state('networkidle')
    page.wait_for_timeout(800)
    page.screenshot(path=str(UI / '04_获取用户信息.png'))

    # Logout confirm
    page.get_by_role('button', name='退出登录').click()
    page.wait_for_selector('.van-dialog', timeout=10000)
    page.wait_for_timeout(300)
    page.screenshot(path=str(UI / '05_退出登录确认.png'))
    page.locator('.van-dialog__confirm').click()
    page.wait_for_selector('.van-toast', timeout=10000)
    page.wait_for_timeout(300)
    page.screenshot(path=str(UI / '06_退出登录成功.png'))
    page.wait_for_timeout(1800)

    browser.close()
