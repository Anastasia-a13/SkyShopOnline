package org.skypro.skyshop.service;

import org.skypro.skyshop.exeption.NoSuchProductException;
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
        UUID bikeId = UUID.randomUUID();
        products.put(bikeId, new DiscountProduct(bikeId, "Велосипед", 25990, 30));
        UUID skatesId = UUID.randomUUID();
        products.put(skatesId, new SimpleProduct(skatesId, "Коньки", 7990));
        UUID ballId = UUID.randomUUID();
        products.put(ballId, new FixPriceProduct(ballId, "Мяч"));
        UUID dumbbellId = UUID.randomUUID();
        products.put(dumbbellId, new SimpleProduct(dumbbellId, "Гантель", 890));
        UUID barbellId = UUID.randomUUID();
        products.put(barbellId, new DiscountProduct(barbellId, "Штанга", 11990, 15));
        UUID racketId = UUID.randomUUID();
        products.put(racketId, new SimpleProduct(racketId, "Ракетка", 3890));
        UUID bikeArticleId = UUID.randomUUID();
        articles.put(bikeArticleId, new Article(bikeArticleId, "Как выбрать велосипед", "Перед покупкой обратите внимание на количество скоростей и качество материалов"));
        UUID ballArticleId = UUID.randomUUID();
        articles.put(ballArticleId, new Article(ballArticleId, "Мячи: какие виды бывают", "В продаж можно встретить баскетбольные, теннисные, футбольные и много других видов мячей"));
        UUID barbellArticleId = UUID.randomUUID();
        articles.put(barbellArticleId, new Article(barbellArticleId, "Скидка на штанги!", "Весь декабрь штанга будет продаваться со скидкой -15%"));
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

    public Product getProductByIdOrThrow(UUID id) {
        return getProductById(id)
                .orElseThrow(() -> new NoSuchProductException("Товар с ID " + id + " не найден"));
    }
}