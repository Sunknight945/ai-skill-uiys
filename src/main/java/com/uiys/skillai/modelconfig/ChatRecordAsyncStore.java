package com.uiys.skillai.modelconfig;

import com.google.common.collect.Lists;
import com.uiys.skillai.service.ICustomerChatRecordService;
import com.uiys.skillai.entity.CustomerChatRecord;
import com.uiys.skillai.entity.vo.CustomerChatRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ChatRecordAsyncStore {

    private final ICustomerChatRecordService customerChatRecordService;

    public ChatRecordAsyncStore(ICustomerChatRecordService customerChatRecordService) {
        this.customerChatRecordService = customerChatRecordService;
    }

    @Async
    public void saveAsync(CustomerChatRecord record) {
        try {
            CustomerChatRecordVO customerChatRecordVO = CustomerChatRecordVO.fromEntity(record);
            customerChatRecordService.batchCreate(Lists.newArrayList(customerChatRecordVO));
        } catch (Exception e) {
            log.error("异步保存对话记录失败", e);
        }
    }
}