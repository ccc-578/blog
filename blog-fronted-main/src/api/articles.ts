import request from './request';

export interface Article {
  id: number;
  title: string;
  content: string;
  authorId: number;
  createdAt: string;
  updatedAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  articles?: T[];
}

// 获取所有文章
export function getAllArticles(): Promise<ApiResponse<Article[]>> {
  return request({
    url: '/articles',
    method: 'get'
  });
}

// 根据作者ID获取文章
export function getArticlesByAuthorId(authorId: number): Promise<ApiResponse<Article[]>> {
  return request({
    url: '/articles',
    method: 'get',
    params: { authorId }
  });
}

// 根据标题搜索文章
export function searchArticlesByTitle(title: string): Promise<ApiResponse<Article[]>> {
  return request({
    url: '/articles',
    method: 'get',
    params: { title }
  });
}

// 获取单个文章
export function getArticleById(id: number): Promise<ApiResponse<Article>> {
  return request({
    url: `/articles/${id}`,
    method: 'get'
  });
}

// 添加文章
export function addArticle(data: Omit<Article, 'id' | 'createdAt' | 'updatedAt'>): Promise<ApiResponse<Article>> {
  return request({
    url: '/articles',
    method: 'post',
    data
  });
}

// 更新文章
export function updateArticle(id: number, data: Partial<Article>): Promise<ApiResponse<Article>> {
  return request({
    url: `/articles/${id}`,
    method: 'put',
    data
  });
}

// 删除文章
export function deleteArticle(id: number): Promise<ApiResponse<void>> {
  return request({
    url: `/articles/${id}`,
    method: 'delete'
  });
}
