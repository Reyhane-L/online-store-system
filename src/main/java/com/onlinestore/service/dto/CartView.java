package com.onlinestore.service.dto;

import com.onlinestore.model.cart.Cart;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.util.List;

/**
 * Cart for display with the system-calculated total (BR-28).
 *
 * @param cartId     cart identifier
 * @param items      rows
 * @param totalPrice total of all rows
 * @param itemCount  number of rows
 * @param empty      whether the cart has no rows
 */
public record CartView(Id<Cart> cartId, List<CartItemView> items, Money totalPrice,
                       int itemCount, boolean empty) {
}
