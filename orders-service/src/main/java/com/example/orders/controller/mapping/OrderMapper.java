package com.example.orders.controller.mapping;

import java.math.BigDecimal;
import java.util.List;

import com.example.orders.controller.dto.OrderRequest;
import com.example.orders.controller.dto.OrderResponse;
import com.example.orders.domain.PricedOrder;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Translates between the API and the domain. MapStruct writes the implementation during the build. */
@Mapper(componentModel = "spring")
public interface OrderMapper {

    default OrderResponse toResponse(PricedOrder priced) {
        return toResponse(priced.order(), priced.total());
    }

    @Mapping(target = "total", source = "total")
    OrderResponse toResponse(OrderEntity order, BigDecimal total);

    List<OrderLineEntity> toLines(List<OrderRequest.Line> lines);

    default OrderLineEntity toLine(OrderRequest.Line line) {
        return new OrderLineEntity(line.sku(), line.product(), line.category(), line.quantity(), line.unitPrice());
    }
}
