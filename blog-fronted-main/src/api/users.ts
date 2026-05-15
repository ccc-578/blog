import request from './request';

export interface User {
  id: number;
  username: string;
  password: string;
  role: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  users?: T[];
}

// 获取所有用户
export function getAllUsers(): Promise<ApiResponse<User[]>> {
  return request({
    url: '/users',
    method: 'get'
  });
}

// 获取单个用户
export function getUserById(id: number): Promise<ApiResponse<User>> {
  return request({
    url: `/users/${id}`,
    method: 'get'
  });
}

// 添加用户
export function addUser(data: Omit<User, 'id'>): Promise<ApiResponse<User>> {
  return request({
    url: '/users',
    method: 'post',
    data
  });
}

// 更新用户
export function updateUser(id: number, data: User): Promise<ApiResponse<User>> {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  });
}

// 删除用户
export function deleteUser(id: number): Promise<ApiResponse<void>> {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  });
}
