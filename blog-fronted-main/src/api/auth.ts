import request from './request';

// 修改点1：登录请求不需要传 role，只需用户名和密码
export interface LoginData {
  username: string;
  password: string;
}

// 修改点2：补全后端返回的用户信息结构，添加 username 和 role
export interface LoginResponse {
  success: boolean;
  message?: string;
  user?: {
    id: number;
    username: string;
    role: string; // 后端 Role 枚举会序列化为字符串 (user/admin)
  };
}

// 用户登录
export function login(data: LoginData): Promise<LoginResponse> {
  return request({
    url: '/login',
    method: 'post',
    data
  });
}