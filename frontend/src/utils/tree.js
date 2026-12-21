/** 平铺菜单/分类 → 树，并按层级深度拍平用于表格展示 */
export function buildTree(rows, rootId = 0, idKey = 'id', pidKey = 'parentId') {
  const map = new Map()
  rows.forEach((r) => map.set(r[idKey], { ...r, children: [] }))
  const roots = []
  map.forEach((node) => {
    const parent = map.get(node[pidKey])
    if (node[pidKey] === rootId || !parent) {
      roots.push(node)
    } else {
      parent.children.push(node)
    }
  })
  const sortRec = (arr) => {
    arr.sort((a, b) => (a.sort || 0) - (b.sort || 0) || a[idKey] - b[idKey])
    arr.forEach((n) => sortRec(n.children))
  }
  sortRec(roots)
  return roots
}

/** 树拍平：[{ ...node, depth }]，便于表格缩进显示 */
export function flattenTree(nodes, depth = 0) {
  const out = []
  nodes.forEach((n) => {
    out.push({ ...n, depth })
    if (n.children && n.children.length) {
      out.push(...flattenTree(n.children, depth + 1))
    }
  })
  return out
}

/** 收集某节点的所有子孙 id（删除/授权时用） */
export function collectIds(node) {
  const ids = [node.id]
  ;(node.children || []).forEach((c) => ids.push(...collectIds(c)))
  return ids
}