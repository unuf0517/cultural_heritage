package com.culturalheritage.mapper;

import com.culturalheritage.entity.Product;
import com.culturalheritage.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/** 商品分类、商品、审核和库存的持久化访问。 */
@Mapper
public interface ProductAdminMapper {
    List<ProductCategory> findActiveCategories();

    List<ProductCategory> findCategories(@Param("name") String name, @Param("status") Integer status,
                                         @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countCategories(@Param("name") String name, @Param("status") Integer status);

    ProductCategory findCategoryById(@Param("id") long id);

    ProductCategory findCategoryByName(@Param("name") String name);

    List<ProductCategory> findCategoriesByIds(@Param("ids") Collection<Long> ids);

    int insertCategory(ProductCategory category);

    int updateCategory(ProductCategory category);

    int updateCategoryStatus(@Param("id") long id, @Param("status") int status);

    int softDeleteCategory(@Param("id") long id);

    List<Product> findProducts(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                               @Param("status") Integer status, @Param("auditStatus") Integer auditStatus,
                               @Param("minStock") Integer minStock, @Param("maxStock") Integer maxStock,
                               @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countProducts(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                       @Param("status") Integer status, @Param("auditStatus") Integer auditStatus,
                       @Param("minStock") Integer minStock, @Param("maxStock") Integer maxStock);

    Product findProductById(@Param("id") long id);

    Product lockProductById(@Param("id") long id);

    List<Product> findProductsByIds(@Param("ids") Collection<Long> ids);

    int insertProduct(Product product);

    int updateProduct(Product product);

    int updateProductStatus(@Param("id") long id, @Param("status") int status);

    int auditProduct(@Param("id") long id, @Param("auditStatus") int auditStatus,
                     @Param("auditRemark") String auditRemark);

    int updateProductStock(@Param("id") long id, @Param("stock") int stock);

    int softDeleteProduct(@Param("id") long id);
}
