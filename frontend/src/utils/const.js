export const PAGE_SIZE = 10

/** 单据状态：0 草稿 1 待审核 2 已完成 3 已作废 */
export const ORDER_STATUS_TEXT = {
  0: '草稿',
  1: '待审核',
  2: '已完成',
  3: '已作废'
}

export const UNIT_OPTIONS = [
  { itemValue: '1', itemText: '件' },
  { itemValue: '2', itemText: '箱' },
  { itemValue: '3', itemText: '千克' },
  { itemValue: '4', itemText: '米' }
]

export const INBOUND_TYPE_OPTIONS = [
  { itemValue: '1', itemText: '采购入库' },
  { itemValue: '2', itemText: '退货入库' },
  { itemValue: '3', itemText: '调拨入库' }
]

export const OUTBOUND_TYPE_OPTIONS = [
  { itemValue: '1', itemText: '销售出库' },
  { itemValue: '2', itemText: '领用出库' },
  { itemValue: '3', itemText: '调拨出库' }
]
