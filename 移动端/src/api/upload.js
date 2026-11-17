import { baseURL } from '@/config/env.js'
import { getToken } from '@/utils/storage.js'

export const uploadFile = (filePath) => {
  return new Promise((resolve, reject) => {
    const token = getToken()
    
    uni.uploadFile({
      url: baseURL + 'upload',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': `Bearer ${token}`
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            resolve(data)
          } else {
            reject(new Error(data.message || '上传失败'))
          }
        } else {
          reject(new Error('上传失败'))
        }
      },
      fail: (err) => {
        reject(new Error('网络请求失败'))
      }
    })
  })
}

export const uploadFiles = (filePaths) => {
  return Promise.all(filePaths.map(path => uploadFile(path)))
}

export const chooseAndUploadImage = (count = 1) => {
  return new Promise((resolve, reject) => {
    uni.chooseImage({
      count: count,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: async (res) => {
        try {
          const results = await uploadFiles(res.tempFilePaths)
          resolve(results)
        } catch (e) {
          reject(e)
        }
      },
      fail: (err) => {
        reject(new Error('选择图片失败'))
      }
    })
  })
}

export default {
  uploadFile,
  uploadFiles,
  chooseAndUploadImage
}
