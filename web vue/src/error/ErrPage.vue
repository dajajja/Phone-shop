
<template>
  <div class="errPage">
    <div class="err-tip">
      <div>
        <img src="@/assets/images/404.png" alt="" />
        <ul>
          <li class="err-title" style=" color: #262626">
            抱歉，你访问的页面不存在！
          </li>
          <li class="err-title">
            内容不存在，可能为入下原因导致：
          </li>
          <li><span>①</span> 内容还在审核中</li>
          <li><span>②</span> 内容以前存在，但是因违规而被删除</li>
          <li><span>③</span> 内容地址错误</li>
          <li><span>④</span> 作者删除了内容</li>
        </ul>
        <van-button round type="primary" class="back-btn" @click="$router.replace('/')">
          返回首页
        </van-button>
      </div>
    </div>
  </div>
</template>
<script>
export default {

}
</script>
<style scoped>
.errPage {
  margin: 20px 0 0px;
}

.errPage .err-tip {
  margin: auto;
  min-height: 650px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.errPage .err-tip ul {
  margin: 10px 0 0 35px;
  padding: 0;
  list-style: none;
}

.errPage .err-tip ul .err-title {
  margin-bottom: 10px;
  font-size: 16px;
}

.errPage .err-tip ul li {
  margin: 8px;
  font-size: 14px;
  color: gray;
}

.errPage .err-tip ul li span {
  font-size: 14px;
}

.errPage .back-btn {
  margin-top: 24px;
  padding: 0 32px;
}</style>