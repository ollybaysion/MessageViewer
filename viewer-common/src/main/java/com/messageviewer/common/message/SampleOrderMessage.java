package com.messageviewer.common.message;

import com.messageviewer.common.command.CommandType;

public class SampleOrderMessage extends BaseMessage {

    private long orderId;
    private String customerName;
    private double amount;
    private String itemDescription;

    public SampleOrderMessage() {
    }

    public SampleOrderMessage(CommandType commandType, String sourceService, String targetService,
                               long orderId, String customerName, double amount, String itemDescription) {
        super(commandType, sourceService, targetService);
        this.orderId = orderId;
        this.customerName = customerName;
        this.amount = amount;
        this.itemDescription = itemDescription;
    }

    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getItemDescription() { return itemDescription; }
    public void setItemDescription(String itemDescription) { this.itemDescription = itemDescription; }
}
