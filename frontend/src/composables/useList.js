import { ref } from 'vue'

/**
 * 列表页通用逻辑：关键字查询 + 加载（不分页，一次返回全部）。
 * 用法：
 *   const { list, keyword, load, search } = useList(goodsApi)
 *   onMounted(load)
 */
export function useList(api) {
  const list = ref([])
  const loading = ref(false)
  // 必须是 ref：页面用 v-model.trim="keyword"，普通变量改不动，查询条件永远是空
  const keyword = ref('')

  async function load() {
    loading.value = true
    try {
      list.value = (await api.list({ keyword: keyword.value.trim() })) || []
    } catch (e) {
      list.value = []
    } finally {
      loading.value = false
    }
  }

  function search() {
    load()
  }

  return { list, loading, keyword, load, search }
}

export default useList
