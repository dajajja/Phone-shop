<template>
  <rt-header />
  <rt-swipe />
  <rt-nav />
  <rt-ad-prod />
  <rt-suggest />
</template>
 
<script>
import RtHeader from "./index/RtHeader.vue";
import RtSwipe from "./index/RtSwipe.vue";
import RtNav from "./index/RtNav.vue";
import RtAdProd from "./index/RtAdProd.vue";
import RtSuggest from "./index/RtSuggest.vue";

export default {
  name: 'RtHome',
  components: {
    RtHeader,
    RtSwipe,
    RtNav,
    RtAdProd,
    RtSuggest
  }
}
</script>
 
<style></style>
 