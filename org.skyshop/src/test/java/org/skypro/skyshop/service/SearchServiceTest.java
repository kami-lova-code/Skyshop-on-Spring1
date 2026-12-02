package org.skypro.skyshop.service;


import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.model.SearchResult;
import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.SimpleProduct;


import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(MockitoExtension.class)
public class SearchServiceTest {
    @Mock
    private StorageService storageService;

    @InjectMocks
    private SearchService searchService;


    private SimpleProduct createProduct(String name) {
        return new SimpleProduct(UUID.randomUUID(), name, 100.0, false);
    }

    private Article createArticle(String title, String content) {
        return new Article(UUID.randomUUID(), title, content, "guide");
    }


    @Test
    @DisplayName("Поиск при пустом хранилище возвращает пустой список")
    void search_whenStorageEmpty_ReturnsEmptyList() {
        when(storageService.getAllSearchable()).thenReturn(Collections.emptyList());

        List<SearchResult> results = searchService.search("Test");

        assertThat(results).isEmpty();
    }


    @Test
    @DisplayName("Поиск при непустом хранилище без совпадений возвращает пустой список")
    void search_whenNoMatches_ReturnsEmptyList() {
        when(storageService.getAllSearchable()).thenReturn(List.of(
                createProduct("Apple"),
                createArticle("How to shop", "Read this first")
        ));

        List<SearchResult> results = searchService.search("NonExistent");

        assertThat(results).isEmpty();
    }


    @Test
    @DisplayName("Поиск находит подходящий объект по названию")
    void search_whenMatchExists_ReturnsOneResult() {
        when(storageService.getAllSearchable()).thenReturn(List.of(
                createProduct("Test Product")));
        List<SearchResult> results = searchService.search("Test");
        assertThat(results).hasSize(1);
        assertEquals("Test Product", results.get(0).getName());
        assertEquals("product", results.get(0).getContentType());
    }


    @Test
    @DisplayName("Поиск находит статью по фразе из её содержания")
    void  search_whenArticleContentMatches_ReturnsArticle() {
        when(storageService.getAllSearchable()).thenReturn(List.of(
                createArticle("Gardening", "Apples are great and sweet")));
        List<SearchResult> results = searchService.search("sweet");
        assertThat(results).hasSize(1);
        assertEquals("article", results.get(0).getContentType());
    }


    @Test
    @DisplayName("Поиск с пустым запросом возвращает пустой список без обращения к хранилищу")
    void search_whenPatternBlank_ReturnsEmptyList() {
        List<SearchResult> results = searchService.search("   ");
        assertThat(results).isEmpty();
        verifyNoMoreInteractions(storageService);
    }


}
