package com.abc.shop_backend.controller;

import com.abc.shop_backend.entity.Product;
import com.abc.shop_backend.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductRepository productRepository;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ProductController(ProductRepository productRepository, JdbcTemplate jdbcTemplate) {
        this.productRepository = productRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // 测试数据库连接
    @GetMapping("/test-connection")
    public String testConnection() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            logger.info("数据库连接测试成功");
            return "数据库连接成功！";
        } catch (Exception e) {
            logger.error("数据库连接测试失败", e);
            return "数据库连接失败：" + e.getMessage();
        }
    }

    // 测试控制器映射
    @GetMapping("/test")
    public String testController() {
        logger.info("控制器测试端点被调用");
        return "ProductController 工作正常！";
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        try {
            logger.info("获取所有商品请求");
            List<Product> products = productRepository.findAll();
            logger.info("成功获取 {} 个商品", products.size());
            return new ResponseEntity<>(products, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("获取商品列表时发生错误", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") Long id) {
        try {
            logger.info("根据ID获取商品请求: {}", id);
            Optional<Product> productData = productRepository.findById(id);

            if (productData.isPresent()) {
                logger.info("找到ID为 {} 的商品", id);
                return new ResponseEntity<>(productData.get(), HttpStatus.OK);
            } else {
                logger.warn("未找到ID为 {} 的商品", id);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("根据ID获取商品时发生错误", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        try {
            logger.info("创建商品请求: {}", product);

            // 验证必要字段
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                logger.warn("创建商品失败: 商品名称为空");
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            if (product.getPrice() == null || product.getPrice() <= 0) {
                logger.warn("创建商品失败: 价格无效");
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            if (product.getStock() == null || product.getStock() < 0) {
                logger.warn("创建商品失败: 库存无效");
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }

            Product savedProduct = productRepository.save(product);
            logger.info("商品创建成功: {}", savedProduct);
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("创建商品时发生错误", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") Long id, @RequestBody Product product) {
        try {
            logger.info("更新商品请求: ID={}, 数据={}", id, product);
            Optional<Product> productData = productRepository.findById(id);

            if (productData.isPresent()) {
                Product existingProduct = productData.get();

                // 更新字段
                if (product.getName() != null) {
                    existingProduct.setName(product.getName());
                }
                if (product.getDescription() != null) {
                    existingProduct.setDescription(product.getDescription());
                }
                if (product.getPrice() != null && product.getPrice() > 0) {
                    existingProduct.setPrice(product.getPrice());
                }
                if (product.getStock() != null && product.getStock() >= 0) {
                    existingProduct.setStock(product.getStock());
                }

                Product updatedProduct = productRepository.save(existingProduct);
                logger.info("商品更新成功: {}", updatedProduct);
                return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
            } else {
                logger.warn("更新商品失败: 未找到ID为 {} 的商品", id);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("更新商品时发生错误", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteProduct(@PathVariable("id") Long id) {
        try {
            logger.info("删除商品请求: ID={}", id);
            if (productRepository.existsById(id)) {
                productRepository.deleteById(id);
                logger.info("商品删除成功: ID={}", id);
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                logger.warn("删除商品失败: 未找到ID为 {} 的商品", id);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("删除商品时发生错误", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 在 ProductController 中添加
    @GetMapping("/test-public")
    public String testPublicAccess() {
        return "公共访问测试成功！";
    }
}