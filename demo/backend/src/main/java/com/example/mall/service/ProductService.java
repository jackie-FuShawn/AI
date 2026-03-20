package com.example.mall.service;

import com.example.mall.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final Map<Long, Product> productStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @PostConstruct
    public void initSampleData() {
        // 一些类似苹果官网风格的商品数据
        createSample("iPhone 16 Pro", "灵动岛，全新影像系统，钛金属设计。", "/images/iphone16-pro.jpg", new BigDecimal("8999"));
        createSample("MacBook Pro 14", "M3 Pro 芯片，强劲性能与续航。", "/images/macbook-pro-14.jpg", new BigDecimal("15999"));
        createSample("Apple Watch Ultra2", "探险级腕上伙伴，更亮更强。", "/images/apple-watch-ultra.jpg", new BigDecimal("6299"));
    }

    private void createSample(String name, String desc, String imageUrl, BigDecimal price) {
        Product p = new Product();
        p.setId(idGenerator.getAndIncrement());
        p.setName(name);
        p.setDescription(desc);
        p.setImageUrl(imageUrl);
        p.setPrice(price);
        p.setAvailable(true);
        productStore.put(p.getId(), p);
    }

    public List<Product> listAll() {
        return Collections.unmodifiableList(new ArrayList<>(productStore.values()));
    }

    public Product getById(Long id) {
        return productStore.get(id);
    }

    public Product create(Product product) {
        long id = idGenerator.getAndIncrement();
        product.setId(id);
        productStore.put(id, product);
        return product;
    }

    public Product update(Long id, Product update) {
        Product existing = productStore.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(update.getName());
        existing.setDescription(update.getDescription());
        existing.setImageUrl(update.getImageUrl());
        existing.setPrice(update.getPrice());
        existing.setAvailable(update.isAvailable());
        return existing;
    }

    public void delete(Long id) {
        productStore.remove(id);
    }
}

