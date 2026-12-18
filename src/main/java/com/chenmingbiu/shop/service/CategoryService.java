package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.CategoryDao;
import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.Category;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类业务：列表、新增、修改、删除（删除前校验分类下没有商品）。
 */
@Service
public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    /** 全部分类（含每类商品数） */
    public List<Category> listAll() {
        return categoryDao.findAll();
    }

    /** 按 ID 取分类，不存在抛业务异常 */
    public Category getById(long id) {
        return categoryDao.findById(id).orElseThrow(() -> new BusinessException("分类不存在"));
    }

    /** 新增分类：名称非空且不重名 */
    public void create(String name, Integer sortOrder) {
        String n = normalizeName(name);
        if (categoryDao.existsByName(n)) {
            throw new BusinessException("已存在同名分类");
        }
        Category c = new Category();
        c.setName(n);
        c.setSortOrder(sortOrder == null ? 0 : sortOrder);
        categoryDao.insert(c);
    }

    /** 修改分类：名称非空且不与其它分类重名 */
    public void update(long id, String name, Integer sortOrder) {
        String n = normalizeName(name);
        if (categoryDao.existsByNameExceptId(n, id)) {
            throw new BusinessException("已存在同名分类");
        }
        Category c = new Category();
        c.setId(id);
        c.setName(n);
        c.setSortOrder(sortOrder == null ? 0 : sortOrder);
        if (!categoryDao.update(c)) {
            throw new BusinessException("分类不存在");
        }
    }

    /** 删除分类：分类下还有商品时拒绝 */
    public void delete(long id) {
        Category category = categoryDao.findById(id).orElseThrow(() -> new BusinessException("分类不存在"));
        long count = category.getProductCount();
        if (count > 0) {
            throw new BusinessException("该分类下还有 " + count + " 件商品，请先调整分类或删除这些商品");
        }
        if (!categoryDao.deleteById(id)) {
            throw new BusinessException("分类不存在");
        }
    }

    /** 校验并规范化分类名称 */
    private static String normalizeName(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) {
            throw new BusinessException("请输入分类名称");
        }
        if (n.length() > 50) {
            throw new BusinessException("分类名称不能超过 50 个字符");
        }
        return n;
    }
}
