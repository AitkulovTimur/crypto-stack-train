package com.study.cfa.order.service.persistence;

import com.study.cfa.order.service.persistence.entity.OrderEntity;
import com.study.cfa.order.service.persistence.entity.OutboxEventEntity;
import com.study.cfa.order.service.persistence.repository.OrderRepository;
import com.study.cfa.order.service.persistence.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderPersistenceService {
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public void saveOrderAndPushToOutbox(
            OrderEntity orderEntity,
            OutboxEventEntity outboxEventEntity
    ) {
        //выполняем в 1 транзе, если вставка ордера упала, то и ивент не вставляется и не будет вычитан
        orderRepository.save(orderEntity);
        outboxEventRepository.save(outboxEventEntity);

        //для моментального чека constraint
        outboxEventRepository.flush();
    }
}
