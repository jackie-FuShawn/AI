package com.example.mall.service;

import com.example.mall.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 商品内存仓储与演示数据初始化。
 */
@Service
public class ProductService {

    private final Map<Long, Product> productStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @PostConstruct
    public void initSampleData() {
        createSample("iPhone 16 Pro", "灵动岛，全新影像系统，钛金属设计。", "/images/iphone16-pro.jpg", new BigDecimal("8999"));
        createSample("MacBook Pro 14", "M3 Pro 芯片，强劲性能与续航。", "/images/macbook-pro-14.jpg", new BigDecimal("15999"));
        createSample("Apple Watch Ultra2", "探险级腕上伙伴，更亮更强。", "/images/apple-watch-ultra.jpg", new BigDecimal("6299"));

        createSample("Vision TV Pro 120\"", "Mini-LED 旗舰，120 英寸巨幕，120Hz 高刷，杜比视界 IQ。", "/images/tv-vision-pro-120.jpg",
                new BigDecimal("9999"));
        createSample("Vision TV Pro 85\"", "Mini-LED 旗舰，85 英寸沉浸大屏，120Hz 高刷，杜比视界。", "/images/tv-vision-pro-85.jpg",
                new BigDecimal("7999"));
        createSample("Vision TV Pro 75\"", "Mini-LED 旗舰，75 英寸私享影院，120Hz 高刷。", "/images/tv-vision-pro-75.jpg",
                new BigDecimal("6499"));

        createSample("Vision TV Air 65\"", "4K 超清全面屏，MEMC 运动补偿，智能远场语音。", "/images/tv-vision-air-65.jpg",
                new BigDecimal("3999"));
        createSample("Vision TV Air 55\"", "4K 超清全面屏，120Hz 高刷，杜比音效。", "/images/tv-vision-air-55.jpg",
                new BigDecimal("2999"));

        createSample("Vision TV Lite 50\"", "4K 高清，金属全面屏，智能语音遥控。", "/images/tv-vision-lite-50.jpg",
                new BigDecimal("1999"));
        createSample("Vision TV Lite 43\"", "高清全面屏，简约设计，年轻人的第一台电视。", "/images/tv-vision-lite-43.jpg",
                new BigDecimal("1299"));
        createSample("Vision TV Lite 32\"", "高清显示，小巧精致，卧室首选。", "/images/tv-vision-lite-32.jpg",
                new BigDecimal("999"));
    }

    private void createSample(String name, String desc, String imageUrl, BigDecimal price) {
        Product product = new Product();
        product.setId(idGenerator.getAndIncrement());
        product.setName(name);
        product.setDescription(desc);
        product.setImageUrl(imageUrl);
        product.setPrice(price);
        product.setAvailable(true);
        productStore.put(product.getId(), product);
    }

    /**
     * 商品列表；{@code keyword} 非空时在名称、描述中不区分大小写模糊匹配。
     */
    public List<Product> listAll(String keyword) {
        List<Product> all = new ArrayList<>(productStore.values());
        if (keyword == null || keyword.isBlank()) {
            return Collections.unmodifiableList(all);
        }
        String k = keyword.trim().toLowerCase(Locale.ROOT);
        List<Product> filtered = all.stream()
                .filter(p -> matchesKeyword(p, k))
                .toList();
        return Collections.unmodifiableList(new ArrayList<>(filtered));
    }

    private boolean matchesKeyword(Product p, String keywordLower) {
        String name = p.getName() != null ? p.getName().toLowerCase(Locale.ROOT) : "";
        String desc = p.getDescription() != null ? p.getDescription().toLowerCase(Locale.ROOT) : "";
        return name.contains(keywordLower) || desc.contains(keywordLower);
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
