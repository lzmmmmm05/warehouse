import request from './request'

const goodsApi = {
  list: (params) => request.get('/goods/list', { params }),
  get: (id) => request.get('/goods/get', { params: { id } }),
  add: (data) => request.post('/goods/add', data),
  update: (data) => request.post('/goods/update', data),
  remove: (id) => request.post('/goods/delete', { id }),
  /** 上传图片：form-data，字段名 file（后端 UploadUtil.save(req,"file","goods")） */
  upload: (formData) =>
    request.post('/goods/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

export default goodsApi