import request from './request'

export function login(data) {
  return request.post('/user/login', data)
}

export function register(data) {
  return request.post('/user/register', data)
}

export function getUserInfo(id) {
  return request.get('/user/info', { params: { id } })
}

export function addUser(data) {
  return request.post('/user/add', data)
}

export function updateUser(data) {
  return request.post('/user/update', data)
}

export function deleteUser(id) {
  return request.post('/user/delete', null, { params: { id } })
}

export function getUserList() {
  return request.get('/user/list')
}

export function getUserNames() {
  return request.get('/user/names')
}