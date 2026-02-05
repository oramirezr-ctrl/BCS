/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreCashConfig;
/*     */ import com.synthesis.bridge.bcore.entities.configuration.StoreTenderConfig;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IForeignQuoteDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.ForeignQuote;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.Iterator;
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
/*     */ public class ValidateTransactionForeignQuoteAllowedRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  36 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  37 */       .mandatory("storeCode", String.class)
/*  38 */       .optional("paymentAmount", DecimalNumber.class);
/*     */     
/*  40 */     StoreTenderConfig storeTenderConfig = (StoreTenderConfig)context.get("tenderConfig");
/*     */     
/*  42 */     if (storeTenderConfig != null && storeTenderConfig instanceof StoreCashConfig && ((StoreCashConfig)storeTenderConfig)
/*  43 */       .isForeignCurrency().booleanValue())
/*     */     {
/*  45 */       if (storeTenderConfig.getTender() != null && storeTenderConfig.getTender().getId() != null) {
/*  46 */         IForeignQuoteDAO foreignQuoteDAO = (IForeignQuoteDAO)DaoFactory.create(IForeignQuoteDAO.class);
/*  47 */         ForeignQuote foreignQuote = foreignQuoteDAO.findForeignQuote(context
/*  48 */             .getString("storeCode"), storeTenderConfig.getTender().getId());
/*     */         
/*  50 */         if (foreignQuote == null) {
/*  51 */           throw BcBusinessExceptionFactory.create(11191);
/*     */         }
/*     */         
/*  54 */         DecimalNumber amount = (DecimalNumber)context.get("foreignAmount");
/*     */         
/*  56 */         if (amount != null && amount.doubleValue() < 1.0D) {
/*  57 */           throw BcBusinessExceptionFactory.create(11283);
/*     */         }
/*     */         
/*  60 */         if (amount != null && foreignQuote.getForeignQuote().less(amount)) {
/*     */ 
/*     */ 
/*     */           
/*  64 */           double factor = 1.0D / ((StoreCashConfig)storeTenderConfig).getForeignCurrencyQuoteFactor().doubleValue();
/*     */           
/*  66 */           DecimalNumber amountMsg = foreignQuote.getForeignQuote().mul(new DecimalNumber(factor));
/*     */           
/*  68 */           String msgError = foreignQuote.getForeignQuote() + " " + storeTenderConfig.getTender().getTenderTypeCode() + " = $ " + amountMsg.newScale(2) + " M.N";
/*     */ 
/*     */           
/*  71 */           throw BcBusinessExceptionFactory.create(11269).arg(msgError);
/*     */         } 
/*     */ 
/*     */         
/*  75 */         DecimalNumber amountAcumulated = amount;
/*     */         
/*  77 */         TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  78 */         if (ticket != null && !ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/*     */           
/*  80 */           Iterator i = ticket.getPayments().iterator();
/*  81 */           while (i.hasNext()) {
/*  82 */             PaymentTransaction payment = i.next();
/*  83 */             if (storeTenderConfig.getTender().getId().equals(payment.getTender().getId())) {
/*  84 */               if (amountAcumulated == null) {
/*  85 */                 amountAcumulated = DecimalNumber.ZERO;
/*     */               }
/*  87 */               amountAcumulated = amountAcumulated.add(payment.getForeignAmount());
/*     */             } 
/*     */           } 
/*     */         } 
/*     */         
/*  92 */         if (amount != null && foreignQuote.getForeignQuote().less(amountAcumulated)) {
/*     */ 
/*     */           
/*  95 */           DecimalNumber amountMsg = foreignQuote.getForeignQuote().mul(new DecimalNumber(1.0D / ((StoreCashConfig)storeTenderConfig).getForeignCurrencyQuoteFactor().doubleValue()));
/*     */           
/*  97 */           String msgError = foreignQuote.getForeignQuote() + " " + storeTenderConfig.getTender().getTenderTypeCode() + " = $ " + amountMsg + " M.N (equivalencia según tipo de cambio del día)";
/*  98 */           ((StoreCashConfig)storeTenderConfig).getForeignCurrencyQuoteFactor();
/*     */           
/* 100 */           throw BcBusinessExceptionFactory.create(11269).arg(msgError);
/*     */         } 
/*     */       } 
/*     */     }
/*     */     
/* 105 */     validatedecimals(context);
/*     */     
/* 107 */     return null;
/*     */   }
/*     */   
/*     */   private void validatedecimals(Context context) {
/* 111 */     DecimalNumber paymentAmount = (DecimalNumber)context.get("originalPaymentAmount");
/* 112 */     boolean isAmountEntered = context.getBool("isAmountEntered");
/*     */ 
/*     */     
/* 115 */     TerminalTenderConfigLiverpool terminalTenderConfig = (TerminalTenderConfigLiverpool)context.get("terminalTenderConfig");
/*     */     
/* 117 */     if (terminalTenderConfig != null && terminalTenderConfig.getGsaId() != null && terminalTenderConfig
/* 118 */       .getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.DOLAR_TENDER_GSA) && 
/* 119 */       isAmountEntered && Util.isDecimal(paymentAmount.toString()))
/* 120 */       throw BcBusinessExceptionFactory.create(11006); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateTransactionForeignQuoteAllowedRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */