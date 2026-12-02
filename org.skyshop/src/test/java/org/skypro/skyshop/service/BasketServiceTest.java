package org.skypro.skyshop.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.data.UserBasket;
import org.skypro.skyshop.model.product.SimpleProduct;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BasketServiceTest {

    @Mock
    private ProductBasket productBasket;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private BasketService basketService;

    @Test
    @DisplayName("Добавление несуществующего товара выбрасывает исключение")
    void addProductToBasket_whenProductNotFound_throwsException() {
        UUID invalidId = UUID.randomUUID();
        when(storageService.getProductById(invalidId)).thenReturn(Optional.empty());

        assertThrows(NoSuchProductException.class,
                () -> basketService.addProductToBasket(invalidId));

        verify(productBasket, never()).add(any());
    }

    @Test
    @DisplayName("Добавление существующего товара вызывает метод add у ProductBasket")
    void addProductToBasket_whenProductExists_CallsAdd() {
        UUID validId = UUID.randomUUID();
        SimpleProduct product = new SimpleProduct(validId, "TestProduct", 100.0, false);
        when(storageService.getProductById(validId)).thenReturn(Optional.of(product));

        basketService.addProductToBasket(validId);

        verify(productBasket, org.mockito.Mockito.times(1)).add(validId);
    }

    @Test
    @DisplayName("Пустая корзина возвращает пустой список элементов и нулевую сумму")
    void getUserBasket_whenBasketEmpty_returnsEmptyBasketWithZeroTotal() {
        when(productBasket.getProducts()).thenReturn(Collections.emptyMap());


        UserBasket userBasket = basketService.getUserBasket();


        assertThat(userBasket.items()).isEmpty();
        assertThat(userBasket.total()).isZero();
    }

    @Test
    @DisplayName("Непустая корзина возвращает товары и корректную сумму")
    void getUserBasket_whenBasketHasProducts_returnsItemsAndTotal() {
        UUID productId = UUID.randomUUID();
        double price = 50.0;
        int quantity = 3;
        SimpleProduct product = new SimpleProduct(productId,"Test Product",price,false);

        when(productBasket.getProducts()).thenReturn(Map.of(productId, quantity));
        when(storageService.getProductById(productId)).thenReturn(Optional.of(product));


        UserBasket userBasket = basketService.getUserBasket();


        assertThat(userBasket.items()).hasSize(1);
        assertThat(userBasket.total()).isEqualTo(price * quantity);

    }

}







