package org.skypro.skyshop.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SearchServiceTest {
    @Mock
    private StorageService storageService;
    @InjectMocks
    private SearchService searchService;

    private Product createTestProduct(UUID id, String name) {
        return new SimpleProduct(id, name, 1000);
    }

    private Article createTestArticle(UUID id, String title, String text) {
        return new Article(id, title, text);
    }

    @Test
    @DisplayName("Поиск в случае отсутствия объектов в StorageService")
    void search_WhenStorageEmpty_ReturnsEmptyList() {
        when(storageService.getAllSearchable()).thenReturn(Collections.emptyList());
        Collection<SearchResult> results = searchService.search("велосипед");
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Поиск null отправляет пустой лист")
    void search_WithNullPattern_ReturnsEmptyList() {
        Collection<SearchResult> results = searchService.search(null);
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Поиск в случае, если объекты в StorageService есть, но нет подходящего")
    void search_WhenNoMatchingItems_ReturnsEmptyList() {
        UUID productId = UUID.randomUUID();
        Product testProduct = createTestProduct(productId, "Test Product");
        UUID articleId = UUID.randomUUID();
        Article testArticle = createTestArticle(articleId, "Test title", "Test text");
        List<Searchable> allSearchable = new ArrayList<>();
        allSearchable.add(testProduct);
        allSearchable.add(testArticle);
        when(storageService.getAllSearchable()).thenReturn(allSearchable);
        Collection<SearchResult> results = searchService.search("велосипед");
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Поиск, когда есть подходящий продукт StorageService")
    void search_WhenProductMatches_ReturnsSearchResult() {
        UUID bikeId = UUID.randomUUID();
        Product bike = createTestProduct(bikeId, "Велосипед");
        when(storageService.getAllSearchable()).thenReturn(Collections.singletonList(bike));
        Collection<SearchResult> results = searchService.search("велосипед");
        assertThat(results).hasSize(1).extracting(SearchResult::getName).contains("Велосипед");
    }

    @Test
    @DisplayName("Поиск, когда есть подходящая статья StorageService")
    void search_WhenArticleMatches_ReturnsSearchResult() {
        UUID bikeArticleId = UUID.randomUUID();
        Article bike = createTestArticle(bikeArticleId, "Как выбрать велосипед", "Перед покупкой обратите внимание на количество скоростей и качество материалов");
        when(storageService.getAllSearchable()).thenReturn(Collections.singletonList(bike));
        Collection<SearchResult> results = searchService.search("велосипед");
        assertThat(results).hasSize(1).extracting(SearchResult::getName).allSatisfy(term -> assertThat(term).contains("велосипед"));
    }

    @Test
    @DisplayName("Проверка поиска, нечувствительного к регистру")
    void search_CaseInsensitive_FindsAllMatches() {
        UUID bikeId = UUID.randomUUID();
        Product bike = createTestProduct(bikeId, "ВЕЛОСИПЕД");
        UUID bike2Id = UUID.randomUUID();
        Product bike2 = createTestProduct(bike2Id, "Велосипед");
        UUID bikeArticleId = UUID.randomUUID();
        Article bikeArticle = createTestArticle(bikeArticleId, "Как выбрать велосипед", "Перед покупкой обратите внимание на количество скоростей и качество материалов");
        List<Searchable> allSearchable = Arrays.asList(bike, bike2, bikeArticle);
        when(storageService.getAllSearchable()).thenReturn(allSearchable);
        Collection<SearchResult> results = searchService.search("велосипед");
        assertThat(results).hasSize(3);
    }
}
