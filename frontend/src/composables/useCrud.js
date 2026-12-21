import { reactive, ref } from 'vue'

/**
 * 列表页通用逻辑：分页 + 关键字 + 加载。
 * 用法：
 *   const { list, total, loading, query, load, search, onPage } = useCrud(goodsApi)
 *   onMounted(load)
 */
export function useCrud(api, options = {}) {
  const { pageSize = 10, extraQuery } = options
  const list = ref([])
  const total = ref(0)
  const loading = ref(false)
  const query = reactive({ pageNum: 1, pageSize, keyword: '' })

  async function load() {
    loading.value = true
    try {
      const params = { ...query }
      if (typeof extraQuery === 'function') {
        Object.assign(params, extraQuery())
      }
      const page = await api.list(params)
      list.value = page.list || []
      total.value = page.total || 0
    } catch (e) {
      list.value = []
      total.value = 0
    } finally {
      loading.value = false
    }
  }

  function search() {
    query.pageNum = 1
    load()
  }

  function onPage({ pageNum, pageSize: size }) {
    query.pageNum = pageNum
    query.pageSize = size
    load()
  }

  return { list, total, loading, query, load, search, onPage }
}

export default useCrud