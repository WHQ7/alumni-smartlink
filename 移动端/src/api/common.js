import { get, post } from '@/utils/request.js'

export const getColleges = () => {
  return get('posts/colleges')
}

export const getLocations = () => {
  return get('posts/locations')
}

export const getCategories = () => {
  return get('categories')
}

export const getUniversities = () => {
  return get('universities-majors/universities')
}

export const getMajors = () => {
  return get('universities-majors/majors')
}

export const suggestTags = (data) => {
  return post('posts/suggest-tags', data)
}

export default {
  getColleges,
  getLocations,
  getCategories,
  getUniversities,
  getMajors,
  suggestTags
}
