import request from './request';

export interface AIQueryRequest {
  query: string;
}

export interface AIQueryResponse {
  success: boolean;
  result?: string;
  error?: string;
}

// AI助手API服务
export default {
  /**
   * 通过自然语言查询与数据库交互
   * @param query - 用户的自然语言查询
   * @returns 返回API响应
   */
  queryDatabase(query: string): Promise<AIQueryResponse> {
    return request({
      url: '/ai/query',
      method: 'post',
      data: {
        query
      }
    });
  }
};
