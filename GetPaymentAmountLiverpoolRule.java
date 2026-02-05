/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.transactions.GetPaymentAmountRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreCashConfig;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreTenderConfig;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddCardPaymentLiverpoolOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.ItemsExtend;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GetPaymentAmountLiverpoolRule
/*     */   extends GetPaymentAmountRule
/*     */ {
/*     */   public String doIt(Context context) {
/*  54 */     getPaymentAmount(context);
/*  55 */     return null;
/*     */   }
/*     */   
/*     */   protected void getPaymentAmount(Context context) {
/*  59 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  60 */     DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount");
/*  61 */     boolean isAmountEntered = true;
/*  62 */     if (paymentAmount == null) {
/*  63 */       paymentAmount = ticketLiverpool.getTotalBalance();
/*  64 */       isAmountEntered = false;
/*     */     } 
/*  66 */     String cardPaymentCardType = (String)context.get("cardPaymentCardType");
/*     */     
/*  68 */     if (paymentAmount.lessOrEqual(DecimalNumber.ZERO)) {
/*  69 */       if (!"monedero".equalsIgnoreCase(cardPaymentCardType))
/*  70 */         throw BcBusinessExceptionFactory.create(11324); 
/*  71 */       if (ticketLiverpool.getType().is(TransactionSubtype.RETURN)) {
/*  72 */         throw BcBusinessExceptionFactory.create(11324);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/*  77 */     boolean isAddcardoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddCardPaymentLiverpoolOperation.class.getName()));
/*     */     
/*  79 */     Transaction transaction = (Transaction)context.get("transaction");
/*     */     
/*  81 */     if (isAddcardoperation && transaction != null && transaction instanceof TicketLiverpool) {
/*  82 */       TicketLiverpool ticket = (TicketLiverpool)transaction;
/*  83 */       DecimalNumber transactionTotal = ticket.getTotalBalance();
/*  84 */       boolean confirmPayment = context.getBool("cardPaymentConfirmMessage", false);
/*     */       
/*  86 */       String pinBlock = (String)context.get("pinBlock");
/*     */       
/*  88 */       if (!confirmPayment && pinBlock == null && paymentAmount != null && transactionTotal.less(paymentAmount)) {
/*  89 */         throw BcBusinessExceptionFactory.create(11160);
/*     */       }
/*     */     } 
/*     */     
/*  93 */     context.put("originalPaymentAmount", paymentAmount.newScale());
/*     */     
/*  95 */     StoreTenderConfig tenderConfig = (StoreTenderConfig)context.get("tenderConfig");
/*     */     
/*  97 */     if (tenderConfig instanceof StoreCashConfig) {
/*     */       
/*  99 */       boolean foreignMoney = ((StoreCashConfig)tenderConfig).isForeignCurrency().booleanValue();
/* 100 */       if (foreignMoney) {
/* 101 */         DecimalNumber cotizacion = ((StoreCashConfig)tenderConfig).getForeignCurrencyQuoteFactor();
/*     */ 
/*     */         
/* 104 */         if (cotizacion.lessOrEqual(DecimalNumber.ZERO)) {
/* 105 */           throw BcBusinessExceptionFactory.create(11193);
/*     */         }
/* 107 */         context.put("foreignCurrencyQuoteFactor", cotizacion);
/*     */ 
/*     */         
/* 110 */         context.put("foreignAmount", paymentAmount);
/*     */         
/* 112 */         if (isAmountEntered) {
/* 113 */           DecimalNumber factor = DecimalNumber.ONE;
/* 114 */           factor = factor.newScale(2);
/* 115 */           factor = factor.div(cotizacion, 6);
/* 116 */           paymentAmount = paymentAmount.newScale(2);
/* 117 */           paymentAmount = paymentAmount.mul(factor);
/*     */         } else {
/* 119 */           DecimalNumber bdf = paymentAmount.mul(cotizacion);
/* 120 */           bdf = bdf.newScale(0, 0);
/* 121 */           bdf = bdf.newScale(2);
/* 122 */           paymentAmount = bdf.div(cotizacion);
/* 123 */           paymentAmount = paymentAmount.newScale(2);
/* 124 */           context.put("foreignAmount", bdf);
/*     */         } 
/* 126 */         context.put("paymentAmount", paymentAmount);
/*     */       } 
/*     */     } 
/*     */     
/* 130 */     if (transaction instanceof TicketLiverpool) {
/* 131 */       TicketLiverpool ticket = (TicketLiverpool)transaction;
/* 132 */       if (ticket.is(TransactionSubtypeLiverpool.DEVO_LIVERPOOL_XTEND) && 
/* 133 */         !ticket.getCDPRefoundAvailable().booleanValue() && 
/* 134 */         !ticket.hasPayments()) {
/* 135 */         paymentAmount = ticket.getTotalBalance();
/* 136 */         DecimalNumber percentageDiscount = DecimalNumber.of(getDiscountPercentageXtend(context));
/*     */         
/* 138 */         paymentAmount = paymentAmount.mul(percentageDiscount).div(DecimalNumber.HUNDRED);
/*     */       } 
/*     */     } 
/*     */     
/* 142 */     context.put("paymentAmount", paymentAmount.newScale());
/* 143 */     context.put("isAmountEntered", new Boolean(isAmountEntered));
/*     */   }
/*     */   
/*     */   private String getDiscountPercentageXtend(Context context) {
/* 147 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 148 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 149 */     ItemTicketLiverpool itemTicket = ticket.getNotAnnulledItems().get(0);
/* 150 */     ItemLiverpool item = (ItemLiverpool)itemTicket.getItem();
/*     */     
/* 152 */     List porcentXtend = slo.getLiverpoolXtend();
/* 153 */     if (porcentXtend == null || porcentXtend.isEmpty()) {
/* 154 */       throw BcBusinessExceptionFactory.create(11718);
/*     */     }
/* 156 */     Iterator it = porcentXtend.iterator();
/*     */     
/* 158 */     while (it.hasNext()) {
/* 159 */       ItemsExtend itemsXtend = it.next();
/*     */       
/* 161 */       if (itemsXtend.hasSku(item.getInternalCode())) {
/* 162 */         return itemsXtend.getPorcentaje();
/*     */       }
/*     */     } 
/*     */     
/* 166 */     return "0";
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\GetPaymentAmountLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */