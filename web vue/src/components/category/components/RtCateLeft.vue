<template>
    <van-sidebar v-model="active" @change="onChange">
        <van-sidebar-item 
            v-for="(item, key) in items" 
            :key="key" 
            :title="item.name" 
        />
    </van-sidebar>
</template>
<script>
import { ref, watch } from 'vue'

export default {
    props: ["items", "loading"],
    setup(props, { emit }) {
        const active = ref(0)
        
        // 监听items变化，重置active
        watch(() => props.items, (newItems) => {
            if (newItems && newItems.length > 0) {
                active.value = 0
                emit('onChange', newItems[0].id)
            }
        }, { immediate: true })
        
        const onChange = (idx) => {
            if (props.items && props.items[idx]) {
                emit('onChange', props.items[idx].id)
            }
        }
        
        return {
            active,
            onChange
        }
    }
}
</script>
