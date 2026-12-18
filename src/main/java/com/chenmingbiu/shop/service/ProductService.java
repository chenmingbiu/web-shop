package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.CategoryDao;
import com.chenmingbiu.shop.dao.ProductDao;
import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.PageResult;
import com.chenmingbiu.shop.model.Product;
import com.chenmingbiu.shop.model.ProductQuery;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品业务：前台浏览/查询（只展示上架商品）、后台目录管理（新增/修改/删除/上下架）。
 */
@Service
public class ProductService {

    public static final int SHOP_PAGE_SIZE = 9;
    public static final int ADMIN_PAGE_SIZE = 10;

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public ProductService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    /** 前台查询：固定只查上架商品 */
    public PageResult<Product> searchForShop(ProductQuery query) {
        query.setStatus("on_sale");
        return doSearch(query, SHOP_PAGE_SIZE);
    }

    /** 后台查询：可按状态筛选（不限 / 上架 / 下架） */
    public PageResult<Product> searchForAdmin(ProductQuery query) {
        String status = query.getStatus();
        if (!"on_sale".equals(status) && !"off_sale".equals(status)) {
            query.setStatus(null);
        }
        return doSearch(query, ADMIN_PAGE_SIZE);
    }

    /** 分页查询公共逻辑：先计数、页码收敛后查当前页 */
    private PageResult<Product> doSearch(ProductQuery query, int pageSize) {
        query.setPageSize(pageSize);
        long total = productDao.count(query);
        int totalPages = total == 0 ? 1 : (int) ((total + pageSize - 1) / pageSize);
        query.setPage(Math.min(Math.max(1, query.getPage()), totalPages));
        List<Product> items = productDao.search(query);
        return new PageResult<>(items, total, query.getPage(), pageSize);
    }

    /** 前台详情：只允许看上架商品 */
    public Product getOnSale(long id) {
        Product p = productDao.findById(id).orElseThrow(() -> new BusinessException("商品不存在"));
        if (!p.isOnSale()) {
            throw new BusinessException("商品已下架");
        }
        return p;
    }

    /** 按 ID 取商品（管理端用，不存在抛业务异常） */
    public Product getById(long id) {
        return productDao.findById(id).orElseThrow(() -> new BusinessException("商品不存在"));
    }

    /** 新增商品（校验后写库） */
    public void create(Product product) {
        validate(product);
        productDao.insert(product);
    }

    /** 修改：未上传新图时保留原图 */
    public void update(Product product) {
        validate(product);
        Product existing = productDao.findById(product.getId())
                .orElseThrow(() -> new BusinessException("商品不存在"));
        if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
            product.setImageUrl(existing.getImageUrl());
        }
        if (!productDao.update(product)) {
            throw new BusinessException("商品不存在");
        }
    }

    /** 删除商品 */
    public void delete(long id) {
        if (!productDao.deleteById(id)) {
            throw new BusinessException("商品不存在");
        }
    }

    /** 上下架切换 */
    public void updateStatus(long id, String status) {
        if (!"on_sale".equals(status) && !"off_sale".equals(status)) {
            throw new BusinessException("非法的商品状态");
        }
        if (!productDao.updateStatus(id, status)) {
            throw new BusinessException("商品不存在");
        }
    }

    /** 商品字段校验：名称、分类存在、价格/库存非负、状态合法 */
    private void validate(Product p) {
        if (p.getName() == null || p.getName().isBlank()) {
            throw new BusinessException("请输入商品名称");
        }
        p.setName(p.getName().trim());
        if (p.getName().length() > 120) {
            throw new BusinessException("商品名称不能超过 120 个字符");
        }
        if (p.getCategoryId() == null || categoryDao.findById(p.getCategoryId()).isEmpty()) {
            throw new BusinessException("请选择有效的商品分类");
        }
        if (p.getPrice() == null || p.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("价格不能为负数");
        }
        if (p.getStock() < 0) {
            throw new BusinessException("库存不能为负数");
        }
        if (!"on_sale".equals(p.getStatus()) && !"off_sale".equals(p.getStatus())) {
            throw new BusinessException("非法的商品状态");
        }
    }
}
