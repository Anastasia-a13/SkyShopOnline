package org.skypro.skyshop.service;

import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.DiscountProduct;
import org.skypro.skyshop.model.product.FixPriceProduct;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;
import org.skypro.skyshop.model.search.Searchable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StorageService {
    private final Map<UUID, Product> products;
    private final Map<UUID, Article> articles;

    public StorageService() {
        this.products = new HashMap<>();
        this.articles = new HashMap<>();
        createTestData();
    }

    private void createTestData() {
        products.put(UUID.randomUUID(), new DiscountProduct(UUID.randomUUID(), "Велосипед", 25990, 30));
        products.put(UUID.randomUUID(), new SimpleProduct(UUID.randomUUID(), "Коньки", 7990));
        products.put(UUID.randomUUID(), new FixPriceProduct(UUID.randomUUID(), "Мяч"));
        products.put(UUID.randomUUID(), new SimpleProduct(UUID.randomUUID(), "Гантель", 890));
        products.put(UUID.randomUUID(), new DiscountProduct(UUID.randomUUID(), "Штанга", 11990, 15));
        products.put(UUID.randomUUID(), new SimpleProduct(UUID.randomUUID(), "Ракетка", 3890));
        articles.put(UUID.randomUUID(), new Article(UUID.randomUUID(), "Как выбрать велосипед", "Перед покупкой обратите внимание на количество скоростей и качество материалов"));
        articles.put(UUID.randomUUID(), new Article(UUID.randomUUID(), "Мячи: какие виды бывают", "В продаж можно встретить баскетбольные, теннисные, футбольные и много других видов мячей"));
        articles.put(UUID.randomUUID(), new Article(UUID.randomUUID(), "Скидка на штанги!", "Весь декабрь штанга будет продаваться со скидкой -15%"));
    }

    public Collection<Product> getAllProducts() {
        return products.values();
    }

    public Collection<Article> getAllArticles() {
        return articles.values();
    }

    public Collection<Searchable> getAllSearchable() {
        List<Searchable> all = new ArrayList<>();
        all.addAll(products.values());
        all.addAll(articles.values());
        return all;
    }

    public Optional<Product> getProductById(UUID id) {
        return Optional.ofNullable(products.get(id));
    }
}