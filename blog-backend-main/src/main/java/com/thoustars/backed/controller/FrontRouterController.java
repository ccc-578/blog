package com.thoustars.backed.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 前端路由控制器，用于处理SPA路由刷新问题
 * 将所有非API请求转发到index.html，让前端路由接管
 */
@Controller
public class FrontRouterController {

    /**
     * 处理前端路由，将所有非API请求和非静态资源请求转发到index.html
     * 这样可以支持前端History路由模式下的页面刷新
     * 排除/api/*、/assets/*、/static/*等路径，确保API和静态资源正常访问
     *
     * @return index.html视图
     */
    @RequestMapping(value = {"/", 
            "/login", 
            "/register", 
            "/dashboard", 
            "/profile", 
            "/user/**", 
            "/article/**", 
            "/about", 
            "/contact", 
            "/home", 
            "/admin/**"})
    public String routeToFrontend() {
        // 将前端路由请求映射到index.html，让前端JavaScript处理路由逻辑
        return "forward:/index.html";
    }
}