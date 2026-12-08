package com.bankresolve.model;
import java.math.BigDecimal;
import java.time.LocalDate;
public class Complaint {
    private int categoryId; private String title, description, txnRef, documentPath, priority; private BigDecimal amount; private LocalDate txnDate;
    public int getCategoryId(){return categoryId;} public void setCategoryId(int v){categoryId=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getTxnRef(){return txnRef;} public void setTxnRef(String v){txnRef=v;}
    public String getDocumentPath(){return documentPath;} public void setDocumentPath(String v){documentPath=v;}
    public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public LocalDate getTxnDate(){return txnDate;} public void setTxnDate(LocalDate v){txnDate=v;}
}
