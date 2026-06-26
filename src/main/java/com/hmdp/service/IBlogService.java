package com.hmdp.service;

import com.hmdp.dto.Result;
import com.hmdp.dto.ScrollResult;
import com.hmdp.entity.Blog;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IBlogService extends IService<Blog> {

    Result queryBlogById(Long id);

    Result likeBlog(Long id);

    Result queryLikeList(Long id);

    Result queryHotBlog(Integer current);

    Result queryBlogByUserId(Long userId, Integer current);

    Result queryMyBlog(Integer current);

    Result queryBlogOfFollow(Long max, Integer offset);
}